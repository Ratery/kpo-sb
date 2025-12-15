package com.example.storage.repository;

import com.example.storage.model.Work;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkRepository extends JpaRepository<Work, Long> {
    boolean existsByWorkId(Long workId);

    List<Work> findByWorkId(Long workId);
}
