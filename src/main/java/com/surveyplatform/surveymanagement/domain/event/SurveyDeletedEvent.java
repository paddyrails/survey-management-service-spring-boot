package com.surveyplatform.surveymanagement.domain.event;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SurveyDeletedEvent {
    private String eventId;
    private final String eventType = "SURVEY_DELETED";
    private LocalDateTime timestamp;
    private String correlationId;
    
    private String surveyId;
    private String deletedBy;

    public static SurveyDeletedEvent from(String surveyId, String deletedBy, String correlationId) {
        return SurveyDeletedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .timestamp(LocalDateTime.now())
                .correlationId(correlationId)
                .surveyId(surveyId)
                .deletedBy(deletedBy)
                .build();
    }
}
