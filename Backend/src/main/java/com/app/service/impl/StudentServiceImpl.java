package com.app.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.entity.Answer;
import com.app.entity.Exam;
import com.app.entity.Question;
import com.app.entity.Submission;
import com.app.repository.ExamRepository;
import com.app.repository.QuestionRepository;
import com.app.repository.SubmissionRepository;
import com.app.request.SubmissionRequest;
import com.app.response.ExamResultResponse;
import com.app.service.StudentService;

@Service
public class StudentServiceImpl implements StudentService {

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private QuestionRepository questionRepository;

    // ================= GET ALL EXAMS =================
    @Override
    @Transactional(readOnly = true)
    public List<Exam> getAllExams() {
        List<Exam> exams = examRepository.findAll();
        exams.forEach(e -> e.setUser(null));
        return exams;
    }

    // ================= GET QUESTIONS BY EXAM =================
    @Override
    @Transactional(readOnly = true)
    public List<Question> getExamById(Long examId) {
        return questionRepository.findAllByExam_Id(examId);
    }

    // ================= SUBMIT EXAM =================
    @Override
    @Transactional
    public void submitExam(Long examId, SubmissionRequest request) {

        Long userId = request.getUserId();
        Map<Long, String> answers = request.getAnswers();

        System.out.println("===== SUBMIT EXAM HIT =====");
        System.out.println("UserId = " + userId);
        System.out.println("ExamId = " + examId);
        System.out.println("Answers = " + answers);

        // ❌ Prevent re-attempt
        if (submissionRepository.findByUserIdAndExam_Id(userId, examId).isPresent()) {
            throw new IllegalStateException("EXAM_ALREADY_ATTEMPTED");
        }

        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        int score = 0;

        // ✅ SCORE CALCULATION (NULL SAFE)
        for (Map.Entry<Long, String> entry : answers.entrySet()) {

            Long questionId = entry.getKey();
            String selectedOption = entry.getValue(); // A/B/C/D

            Question question = questionRepository.findById(questionId)
                    .orElseThrow(() -> new RuntimeException("Question not found"));

            String correct = question.getCorrectAnswer();
            String selected = selectedOption;

            if (correct != null && selected != null &&
                    correct.equalsIgnoreCase(selected)) {
                score++;
            }
        }

        int totalQuestions = answers.size();
        double percentage = ((double) score / totalQuestions) * 100;
        String status = percentage >= 40 ? "PASS" : "FAIL";

        // ✅ SAVE SUBMISSION (examVersion FIX INCLUDED)
        Submission submission = new Submission();
        submission.setExam(exam);
        submission.setUserId(userId);
        submission.setExamVersion(exam.getVersion()); // ⭐ MANDATORY FIX
        submission.setScore(score);
        submission.setPercentage(percentage);
        submission.setStatus(status);
        submission.setSubmissionTime(LocalDateTime.now());

        submission = submissionRepository.save(submission);

        // ✅ SAVE ANSWERS
        List<Answer> answerList = new ArrayList<>();

        for (Map.Entry<Long, String> entry : answers.entrySet()) {
            Answer answer = new Answer();
            answer.setQuestion(
                    questionRepository.findById(entry.getKey())
                            .orElseThrow(() -> new RuntimeException("Question not found"))
            );
            answer.setSelectedOption(entry.getValue());
            answer.setSubmission(submission);
            answerList.add(answer);
        }

        submission.setAnswers(answerList);
        submissionRepository.save(submission);
    }

    // ================= RESULTS =================
    @Override
    @Transactional(readOnly = true)
    public List<ExamResultResponse> getResultsById(Long userId) {

        List<Submission> submissions =
                submissionRepository.findByUserIdOrderBySubmissionTimeDesc(userId);

        List<ExamResultResponse> results = new ArrayList<>();

        for (Submission s : submissions) {
            ExamResultResponse res = new ExamResultResponse();
            res.setExamId(s.getExam().getId());
            res.setExamTitle(s.getExam().getTitle());
            res.setScore(s.getScore());
            res.setPercentage(s.getPercentage());
            res.setStatus(s.getStatus());
            results.add(res);
        }

        return results;
    }

    // ================= EXAM INFO =================
    @Override
    @Transactional(readOnly = true)
    public Exam getExamData(Long examId) {
        return examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));
    }
}
