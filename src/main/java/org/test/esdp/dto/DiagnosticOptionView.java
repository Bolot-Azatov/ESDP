package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DiagnosticOptionView {

    private Long id;

    private String text;

    private int score;
}
