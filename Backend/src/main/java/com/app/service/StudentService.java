package com.app.service;

import java.util.List;

import com.app.entity.Exam;
import com.app.entity.Question;
import com.app.request.SubmissionRequest;
import com.app.response.ExamResultResponse;

public interface StudentService {

    // ✅ GET ALL EXAMS
    List<Exam> getAllExams();

    // ✅ GET QUESTIONS BY EXAM ID
    List<Question> getExamById(Long examId);

    // ✅ SUBMIT EXAM
    void submitExam(Long examId, SubmissionRequest request);

    // ✅ GET RESULTS BY USER
    List<ExamResultResponse> getResultsById(Long userId);

    // ✅ GET EXAM BASIC INFO
    Exam getExamData(Long examId);
}
