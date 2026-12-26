package com.eventstorming.modeling.infrastructure.messaging;

import com.eventstorming.modeling.infrastructure.messaging.JdbcOutbox.Channel;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Publie les messages de l'outbox dans l'ordre, puis les supprime une fois confirmés par le broker.
 * Si un broker est indisponible, les messages restent en base et sont renvoyés plus tard.
 */
@Component
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);
    private static final int BATCH_SIZE = 100;
    private static final long CONFIRM_TIMEOUT_MS = 5_000;

    private record Message(long id, String destination, String key, String payload) {
    }

    private final JdbcClient jdbc;
    private final TransactionTemplate transaction;
    private final KafkaTemplate<String, String> kafka;
    private final RabbitTemplate rabbit;

    public OutboxRelay(JdbcClient jdbc, TransactionTemplate transaction, KafkaTemplate<String, String> kafka,
                       RabbitTemplate rabbit) {
        this.jdbc = jdbc;
        this.transaction = transaction;
        this.kafka = kafka;
        this.rabbit = rabbit;
    }

    @Scheduled(fixedDelayString = "${app.outbox.delay-ms:300}")
    public void relay() {
        for (Channel channel : Channel.values()) {
            transaction.executeWithoutResult(status -> relay(channel));
        }
    }

    private void relay(Channel channel) {
        if (!acquireLock(channel)) {
            return; // une autre instance du service publie déjà ce canal
        }
        for (Message message : nextBatch(channel)) {
            try {
                send(channel, message);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception e) {
                // On s'arrête ici pour préserver l'ordre ; nouvelle tentative au prochain passage.
                log.warn("Publication {} impossible, message {} conservé : {}", channel, message.id(), e.toString());
                return;
            }
            jdbc.sql("delete from outbox where id = :id").param("id", message.id()).update();
        }
    }

    private void send(Channel channel, Message message) throws Exception {
        if (channel == Channel.KAFKA) {
            kafka.send(message.destination(), message.key(), message.payload())
                    .get(CONFIRM_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } else {
            rabbit.invoke(operations -> {
                operations.convertAndSend(message.destination(), message.payload());
                operations.waitForConfirmsOrDie(CONFIRM_TIMEOUT_MS);
                return null;
            });
        }
    }

    private boolean acquireLock(Channel channel) {
        return jdbc.sql("select pg_try_advisory_xact_lock(:lockId) as locked")
                .param("lockId", 7_300 + channel.ordinal())
                .query((row, index) -> row.getBoolean("locked"))
                .single();
    }

    private List<Message> nextBatch(Channel channel) {
        return jdbc.sql("select * from outbox where channel = :channel order by id limit :batchSize")
                .param("channel", channel.name())
                .param("batchSize", BATCH_SIZE)
                .query((row, index) -> new Message(row.getLong("id"), row.getString("destination"),
                        row.getString("message_key"), row.getString("payload")))
                .list();
    }
}
