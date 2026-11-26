package com.example.library.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 系统用户，管理员与读者共用一张表，通过 role 区分。
 */
public class User {

    private Long id;
    private String username;
    private String password;
    private String realName;
    private String role;
    private String phone;
    private String email;
    private Integer status;
    private LocalDateTime createTime;

    /** 读者当前在借数量，仅在读者列表中回填 */
    private Integer borrowingCount;

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public String getRoleText() {
        return isAdmin() ? "管理员" : "读者";
    }

    public String getStatusText() {
        return status != null && status == 1 ? "正常" : "停用";
    }

    public String getCreateTimeText() {
        return createTime == null ? "" : createTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public Integer getBorrowingCount() {
        return borrowingCount;
    }

    public void setBorrowingCount(Integer borrowingCount) {
        this.borrowingCount = borrowingCount;
    }
}
