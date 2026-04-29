package com.example.continuetask.api.giftreturn.dto;

import jakarta.validation.constraints.NotNull;

public class ReturnLikeRequest {
    @NotNull
    private Long postId;

    /**
     * 1=点赞, 0=取消点赞
     * 不传则自动 toggle
     */
    private Integer action;

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public Integer getAction() {
        return action;
    }

    public void setAction(Integer action) {
        this.action = action;
    }
}
