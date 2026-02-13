package com.surveyplatform.surveymanagement.service;

import com.surveyplatform.surveymanagement.domain.event.SurveyCreatedEvent;
import com.surveyplatform.surveymanagement.domain.event.SurveyDeletedEvent;
import com.surveyplatform.surveymanagement.domain.event.SurveyPublishedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.survey-events}")
    private String surveyEventsTopic;

    @Value("${kafka.topics.survey-created}")
    private String surveyCreatedTopic;

    @Value("${kafka.topics.survey-published}")
    private String surveyPublishedTopic;

    @Value("${kafka.topics.survey-deleted}")
    private String surveyDeletedTopic;

    public void publishSurveyCreated(SurveyCreatedEvent event) {
        publishEvent(surveyCreatedTopic, event.getSurveyId(), event, event.getCorrelationId());
        publishEvent(surveyEventsTopic, event.getSurveyId(), event, event.getCorrelationId());
    }

    public void publishSurveyPublished(SurveyPublishedEvent event) {
        publishEvent(surveyPublishedTopic, event.getSurveyId(), event, event.getCorrelationId());
        publishEvent(surveyEventsTopic, event.getSurveyId(), event, event.getCorrelationId());
    }

    public void publishSurveyDeleted(SurveyDeletedEvent event) {
        publishEvent(surveyDeletedTopic, event.getSurveyId(), event, event.getCorrelationId());
        publishEvent(surveyEventsTopic, event.getSurveyId(), event, event.getCorrelationId());
    }

    private void publishEvent(String topic, String key, Object event, String correlationId) {
        ProducerRecord<String, Object> record = new ProducerRecord<>(topic, key, event);
        
        record.headers().add(new RecordHeader("correlation-id", 
            correlationId.getBytes(StandardCharsets.UTF_8)));
        record.headers().add(new RecordHeader("event-type", 
            event.getClass().getSimpleName().getBytes(StandardCharsets.UTF_8)));

        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(record);
        
        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Published {} to topic {} partition {} offset {}", 
                    event.getClass().getSimpleName(),
                    result.getRecordMetadata().topic(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
            } else {
                log.error("Failed to publish {} to topic {}: {}", 
                    event.getClass().getSimpleName(), topic, ex.getMessage(), ex);
            }
        });
    }
}
