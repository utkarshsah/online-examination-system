package com.app.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.app.entity.Exam;
import com.app.entity.Question;
import com.app.entity.Submission;
import com.app.entity.User;
import com.app.repository.AnswerRepository;
import com.app.repository.ExamRepository;
import com.app.repository.QuestionRepository;
import com.app.repository.SubmissionRepository;
import com.app.repository.UserRepository;
import com.app.response.AdminExamResultResponse;
import com.app.response.Response;
import com.app.service.AdminService;
import com.app.util.Status;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AnswerRepository answerRepository;

    @Autowired
    private SubmissionRepository submissionRepository;

    // ================= GET EXAMS CREATED BY ADMIN =================
    @Override
    public List<Exam> getExamsAdmin(Long userId) {
        return examRepository.findByUser_Id(userId);
    }

    // ================= CREATE EXAM =================
    @Override
    public Response createExam(Long userId, Exam exam) {
        Response response = new Response();

        try {
            if (userId == null || userId <= 0) {
                throw new RuntimeException("Invalid user id");
            }
            if (exam == null
                    || isBlank(exam.getTitle())
                    || isBlank(exam.getDescription())
                    || exam.getDuration() <= 0) {
                throw new RuntimeException("Title, description and duration are required");
            }

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
                throw new RuntimeException("Only ADMIN can create exams");
            }

            exam.setTitle(exam.getTitle().trim());
            exam.setDescription(exam.getDescription().trim());
            exam.setUser(user);
            exam.setCreatedTime(LocalDateTime.now());

            Exam savedExam = examRepository.save(exam);
            response.setRes(savedExam);
            response.setStatus(Status.SUCCESS.name());

        } catch (Exception e) {
            response.setRes(e.getMessage());
            response.setStatus(Status.FAIL.name());
        }

        return response;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    // ================= ADD QUESTION =================
    @Override
    public Response addQuestion(Long examId, Question question) {
        Response response = new Response();

        try {
            Exam exam = examRepository.findById(examId)
                    .orElseThrow(() -> new RuntimeException("Exam not found"));

            question.setExam(exam);
            questionRepository.save(question);

            // ✅ Update numQuestion 
            exam.setNumQuestion(exam.getNumQuestion() + 1);
            examRepository.save(exam);

            response.setRes("Question added successfully");
            response.setStatus(Status.SUCCESS.name());

        } catch (Exception e) {
            response.setRes(e.getMessage());
            response.setStatus(Status.FAIL.name());
        }

        return response;
    }

    // ================= VIEW RESULTS (ADMIN) =================
    @Override
    public ResponseEntity<List<AdminExamResultResponse>> getResults(Long examId) {

        List<Submission> submissions =
                submissionRepository.findByExam_Id(examId);

        List<AdminExamResultResponse> responseList = new ArrayList<>();

        for (Submission submission : submissions) {

            AdminExamResultResponse response = new AdminExamResultResponse();
            response.setExamName(submission.getExam().getTitle());
            response.setScore(submission.getScore());
            response.setTotalMarks(
                    submission.getAnswers() == null
                            ? 0
                            : submission.getAnswers().size()
            );
            response.setSubmissionTime(submission.getSubmissionTime());

            userRepository.findById(submission.getUserId())
                    .ifPresent(user ->
                            response.setUserName(user.getName())
                    );

            responseList.add(response);
        }

        return ResponseEntity.ok(responseList);
    }

    // ================= UPDATE QUESTION =================
    @Override
    public Response updateQuestion(Long questionId, Question updatedQuestion) {
        Response response = new Response();

        try {
            Question existingQuestion =
                    questionRepository.findById(questionId)
                            .orElseThrow(() -> new RuntimeException("Question not found"));

            existingQuestion.setContent(updatedQuestion.getContent());
            existingQuestion.setOptionA(updatedQuestion.getOptionA());
            existingQuestion.setOptionB(updatedQuestion.getOptionB());
            existingQuestion.setOptionC(updatedQuestion.getOptionC());
            existingQuestion.setOptionD(updatedQuestion.getOptionD());
            existingQuestion.setCorrectAnswer(updatedQuestion.getCorrectAnswer());

            questionRepository.save(existingQuestion);

            response.setRes("Question updated successfully");
            response.setStatus(Status.SUCCESS.name());

        } catch (Exception e) {
            response.setRes(e.getMessage());
            response.setStatus(Status.FAIL.name());
        }

        return response;
    }

    // ================= DELETE QUESTION =================
    @Override
    public Response deleteQuestion(Long questionId) {
        Response response = new Response();

        try {
            // ✅ Fetch question to conditionally update exam numQuestion before deleting
            Question question = questionRepository.findById(questionId).orElse(null);
            if (question != null) {
                Exam exam = question.getExam();
                if (exam != null) {
                    exam.setNumQuestion(Math.max(0, exam.getNumQuestion() - 1));
                    examRepository.save(exam);
                }
            }

            answerRepository.deleteByQuestionId(questionId);
            questionRepository.deleteById(questionId);

            response.setRes("Question deleted successfully");
            response.setStatus(Status.SUCCESS.name());

        } catch (Exception e) {
            response.setRes(e.getMessage());
            response.setStatus(Status.FAIL.name());
        }

        return response;
    }

    // ================= UPDATE EXAM =================
    @Override
    public Response updateExam(Long id, Exam updatedExam) {
        Response response = new Response();

        Optional<Exam> optionalExam = examRepository.findById(id);

        if (optionalExam.isPresent()) {
            Exam existingExam = optionalExam.get();
            existingExam.setTitle(updatedExam.getTitle());
            existingExam.setDescription(updatedExam.getDescription());
            existingExam.setDuration(updatedExam.getDuration());

            Exam exam = examRepository.save(existingExam);
            response.setRes(exam);
            response.setStatus(Status.SUCCESS.name());

        } else {
            response.setRes("Exam not found");
            response.setStatus(Status.FAIL.name());
        }

        return response;
    }
}
