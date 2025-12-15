package com.example.gateway.api;

import com.example.gateway.service.GatewayService;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
@Validated
public class GatewayController {

    private final GatewayService gatewayService;

    public GatewayController(GatewayService gatewayService) {
        this.gatewayService = gatewayService;
    }

    @PostMapping(value = "/works", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UploadResult upload(@RequestParam Long workId,
                               @RequestParam String studentName,
                               @RequestPart("file") MultipartFile file) {
        return gatewayService.uploadWork(workId, studentName, file);
    }

    @GetMapping("/works/{workId}/reports")
    public List<ReportResponse> reports(@PathVariable Long workId) {
        return gatewayService.fetchReports(workId);
    }
}
