package com.example.continuetask.api.user.dto;

public class UserBindRequest {
    private String openid;
    private String xhsAccount;
    private String xhsName;
    private String avatarUrl;
    private String phone;
    private String address;

    public String getOpenid() { return openid; }
    public void setOpenid(String openid) { this.openid = openid; }
    public String getXhsAccount() { return xhsAccount; }
    public void setXhsAccount(String xhsAccount) { this.xhsAccount = xhsAccount; }
    public String getXhsName() { return xhsName; }
    public void setXhsName(String xhsName) { this.xhsName = xhsName; }
    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}

