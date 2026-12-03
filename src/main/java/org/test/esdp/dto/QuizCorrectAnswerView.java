package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class QuizCorrectAnswerView {

    private String questionText;
    private String correctOptionText;
}
