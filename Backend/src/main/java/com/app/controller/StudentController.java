package com.app.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.entity.Exam;
import com.app.entity.Question;
import com.app.request.SubmissionRequest;
import com.app.response.ExamResultResponse;
import com.app.service.StudentService;

@RestController
@RequestMapping("/student")
@CrossOrigin(origins = "*")
public class StudentController {

    private static final Logger logger =
            LoggerFactory.getLogger(StudentController.class);

    @Autowired
    private StudentService studentService;

    // ================= GET ALL EXAMS =================
    @GetMapping("/exams")
    public ResponseEntity<List<Exam>> getAllExams() {
        try {
            return ResponseEntity.ok(studentService.getAllExams());
        } catch (Exception e) {
            logger.error("Error fetching exams", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ================= GET QUESTIONS BY EXAM =================
    @GetMapping("/exam/{examId}")
    public ResponseEntity<List<Question>> getQuestionsByExam(
            @PathVariable Long examId) {

        try {
            return ResponseEntity.ok(studentService.getExamById(examId));
        } catch (Exception e) {
            logger.error("Error fetching questions for examId {}", examId, e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    // ================= SUBMIT EXAM (POST ONLY) =================
    @PostMapping("/submit-exam/{examId}")
    public ResponseEntity<Map<String, String>> submitExam(
            @PathVariable Long examId,
            @RequestBody SubmissionRequest request) {

        Map<String, String> response = new HashMap<>();

        try {
            studentService.submitExam(examId, request);
            response.put("message", "Exam submitted successfully");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error submitting exam", e);
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    // ================= BLOCK GET ACCESS (SECURITY FIX 🔒) =================
    @GetMapping("/submit-exam/{examId}")
    public ResponseEntity<?> submitExamGetNotAllowed() {
        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .body("Use POST method to submit exam");
    }

    // ================= GET STUDENT RESULTS =================
    @GetMapping("/results/{userId}")
    public ResponseEntity<List<ExamResultResponse>> getMyResults(
            @PathVariable Long userId) {

        try {
            return ResponseEntity.ok(studentService.getResultsById(userId));
        } catch (Exception e) {
            logger.error("Error fetching results for userId {}", userId, e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    // ================= GET EXAM BASIC INFO =================
    @GetMapping("/exam/data/{examId}")
    public ResponseEntity<Exam> getExamInfo(
            @PathVariable Long examId) {

        try {
            return ResponseEntity.ok(studentService.getExamData(examId));
        } catch (Exception e) {
            logger.error("Error fetching exam data for examId {}", examId, e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}
