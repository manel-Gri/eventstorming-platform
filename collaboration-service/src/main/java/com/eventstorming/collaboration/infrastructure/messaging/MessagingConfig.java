package com.eventstorming.collaboration.infrastructure.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/**
 * Topic et queues consommés, et gestion des messages en échec.
 * Le Modeling Service déclare aussi le topic et les queues : chaque service peut ainsi démarrer en premier.
 * Les arguments doivent rester identiques des deux côtés.
 */
@Configuration
public class MessagingConfig {

    public static final String EVENTS_TOPIC = "eventstorming.events";
    public static final String EXPORT_QUEUE = "export.jobs";
    public static final String NOTIFICATION_QUEUE = "notifications.queue";

    @Bean
    NewTopic eventsTopic() {
        return TopicBuilder.name(EVENTS_TOPIC).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic eventsDeadLetterTopic() {
        return TopicBuilder.name(EVENTS_TOPIC + ".DLT").partitions(1).replicas(1).build();
    }

    /** Trois nouvelles tentatives, puis le message part dans le topic {@code eventstorming.events.DLT}. */
    @Bean
    DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<Object, Object> kafka) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafka,
                (message, error) -> new TopicPartition(message.topic() + ".DLT", -1));
        return new DefaultErrorHandler(recoverer, new FixedBackOff(1_000, 3));
    }

    @Bean
    Queue exportQueue() {
        return withDeadLetter(EXPORT_QUEUE);
    }

    @Bean
    Queue notificationQueue() {
        return withDeadLetter(NOTIFICATION_QUEUE);
    }

    @Bean
    Queue exportDeadLetterQueue() {
        return QueueBuilder.durable(EXPORT_QUEUE + ".dlq").build();
    }

    @Bean
    Queue notificationDeadLetterQueue() {
        return QueueBuilder.durable(NOTIFICATION_QUEUE + ".dlq").build();
    }

    private static Queue withDeadLetter(String name) {
        return QueueBuilder.durable(name).deadLetterExchange("").deadLetterRoutingKey(name + ".dlq").build();
    }
}
