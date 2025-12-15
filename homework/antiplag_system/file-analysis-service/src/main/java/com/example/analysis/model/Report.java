package com.example.analysis.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "reports")
public class Report {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long workId;
    private String studentName;
    private String checksum;
    private boolean plagiarized;
    private String status;
    private Instant createdAt;

    public Report() {
    }

    public Report(Long workId, String studentName, String checksum, boolean plagiarized, String status, Instant createdAt) {
        this.workId = workId;
        this.studentName = studentName;
        this.checksum = checksum;
        this.plagiarized = plagiarized;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getWorkId() {
        return workId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getChecksum() {
        return checksum;
    }

    public boolean isPlagiarized() {
        return plagiarized;
    }

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setWorkId(Long workId) {
        this.workId = workId;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public void setChecksum(String checksum) {
        this.checksum = checksum;
    }

    public void setPlagiarized(boolean plagiarized) {
        this.plagiarized = plagiarized;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
