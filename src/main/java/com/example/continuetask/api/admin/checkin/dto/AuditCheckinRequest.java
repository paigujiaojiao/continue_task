package com.example.continuetask.api.admin.checkin.dto;

import jakarta.validation.constraints.NotNull;

public class AuditCheckinRequest {
    @NotNull
    private Long recordId;

    /**
     * 1 = APPROVED，2 = REJECTED
     */
    @NotNull
    private Integer status;

    private String rejectReason;

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }
}

