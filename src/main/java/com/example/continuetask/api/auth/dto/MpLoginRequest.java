package com.example.continuetask.api.auth.dto;

import jakarta.validation.constraints.NotBlank;

public class MpLoginRequest {
    @NotBlank
    private String code;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
