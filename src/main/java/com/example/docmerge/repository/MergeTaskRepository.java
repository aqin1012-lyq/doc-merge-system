package com.example.docmerge.repository;

import com.example.docmerge.model.entity.MergeTask;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MergeTaskRepository extends JpaRepository<MergeTask, Long> {
}
