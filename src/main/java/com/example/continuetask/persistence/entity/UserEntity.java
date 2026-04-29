package com.example.continuetask.persistence.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("`user`")
public class UserEntity {
    /** 使用雪花 ID，避免本地库未给 id 配 AUTO_INCREMENT 时首次微信登录插入失败 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String openid;

    /** 集成测试登录名（可选） */
    private String username;

    @TableField("password_hash")
    private String passwordHash;

    @TableField("xhs_account")
    private String xhsAccount;

    @TableField("xhs_name")
    private String xhsName;

    @TableField("avatar_url")
    private String avatarUrl;

    private String phone;

    private String address;

    @TableField("total_points")
    private Integer totalPoints;

    @TableField("continuous_num")
    private Integer continuousDays;

    @TableField("max_continuous_num")
    private Integer maxContinuousDays;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getXhsAccount() {
        return xhsAccount;
    }

    public void setXhsAccount(String xhsAccount) {
        this.xhsAccount = xhsAccount;
    }

    public String getXhsName() {
        return xhsName;
    }

    public void setXhsName(String xhsName) {
        this.xhsName = xhsName;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(Integer totalPoints) {
        this.totalPoints = totalPoints;
    }

    public Integer getContinuousDays() {
        return continuousDays;
    }

    public void setContinuousDays(Integer continuousDays) {
        this.continuousDays = continuousDays;
    }

    public Integer getMaxContinuousDays() {
        return maxContinuousDays;
    }

    public void setMaxContinuousDays(Integer maxContinuousDays) {
        this.maxContinuousDays = maxContinuousDays;
    }
}

