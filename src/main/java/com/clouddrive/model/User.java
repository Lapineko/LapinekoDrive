package com.clouddrive.model;

import java.util.Date;

/**
 * 用户模型类
 * 存储用户的基本信息
 */
public class User {
    private int id;
    private String username;
    private String password;
    private String email;
    private String phoneNumber;
    private Date registrationDate;
    private Date lastLoginTime;
    private long totalSpace;
    private long usedSpace;
    
    /**
     * 默认构造函数
     */
    public User() {
    }
    
    /**
     * 带参构造函数
     * 
     * @param id 用户ID
     * @param username 用户名
     * @param password 密码
     * @param email 邮箱
     * @param phoneNumber 电话号码
     * @param registrationDate 注册日期
     * @param lastLoginTime 最后登录时间
     * @param totalSpace 总空间
     * @param usedSpace 已用空间
     */
    public User(int id, String username, String password, String email, String phoneNumber,
                Date registrationDate, Date lastLoginTime, long totalSpace, long usedSpace) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.registrationDate = registrationDate;
        this.lastLoginTime = lastLoginTime;
        this.totalSpace = totalSpace;
        this.usedSpace = usedSpace;
    }
    
    // Getters and Setters
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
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
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public Date getRegistrationDate() {
        return registrationDate;
    }
    
    public void setRegistrationDate(Date registrationDate) {
        this.registrationDate = registrationDate;
    }
    
    public Date getLastLoginTime() {
        return lastLoginTime;
    }
    
    public void setLastLoginTime(Date lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }
    
    public long getTotalSpace() {
        return totalSpace;
    }
    
    public void setTotalSpace(long totalSpace) {
        this.totalSpace = totalSpace;
    }
    
    public long getUsedSpace() {
        return usedSpace;
    }
    
    public void setUsedSpace(long usedSpace) {
        this.usedSpace = usedSpace;
    }
    
    /**
     * 获取用户可用空间
     * 
     * @return 可用空间大小
     */
    public long getAvailableSpace() {
        return totalSpace - usedSpace;
    }
    
    /**
     * 获取空间使用百分比
     * 
     * @return 使用百分比
     */
    public double getUsagePercentage() {
        if (totalSpace == 0) {
            return 0;
        }
        return (double) usedSpace / totalSpace * 100;
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", registrationDate=" + registrationDate +
                ", lastLoginTime=" + lastLoginTime +
                ", totalSpace=" + totalSpace +
                ", usedSpace=" + usedSpace +
                '}';
    }
} 