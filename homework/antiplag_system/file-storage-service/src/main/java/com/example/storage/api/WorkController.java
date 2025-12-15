package com.example.storage.api;

import com.example.storage.model.Work;
import com.example.storage.service.WorkStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/works")
public class WorkController {

    private final WorkStorageService workStorageService;

    public WorkController(WorkStorageService workStorageService) {
        this.workStorageService = workStorageService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public WorkResponse uploadWork(@RequestParam Long workId,
                                   @RequestParam String studentName,
                                   @RequestPart("file") MultipartFile file) throws IOException {
        Work work = workStorageService.storeWork(workId, studentName, file);
        return WorkResponse.from(work);
    }

    @GetMapping("/{id}")
    public WorkResponse getWork(@PathVariable Long id) {
        return WorkResponse.from(workStorageService.getWork(id));
    }

    @GetMapping("/work/{workId}")
    public java.util.List<WorkResponse> getByWork(@PathVariable Long workId) {
        return workStorageService.findByWorkId(workId).stream().map(WorkResponse::from).toList();
    }

    @GetMapping("/{id}/content")
    public ResponseEntity<Resource> downloadWork(@PathVariable Long id) {
        Resource resource = workStorageService.loadContent(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + resource.getFilename())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}
