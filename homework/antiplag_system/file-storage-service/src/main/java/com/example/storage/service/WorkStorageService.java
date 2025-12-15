package com.example.storage.service;

import com.example.storage.model.Work;
import com.example.storage.repository.WorkRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

@Service
public class WorkStorageService {

    private final WorkRepository workRepository;

    private final Path basePath;

    public WorkStorageService(WorkRepository workRepository,
                              @Value("${storage.base-path:/data/files}") String basePath) throws IOException {
        this.workRepository = workRepository;
        this.basePath = Path.of(basePath);
        Files.createDirectories(this.basePath);
    }

    @Transactional
    public Work storeWork(Long workId, String studentName, MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename();
        Path workDir = basePath.resolve(String.valueOf(workId));
        Files.createDirectories(workDir);
        Path target = workDir.resolve(System.currentTimeMillis() + "-" + filename);
        FileCopyUtils.copy(file.getBytes(), target.toFile());

        Work work = new Work(workId, studentName, filename, target.toString(), Instant.now());
        return workRepository.save(work);
    }

    public Resource loadContent(Long id) {
        Work work = workRepository.findById(id).orElseThrow(() -> new WorkNotFoundException(id));
        return new FileSystemResource(work.getStoredPath());
    }

    public Work getWork(Long id) {
        return workRepository.findById(id).orElseThrow(() -> new WorkNotFoundException(id));
    }

    public boolean existsForWorkId(Long workId) {
        return workRepository.existsByWorkId(workId);
    }

    public java.util.List<Work> findByWorkId(Long workId) {
        return workRepository.findByWorkId(workId);
    }
}
