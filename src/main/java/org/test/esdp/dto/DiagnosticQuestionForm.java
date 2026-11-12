package org.test.esdp.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class DiagnosticQuestionForm {

    private String text;

    private List<DiagnosticOptionForm> options = new ArrayList<>();
}
