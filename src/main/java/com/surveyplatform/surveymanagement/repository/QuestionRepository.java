package com.surveyplatform.surveymanagement.repository;

import com.surveyplatform.surveymanagement.domain.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, String> {

    List<Question> findBySurveyIdOrderByOrderIndex(String surveyId);

    @Query("SELECT q FROM Question q LEFT JOIN FETCH q.options WHERE q.id = :id")
    Optional<Question> findByIdWithOptions(@Param("id") String id);

    @Query("SELECT COUNT(q) FROM Question q WHERE q.survey.id = :surveyId")
    int countBySurveyId(@Param("surveyId") String surveyId);

    void deleteBySurveyId(String surveyId);
}
