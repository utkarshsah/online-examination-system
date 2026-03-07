package com.app.request;

import java.util.Map;

public class SubmissionRequest {

    private Long userId;

    // KEY = questionId, VALUE = selectedOption (A/B/C/D)
    private Map<Long, String> answers;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Map<Long, String> getAnswers() {
        return answers;
    }

    public void setAnswers(Map<Long, String> answers) {
        this.answers = answers;
    }
}
