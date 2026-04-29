package com.example.continuetask.api.checkin.dto;

import jakarta.validation.constraints.NotNull;

public class CheckinSubmitRequest {
    @NotNull
    private Long taskId;
    private String imageUrl;
    private String content;

    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}

