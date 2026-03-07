package com.app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.app.entity.Submission;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    // Same user same exam check
    Optional<Submission> findByUserIdAndExam_Id(Long userId, Long examId);

     // ✅ NEW (version aware – MAIN FIX 🔥)
    boolean existsByUserIdAndExam_IdAndExamVersion(
            Long userId,
            Long examId,
            Integer examVersion
    );


    // ✅ RESULT FETCH (latest first)
    List<Submission> findByUserIdOrderBySubmissionTimeDesc(Long userId);

    // (Optional – admin / exam-wise results)
    List<Submission> findByExam_Id(Long examId);
}
