package com.clouddrive.model;

import java.util.Date;

/**
 * 云盘文件模型类
 * 存储文件的基本信息
 */
public class CloudFile {
    private int id;
    private String name;
    private String path;
    private String hdfsPath;
    private long size;
    private String type;
    private Date uploadTime;
    private Date lastModified;
    private int userId;
    private int parentId;
    private boolean isDirectory;
    
    /**
     * 默认构造函数
     */
    public CloudFile() {
    }
    
    /**
     * 带参构造函数
     * 
     * @param id 文件ID
     * @param name 文件名
     * @param path 文件路径
     * @param hdfsPath HDFS上的路径
     * @param size 文件大小
     * @param type 文件类型
     * @param uploadTime 上传时间
     * @param lastModified 最后修改时间
     * @param userId 所属用户ID
     * @param parentId 父目录ID
     * @param isDirectory 是否为目录
     */
    public CloudFile(int id, String name, String path, String hdfsPath, long size, String type,
                     Date uploadTime, Date lastModified, int userId, int parentId, boolean isDirectory) {
        this.id = id;
        this.name = name;
        this.path = path;
        this.hdfsPath = hdfsPath;
        this.size = size;
        this.type = type;
        this.uploadTime = uploadTime;
        this.lastModified = lastModified;
        this.userId = userId;
        this.parentId = parentId;
        this.isDirectory = isDirectory;
    }
    
    // Getters and Setters
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getPath() {
        return path;
    }
    
    public void setPath(String path) {
        this.path = path;
    }
    
    public String getHdfsPath() {
        return hdfsPath;
    }
    
    public void setHdfsPath(String hdfsPath) {
        this.hdfsPath = hdfsPath;
    }
    
    public long getSize() {
        return size;
    }
    
    public void setSize(long size) {
        this.size = size;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public Date getUploadTime() {
        return uploadTime;
    }
    
    public void setUploadTime(Date uploadTime) {
        this.uploadTime = uploadTime;
    }
    
    public Date getLastModified() {
        return lastModified;
    }
    
    public void setLastModified(Date lastModified) {
        this.lastModified = lastModified;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public int getParentId() {
        return parentId;
    }
    
    public void setParentId(int parentId) {
        this.parentId = parentId;
    }
    
    public boolean isDirectory() {
        return isDirectory;
    }
    
    public void setDirectory(boolean directory) {
        isDirectory = directory;
    }
    
    /**
     * 获取格式化文件大小
     * 
     * @return 格式化后的文件大小字符串
     */
    public String getFormattedSize() {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
        }
    }
    
    @Override
    public String toString() {
        return "CloudFile{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", path='" + path + '\'' +
                ", hdfsPath='" + hdfsPath + '\'' +
                ", size=" + size +
                ", type='" + type + '\'' +
                ", uploadTime=" + uploadTime +
                ", lastModified=" + lastModified +
                ", userId=" + userId +
                ", parentId=" + parentId +
                ", isDirectory=" + isDirectory +
                '}';
    }
} 