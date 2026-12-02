package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.test.esdp.service.CorporateReportService;

import java.nio.charset.StandardCharsets;

@Controller
@RequiredArgsConstructor
public class AdminCorporateReportController {

    private final CorporateReportService corporateReportService;

    @GetMapping("/admin/corporate-clients")
    public String companies(Model model) {
        model.addAttribute("companies", corporateReportService.getCompanies());
        return "admin/corporate-clients";
    }

    @GetMapping("/admin/corporate-clients/report")
    public String report(@RequestParam String company, Model model) {
        model.addAttribute("company", company);
        model.addAttribute("rows", corporateReportService.getEmployees(company));
        return "admin/corporate-report";
    }

    @GetMapping("/admin/corporate-clients/csv")
    public ResponseEntity<byte[]> csv(@RequestParam String company) {
        String csv = "\uFEFF" + corporateReportService.toCsv(corporateReportService.getEmployees(company));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"corporate-report.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }
}
