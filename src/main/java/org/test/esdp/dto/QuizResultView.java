package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.test.esdp.model.QuizAttempt;

@Getter
@AllArgsConstructor
public class QuizResultView {

    private int correctCount;

    private int totalCount;

    private int scorePercent;

    private boolean passed;

    public static QuizResultView from(QuizAttempt attempt) {
        return new QuizResultView(
                attempt.getCorrectCount(),
                attempt.getTotalCount(),
                attempt.getScorePercent(),
                Boolean.TRUE.equals(attempt.getPassed())
        );
    }
}
