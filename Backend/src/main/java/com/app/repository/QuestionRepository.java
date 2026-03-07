package com.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.app.entity.Question;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    // ✅ Get all questions by exam
    List<Question> findAllByExam_Id(Long examId);

    // ✅ IMPORTANT: Count total questions for percentage calculation
    int countByExam_Id(Long examId);
}
