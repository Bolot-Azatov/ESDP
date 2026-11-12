package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class QuizQuestionView {

    private Long id;

    private int number;

    private String text;

    private List<QuizOptionView> options;
}
