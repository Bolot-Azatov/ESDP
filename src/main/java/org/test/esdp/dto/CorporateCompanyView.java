package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CorporateCompanyView {

    private String companyName;
    private int employees;
    private int averagePercent;
}
