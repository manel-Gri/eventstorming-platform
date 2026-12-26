package com.eventstorming.modeling.infrastructure.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Topic et queues utilisés par ce service.
 * Les queues sont aussi déclarées par le Collaboration Service : les arguments doivent rester identiques.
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
    Queue exportQueue() {
        return withDeadLetter(EXPORT_QUEUE);
    }

    @Bean
    Queue notificationQueue() {
        return withDeadLetter(NOTIFICATION_QUEUE);
    }

    private static Queue withDeadLetter(String name) {
        return QueueBuilder.durable(name).deadLetterExchange("").deadLetterRoutingKey(name + ".dlq").build();
    }
}
