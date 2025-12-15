package com.example.gateway.service;

import com.example.gateway.api.AnalysisRequest;
import com.example.gateway.api.ReportResponse;
import com.example.gateway.api.UploadResult;
import com.example.gateway.api.WorkUploadResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.Base64;
import java.util.List;

@Service
public class GatewayService {

    private final RestTemplate restTemplate;
    private final String storageUrl;
    private final String analysisUrl;

    public GatewayService(RestTemplate restTemplate,
                          @Value("${integration.storage-url}") String storageUrl,
                          @Value("${integration.analysis-url}") String analysisUrl) {
        this.restTemplate = restTemplate;
        this.storageUrl = storageUrl;
        this.analysisUrl = analysisUrl;
    }

    public UploadResult uploadWork(Long workId, String studentName, MultipartFile file) {
        WorkUploadResponse work = forwardToStorage(workId, studentName, file);
        ReportResponse report = forwardToAnalysis(work, file);
        return new UploadResult(work, report);
    }

    public List<ReportResponse> fetchReports(Long workId) {
        // ensure the work exists in the storage service before requesting analysis results
        ensureWorkExists(workId);

        String url = analysisUrl + "/reports/works/" + workId;
        ResponseEntity<ReportResponse[]> response = restTemplate.getForEntity(url, ReportResponse[].class);
        ReportResponse[] body = response.getBody();
        return body == null ? List.of() : Arrays.asList(body.clone());
    }

    private WorkUploadResponse forwardToStorage(Long workId, String studentName, MultipartFile file) {
        String url = storageUrl + "/works";
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("workId", workId);
        body.add("studentName", studentName);
        body.add("file", file.getResource());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        ResponseEntity<WorkUploadResponse> response = restTemplate.postForEntity(url, requestEntity, WorkUploadResponse.class);
        return response.getBody();
    }

    private ReportResponse forwardToAnalysis(WorkUploadResponse work, MultipartFile file) {
        try {
            String contentBase64 = Base64.getEncoder().encodeToString(file.getBytes());
            AnalysisRequest analysisRequest = new AnalysisRequest(work.workId(), work.studentName(),
                    work.originalFilename(), contentBase64);
            String url = analysisUrl + "/reports";
            return restTemplate.postForObject(url, analysisRequest, ReportResponse.class);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to forward analysis request", e);
        }
    }

    private void ensureWorkExists(Long workId) {
        String url = storageUrl + "/works/work/" + workId;
        ResponseEntity<WorkUploadResponse[]> response = restTemplate.getForEntity(url, WorkUploadResponse[].class);
        WorkUploadResponse[] body = response.getBody();
        if (body == null || body.length == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Work with id " + workId + " not found");
        }
    }
}
