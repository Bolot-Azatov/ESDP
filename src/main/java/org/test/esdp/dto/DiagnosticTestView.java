package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.test.esdp.model.DiagnosticLevel;

import java.util.List;

@Getter
@AllArgsConstructor
public class DiagnosticTestView {

    private Long itemId;

    private String title;

    private List<DiagnosticQuestion> questions;

    private Integer userScore;

    private int maxScore;

    private boolean completed;

    private DiagnosticLevel level;
}
