package com.example.analysis.api;

import com.example.analysis.model.Report;
import com.example.analysis.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ReportResponse analyze(@Valid @RequestBody AnalysisRequest request) {
        Report report = reportService.analyze(request);
        return ReportResponse.from(report);
    }

    @GetMapping("/works/{workId}")
    public List<ReportResponse> byWork(@PathVariable Long workId) {
        return reportService.findByWork(workId).stream()
                .map(ReportResponse::from)
                .collect(Collectors.toList());
    }
}
