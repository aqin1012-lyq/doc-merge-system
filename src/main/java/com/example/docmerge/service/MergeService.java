package com.example.docmerge.service;

import com.example.docmerge.model.dto.CreateTaskRequest;
import com.example.docmerge.model.entity.MergeTask;

import java.io.IOException;
import java.util.List;

public interface MergeService {
    MergeTask createTask(CreateTaskRequest request) throws IOException;
    List<MergeTask> findAllTasks();
    MergeTask findTask(Long id);
    byte[] exportTxt(Long taskId) throws IOException;
}
