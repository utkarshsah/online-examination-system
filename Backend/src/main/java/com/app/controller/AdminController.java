package com.app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.entity.Exam;
import com.app.entity.Question;
import com.app.repository.ExamRepository;
import com.app.repository.QuestionRepository;
import com.app.response.AdminExamResultResponse;   // ✅ FIXED IMPORT
import com.app.response.Response;
import com.app.service.AdminService;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AdminService adminService;

    // ✅ Get exams created by admin
    @GetMapping("/exams/{userId}")
    public ResponseEntity<List<Exam>> getExamsAdmin(@PathVariable Long userId) {
        List<Exam> response = adminService.getExamsAdmin(userId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // ✅ Create exam
    @PostMapping("/create-exam/{userId}")
    public ResponseEntity<Response> createExam(
            @PathVariable Long userId,
            @RequestBody Exam exam) {

        Response response = adminService.createExam(userId, exam);
        HttpStatus status = "SUCCESS".equals(response.getStatus())
                ? HttpStatus.CREATED
                : HttpStatus.BAD_REQUEST;
        return new ResponseEntity<>(response, status);
    }

    // ✅ Add question to exam
    @PostMapping("/add-question/{examId}")
    public ResponseEntity<Response> addQuestion(
            @PathVariable Long examId,
            @RequestBody Question question) {

        Response response = adminService.addQuestion(examId, question);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ✅ Get exam results (ADMIN) — FIXED DTO
    @GetMapping("/results/{examId}")
    public ResponseEntity<List<AdminExamResultResponse>> getResults(
            @PathVariable Long examId) {

        return adminService.getResults(examId);
    }

    // ✅ Update question
    @PutMapping("/update-question/{questionId}")
    public ResponseEntity<Response> updateQuestion(
            @PathVariable Long questionId,
            @RequestBody Question updatedQuestion) {

        Response response = adminService.updateQuestion(questionId, updatedQuestion);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ✅ Delete question
    @DeleteMapping("/delete-question/{questionId}")
    @Transactional
    public Response deleteQuestion(@PathVariable Long questionId) {
        return adminService.deleteQuestion(questionId);
    }

    // ✅ Update exam
    @PutMapping("/update-exam/{id}")
    public Response updateExam(
            @PathVariable Long id,
            @RequestBody Exam updatedExam) {

        return adminService.updateExam(id, updatedExam);
    }

    // ✅ Get exam by id
    @GetMapping("/get-exam/{id}")
    public Exam getExamById(@PathVariable Long id) {
        return examRepository.findById(id).orElse(new Exam());
    }

    // ✅ Get question by id
    @GetMapping("/get-question/{id}")
    public Question getQuestionById(@PathVariable Long id) {
        return questionRepository.findById(id).orElse(new Question());
    }
}
