package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CuratorDashboardView {

    private int studentsCount;

    private int submissionsWaitingCount;

    private boolean admin;
}