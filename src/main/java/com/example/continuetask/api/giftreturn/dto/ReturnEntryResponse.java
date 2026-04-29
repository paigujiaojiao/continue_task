package com.example.continuetask.api.giftreturn.dto;

public class ReturnEntryResponse {
    private boolean allowed;
    private Long postId;

    public boolean isAllowed() {
        return allowed;
    }

    public void setAllowed(boolean allowed) {
        this.allowed = allowed;
    }

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }
}
