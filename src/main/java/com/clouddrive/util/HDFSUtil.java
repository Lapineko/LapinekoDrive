package com.clouddrive.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.*;

/**
 * Hadoop分布式文件系统工具类
 * 提供与HDFS交互的基本操作
 */
public class HDFSUtil {
    private static String HDFS_URL = "hdfs://localhost:9000";
    private static final Configuration CONFIG;

    static {
        CONFIG = new Configuration();
        
        // 尝试从配置文件加载HDFS URL
        try {
            Properties props = new Properties();
            InputStream input = HDFSUtil.class.getClassLoader().getResourceAsStream("hdfs.properties");
            if (input != null) {
                props.load(input);
                String configUrl = props.getProperty("hdfs.url");
                if (configUrl != null && !configUrl.isEmpty()) {
                    HDFS_URL = configUrl;
                }
                input.close();
            }
        } catch (Exception e) {
            System.err.println("无法从配置文件加载HDFS URL，使用默认值: " + e.getMessage());
        }
        
        CONFIG.set("fs.defaultFS", HDFS_URL);
    }

    /**
     * 从HDFS下载文件到本地
     * 
     * @param hdfsFilePath HDFS上的文件路径
     * @param localFilePath 本地文件保存路径
     * @throws IOException IO异常
     */
    public static void downloadFile(String hdfsFilePath, String localFilePath) throws IOException {
        try (FileSystem fileSystem = FileSystem.get(CONFIG)) {
            Path remotePath = new Path(hdfsFilePath);
            Path localPath = new Path(localFilePath);
                        fileSystem.copyToLocalFile(false, remotePath, localPath, true);
        }
    }

    /**
     * 上传本地文件到HDFS
     * 
     * @param localFilePath 本地文件路径
     * @param hdfsFilePath HDFS保存路径
     * @throws IOException IO异常
     */
    public static void uploadFile(String localFilePath, String hdfsFilePath) throws IOException {
        try (FileSystem fileSystem = FileSystem.get(CONFIG)) {
            Path localPath = new Path(localFilePath);
            Path remotePath = new Path(hdfsFilePath);
            fileSystem.copyFromLocalFile(localPath, remotePath);
        }
    }

    /**
     * 在HDFS中创建目录
     * 
     * @param directoryPath 要创建的目录路径
     * @return 是否创建成功
     * @throws IOException IO异常
     */
    public static boolean createDirectory(String directoryPath) throws IOException {
        try (FileSystem fileSystem = FileSystem.get(CONFIG)) {
            Path dirPath = new Path(directoryPath);
            return fileSystem.mkdirs(dirPath);
        }
    }

    /**
     * 删除HDFS中的文件或目录
     * 
     * @param path 要删除的路径
     * @param recursive 是否递归删除
     * @return 是否删除成功
     * @throws IOException IO异常
     */
    public static boolean deleteFileOrDirectory(String path, boolean recursive) throws IOException {
        try (FileSystem fileSystem = FileSystem.get(CONFIG)) {
            Path targetPath = new Path(path);
            return fileSystem.delete(targetPath, recursive);
        }
    }

    /**
     * 获取指定目录下的所有文件
     * 
     * @param directoryPath 目录路径
     * @return 文件状态列表
     * @throws IOException IO异常
     */
    public static List<FileStatus> listFiles(String directoryPath) throws IOException {
        List<FileStatus> filesList = new ArrayList<>();
        try (FileSystem fileSystem = FileSystem.get(CONFIG)) {
            Path dirPath = new Path(directoryPath);
            RemoteIterator<LocatedFileStatus> filesIterator = fileSystem.listFiles(dirPath, false);
            while (filesIterator.hasNext()) {
                filesList.add(filesIterator.next());
            }
        }
        return filesList;
    }

    /**
     * 获取指定目录下的所有子目录
     * 
     * @param directoryPath 目录路径
     * @return 子目录状态列表
     * @throws IOException IO异常
     */
    public static List<FileStatus> listSubDirectories(String directoryPath) throws IOException {
        List<FileStatus> directoriesList = new ArrayList<>();
        try (FileSystem fileSystem = FileSystem.get(CONFIG)) {
            Path dirPath = new Path(directoryPath);
            FileStatus[] fileStatuses = fileSystem.listStatus(dirPath);
            if (fileStatuses != null) {
                for (FileStatus status : fileStatuses) {
                    if (status.isDirectory()) {
                        directoriesList.add(status);
                    }
                }
            }
        }
        return directoriesList;
    }
    
    /**
     * 检查HDFS中文件或目录是否存在
     * 
     * @param path 路径
     * @return 是否存在
     * @throws IOException IO异常
     */
    public static boolean exists(String path) throws IOException {
        try (FileSystem fileSystem = FileSystem.get(CONFIG)) {
            Path hdfsPath = new Path(path);
            return fileSystem.exists(hdfsPath);
        }
    }
    
    /**
     * 获取文件或目录的详细信息
     * 
     * @param path 路径
     * @return 文件状态对象
     * @throws IOException IO异常
     */
    public static FileStatus getFileStatus(String path) throws IOException {
        try (FileSystem fileSystem = FileSystem.get(CONFIG)) {
            Path hdfsPath = new Path(path);
            return fileSystem.getFileStatus(hdfsPath);
        }
    }

    /**
     * 重命名HDFS中的文件或目录
     * 
     * @param oldPath 原路径
     * @param newPath 新路径
     * @return 是否重命名成功
     * @throws IOException IO异常
     */
    public static boolean rename(String oldPath, String newPath) throws IOException {
        try (FileSystem fileSystem = FileSystem.get(CONFIG)) {
            Path srcPath = new Path(oldPath);
            Path dstPath = new Path(newPath);
            return fileSystem.rename(srcPath, dstPath);
        }
    }
} 