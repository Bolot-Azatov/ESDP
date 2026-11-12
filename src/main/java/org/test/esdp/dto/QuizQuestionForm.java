package org.test.esdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class QuizQuestionForm {

    public static final int OPTION_COUNT = 4;

    @NotBlank(message = "{admin.quiz.validation.text.required}")
    @Size(max = 2000, message = "{admin.quiz.validation.text.size}")
    private String text;

    private List<String> options = new ArrayList<>(List.of("", "", "", ""));

    private Integer correctIndex;
}
