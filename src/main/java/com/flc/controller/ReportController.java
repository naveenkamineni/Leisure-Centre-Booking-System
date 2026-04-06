package com.flc.controller;

import com.flc.model.ApiResponse;
import com.flc.model.ReportResponse;
import com.flc.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/generate")
    public ResponseEntity<ApiResponse<ReportResponse>> generateReport(
            @RequestParam String fromDate,
            @RequestParam String toDate) {
        try {
            ReportResponse response = reportService.generateReport(fromDate, toDate);
            return ResponseEntity.ok(new ApiResponse<>(true, "Report generated successfully", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Error generating report", e.getMessage()));
        }
    }
}
