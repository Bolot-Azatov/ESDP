package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class QuizView {

    private List<QuizQuestionView> questions;
    private QuizResultView lastResult;
    private List<QuizCorrectAnswerView> correctAnswers;
    private boolean passed;
    private boolean canAttempt;
    private boolean dailyLimitReached;
    private long minutesUntilNextAttempt;
    private int attemptsRemaining;
}
