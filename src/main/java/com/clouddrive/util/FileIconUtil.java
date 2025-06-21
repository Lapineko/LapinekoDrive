package com.clouddrive.util;

import javax.swing.*;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * 文件图标工具类
 */
public class FileIconUtil {
    private static final Map<String, Icon> iconCache = new HashMap<>();
    
    // 图标路径
    private static final String ICON_PATH = System.getProperty("user.dir") + "/src/main/resources/icons/FileType/";
    
    // 图标后缀映射 - 将文件扩展名映射到对应的图标文件
    private static final Map<String, String> iconMapping = new HashMap<>();
    
    // 默认图标
    private static final String DEFAULT_ICON = "unknown.png";
    private static final String FOLDER_ICON = "folder.png";
    
    static {
        // 初始化图标映射
        // 图片文件
        iconMapping.put("jpg", "jpg.png");
        iconMapping.put("jpeg", "jpg.png");
        iconMapping.put("png", "png.png");
        iconMapping.put("gif", "png.png");
        iconMapping.put("bmp", "png.png");
        
        // 文档文件
        iconMapping.put("doc", "word.png");
        iconMapping.put("docx", "word.png");
        iconMapping.put("xls", "excel.png");
        iconMapping.put("xlsx", "excel.png");
        iconMapping.put("ppt", "ppt.png");
        iconMapping.put("pptx", "ppt.png");
        iconMapping.put("pdf", "pdf.png");
        iconMapping.put("txt", "txt.png");
        iconMapping.put("md", "md.png");
        
        // 编程文件
        iconMapping.put("java", "java.png");
        iconMapping.put("class", "class.png");
        iconMapping.put("jar", "jar.png");
        iconMapping.put("py", "py.png");
        iconMapping.put("js", "js.png");
        iconMapping.put("html", "html.png");
        iconMapping.put("json", "json.png");
        iconMapping.put("yml", "yml.png");
        iconMapping.put("yaml", "yml.png");
        iconMapping.put("sql", "sql.png");
        
        // 压缩文件
        iconMapping.put("zip", "archive.png");
        iconMapping.put("rar", "archive.png");
        iconMapping.put("7z", "archive.png");
        iconMapping.put("tar", "archive.png");
        iconMapping.put("gz", "archive.png");
        
        // 媒体文件
        iconMapping.put("mp3", "mp3.png");
        iconMapping.put("wav", "mp3.png");
        iconMapping.put("mp4", "mp4.png");
        iconMapping.put("mov", "mp4.png");
        iconMapping.put("avi", "mp4.png");
        iconMapping.put("ogg", "ogg.png");
        // 其他文件
        iconMapping.put("exe", "exe.png");
        iconMapping.put("msi", "exe.png");
        iconMapping.put("csv", "csv.png");
        iconMapping.put("lnk", "shortcut.png");
    }
    
    /**
     * 获取文件类型对应的图标
     * @param fileType 文件类型或扩展名
     * @return 图标
     */
    public static Icon getFileTypeIcon(String fileType) {
        if (fileType == null) {
            return getDefaultFileIcon();
        }
        
        // 如果已经缓存了图标，直接返回
        if (iconCache.containsKey(fileType)) {
            return iconCache.get(fileType);
        }
        
        Icon icon;
        
        // 处理文件夹
        if ("文件夹".equals(fileType)) {
            icon = loadIconFromFile(FOLDER_ICON);
        } else {
            // 移除扩展名可能包含的点号
            String cleanType = fileType.startsWith(".") ? fileType.substring(1).toLowerCase() : fileType.toLowerCase();
            
            // 获取对应的图标文件名
            String iconFileName = iconMapping.getOrDefault(cleanType, DEFAULT_ICON);
            
            // 加载图标
            icon = loadIconFromFile(iconFileName);
            
            // 如果获取失败，使用默认图标
            if (icon == null) {
                icon = getDefaultFileIcon();
            }
        }
        
        // 缓存图标
        iconCache.put(fileType, icon);
        return icon;
    }
    
    /**
     * 从文件加载图标
     * @param iconFileName 图标文件名
     * @return 图标，如果加载失败则返回null
     */
    private static Icon loadIconFromFile(String iconFileName) {
        try {
            File iconFile = new File(ICON_PATH + iconFileName);
            if (iconFile.exists()) {
                return new ImageIcon(iconFile.getAbsolutePath());
            } else if ("shortcut.png".equals(iconFileName)) {
                // 如果shortcut.png不存在，尝试使用exe.png作为快捷方式的图标
                File exeIconFile = new File(ICON_PATH + "exe.png");
                if (exeIconFile.exists()) {
                    return new ImageIcon(exeIconFile.getAbsolutePath());
                }
            }
        } catch (Exception e) {
            System.err.println("加载图标失败: " + iconFileName + " - " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * 获取默认文件图标
     */
    private static Icon getDefaultFileIcon() {
        return loadIconFromFile(DEFAULT_ICON);
    }
} 