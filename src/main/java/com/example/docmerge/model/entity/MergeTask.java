package com.example.docmerge.model.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "merge_task")
public class MergeTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String taskName;
    private String status;

    @ElementCollection
    @CollectionTable(name = "merge_task_file_ids", joinColumns = @JoinColumn(name = "task_id"))
    @Column(name = "file_id")
    private List<Long> fileIds = new ArrayList<>();

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String resultContent;

    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }
    public List<Long> getFileIds() { return fileIds; }
    public void setFileIds(List<Long> fileIds) { this.fileIds = fileIds; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getResultContent() { return resultContent; }
    public void setResultContent(String resultContent) { this.resultContent = resultContent; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
