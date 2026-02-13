package com.surveyplatform.surveymanagement.domain.entity;

import com.surveyplatform.surveymanagement.domain.enums.QuestionType;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "QUESTIONS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Question {

    @Id
    @Column(name = "ID", length = 36)
    private String id;

    @Column(name = "TEXT", nullable = false, length = 1000)
    private String text;

    @Enumerated(EnumType.STRING)
    @Column(name = "TYPE", nullable = false, length = 30)
    private QuestionType type;

    @Column(name = "IS_REQUIRED")
    @Builder.Default
    private Boolean isRequired = true;

    @Column(name = "ORDER_INDEX", nullable = false)
    private Integer orderIndex;

    @Column(name = "HELP_TEXT", length = 500)
    private String helpText;

    @Column(name = "MIN_VALUE")
    private Integer minValue;

    @Column(name = "MAX_VALUE")
    private Integer maxValue;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SURVEY_ID", nullable = false)
    private Survey survey;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    @Builder.Default
    private List<QuestionOption> options = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
    }

    public void addOption(QuestionOption option) {
        option.setQuestion(this);
        option.setOrderIndex(this.options.size() + 1);
        this.options.add(option);
    }
}
