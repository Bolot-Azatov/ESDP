package org.test.esdp.service;

import org.test.esdp.dto.CorporateCompanyView;
import org.test.esdp.dto.CorporateEmployeeRow;

import java.util.List;

public interface CorporateReportService {

    List<CorporateCompanyView> getCompanies();

    List<CorporateEmployeeRow> getEmployees(String companyName);

    String toCsv(List<CorporateEmployeeRow> rows);
}
