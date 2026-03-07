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
import com.app.service.SubmissionService;

@Service
public class SubmissionServiceImpl implements SubmissionService {

    @Autowired
    private ExamRepository examRepo;

    @Autowired
    private QuestionRepository questionRepo;

    @Autowired
    private SubmissionRepository submissionRepo;

    @Override
@Transactional
public void submitExam(Long examId, SubmissionRequest request) {

    Exam exam = examRepo.findById(examId)
            .orElseThrow(() -> new RuntimeException("Exam not found"));

    // 🔒 FINAL & IMPORTANT CHECK (VERSION BASED)
    // if (submissionRepo.existsByUserIdAndExam_IdAndExamVersion(
            // request.getUserId(),
            // examId,
            // exam.getVersion()
    // )) {
        // throw new RuntimeException("EXAM_ALREADY_ATTEMPTED");
    // }

    int score = 0;

    Submission submission = new Submission();
    submission.setExam(exam);
    submission.setUserId(request.getUserId());

    // 🔥 VERSION LOCK
    submission.setExamVersion(exam.getVersion());

    submission.setSubmissionTime(LocalDateTime.now());

    // 🔥 SAVE SUBMISSION FIRST
    submission = submissionRepo.save(submission);

    List<Answer> answerList = new ArrayList<>();

    for (Map.Entry<Long, String> entry : request.getAnswers().entrySet()) {

        Long questionId = entry.getKey();
        String selectedOption = entry.getValue();

        Question question = questionRepo.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        Answer answer = new Answer();
        answer.setQuestion(question);
        answer.setSelectedOption(selectedOption);
        answer.setSubmission(submission);

        if (question.getCorrectOption().equals(selectedOption)) {
            score++;
        }

        answerList.add(answer);
    }

    submission.setAnswers(answerList);
    submission.setScore(score);

    submissionRepo.save(submission);
}
}