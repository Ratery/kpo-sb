package com.example.analysis.service;

import com.example.analysis.api.AnalysisRequest;
import com.example.analysis.model.Report;
import com.example.analysis.repository.ReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

@Service
public class ReportService {

    private final ReportRepository reportRepository;

    public ReportService(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    @Transactional
    public Report analyze(AnalysisRequest request) {
        String checksum = calculateChecksum(request.contentBase64());
        boolean plagiarized = reportRepository
                .findFirstByWorkIdAndChecksumAndStudentNameNotOrderByCreatedAtAsc(request.workId(), checksum, request.studentName())
                .isPresent();

        Report report = new Report(request.workId(), request.studentName(), checksum,
                plagiarized, "COMPLETED", Instant.now());
        return reportRepository.save(report);
    }

    public List<Report> findByWork(Long workId) {
        return reportRepository.findByWorkId(workId);
    }

    private String calculateChecksum(String base64Content) {
        try {
            byte[] bytes = Base64.getDecoder().decode(base64Content);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(bytes);
            StringBuilder builder = new StringBuilder();
            for (byte b : hash) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not supported", e);
        }
    }
}
