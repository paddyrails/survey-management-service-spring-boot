package com.surveyplatform.surveymanagement.repository;

import com.surveyplatform.surveymanagement.domain.entity.Survey;
import com.surveyplatform.surveymanagement.domain.enums.SurveyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SurveyRepository extends JpaRepository<Survey, String> {

    @Query("SELECT s FROM Survey s LEFT JOIN FETCH s.questions WHERE s.id = :id")
    Optional<Survey> findByIdWithQuestions(@Param("id") String id);

    @Query("SELECT s FROM Survey s LEFT JOIN FETCH s.questions q LEFT JOIN FETCH q.options WHERE s.id = :id")
    Optional<Survey> findByIdWithQuestionsAndOptions(@Param("id") String id);

    Page<Survey> findByStatus(SurveyStatus status, Pageable pageable);

    Page<Survey> findByCreatedBy(String createdBy, Pageable pageable);

    @Query("SELECT s FROM Survey s WHERE s.status = :status AND " +
           "(s.title LIKE %:searchTerm% OR s.description LIKE %:searchTerm%)")
    Page<Survey> searchByStatusAndTerm(@Param("status") SurveyStatus status, 
                                       @Param("searchTerm") String searchTerm, 
                                       Pageable pageable);

    @Query("SELECT s FROM Survey s WHERE s.status = 'PUBLISHED' AND " +
           "(s.endDate IS NULL OR s.endDate > :now) AND " +
           "(s.startDate IS NULL OR s.startDate <= :now)")
    List<Survey> findActiveSurveys(@Param("now") LocalDateTime now);

    @Query("SELECT COUNT(s) FROM Survey s WHERE s.createdBy = :userId")
    long countByCreatedBy(@Param("userId") String userId);

    @Query("SELECT s.status, COUNT(s) FROM Survey s GROUP BY s.status")
    List<Object[]> countByStatus();

    boolean existsByTitleAndCreatedBy(String title, String createdBy);
}
