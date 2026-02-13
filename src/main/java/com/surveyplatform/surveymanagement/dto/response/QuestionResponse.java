package com.surveyplatform.surveymanagement.dto.response;

import com.surveyplatform.surveymanagement.domain.enums.QuestionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionResponse {
    private String id;
    private String text;
    private QuestionType type;
    private Boolean isRequired;
    private Integer orderIndex;
    private String helpText;
    private Integer minValue;
    private Integer maxValue;
    private List<OptionResponse> options;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OptionResponse {
        private String id;
        private String text;
        private String value;
        private Integer orderIndex;
    }
}
