package com.surveyplatform.surveymanagement.dto.request;

import com.surveyplatform.surveymanagement.domain.enums.QuestionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateQuestionRequest {

    @NotBlank(message = "Question text is required")
    @Size(max = 1000, message = "Question text must not exceed 1000 characters")
    private String text;

    @NotNull(message = "Question type is required")
    private QuestionType type;

    private Boolean isRequired = true;

    @Size(max = 500, message = "Help text must not exceed 500 characters")
    private String helpText;

    private Integer minValue;

    private Integer maxValue;

    @Valid
    private List<CreateOptionRequest> options;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateOptionRequest {
        @NotBlank(message = "Option text is required")
        @Size(max = 500, message = "Option text must not exceed 500 characters")
        private String text;
        
        private String value;
    }
}
