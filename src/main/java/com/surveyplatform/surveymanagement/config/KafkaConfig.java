package com.surveyplatform.surveymanagement.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

@Configuration
public class KafkaConfig {

    @Value("${kafka.topics.survey-events}")
    private String surveyEventsTopic;

    @Value("${kafka.topics.survey-created}")
    private String surveyCreatedTopic;

    @Value("${kafka.topics.survey-published}")
    private String surveyPublishedTopic;

    @Value("${kafka.topics.survey-deleted}")
    private String surveyDeletedTopic;

    @Bean
    public NewTopic surveyEventsTopic() {
        return TopicBuilder.name(surveyEventsTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic surveyCreatedTopic() {
        return TopicBuilder.name(surveyCreatedTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic surveyPublishedTopic() {
        return TopicBuilder.name(surveyPublishedTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic surveyDeletedTopic() {
        return TopicBuilder.name(surveyDeletedTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate(ProducerFactory<String, Object> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }
}
