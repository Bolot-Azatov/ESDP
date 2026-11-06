package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class DiagnosticQuestion {

    private int number;

    private String text;

    private List<DiagnosticOption> options;
}
