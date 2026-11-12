package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TodayTaskView {

    private String text;
    private String url;
    private boolean completed;
}