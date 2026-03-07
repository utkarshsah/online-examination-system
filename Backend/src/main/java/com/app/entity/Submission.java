package com.app.entity;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Student ID (FK via code, not JPA relation)
    private Long userId;

    @Column(nullable = false)
    private int score;

    // ✅ CONFIRMED
    @Column(nullable = false)
    private double percentage;

    // ✅ CONFIRMED
    @Column(nullable = false)
    private String status; // PASS / FAIL

    private LocalDateTime submissionTime;

     // 🔥 NEW FIELD (IMPORTANT FOR ATTEMPT LOGIC)
    @Column(name = "exam_version", nullable = false)
    private Integer examVersion;

    // 🔴 IMPORTANT: Ignore to avoid recursion
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id")
    @JsonIgnore
    private Exam exam;

    // Answers of this submission
    @OneToMany(
        mappedBy = "submission",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<Answer> answers;

    // ================= GETTERS & SETTERS =================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    // ✅ SETTER PRESENT (VERY IMPORTANT)
    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }

    // ✅ SETTER PRESENT (VERY IMPORTANT)
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getSubmissionTime() {
        return submissionTime;
    }

    public void setSubmissionTime(LocalDateTime submissionTime) {
        this.submissionTime = submissionTime;
    }

    public Integer getExamVersion() {
        return examVersion;
    }

    public void setExamVersion(Integer examVersion) {
        this.examVersion = examVersion;
    }

    public Exam getExam() {
        return exam;
    }

    public void setExam(Exam exam) {
        this.exam = exam;
    }

    public List<Answer> getAnswers() {
        return answers;
    }

    public void setAnswers(List<Answer> answers) {
        this.answers = answers;
    }
}
    