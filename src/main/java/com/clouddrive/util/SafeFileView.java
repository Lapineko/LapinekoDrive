package com.clouddrive.util;

import javax.swing.*;
import javax.swing.filechooser.FileSystemView;
import javax.swing.filechooser.FileView;
import java.awt.*;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * 安全的FileView实现，避免JFileChooser在获取图标时产生NullPointerException
 * 同时使用缓存提升性能
 */
public class SafeFileView extends FileView {
    // 图标缓存
    private final Map<String, Icon> iconCache = new HashMap<>();
    
    // 对扩展名进行缓存，避免重复计算
    private final Map<String, String> extensionCache = new HashMap<>();
    
    // 获取系统默认的FileSystemView
    private final FileSystemView fsv = FileSystemView.getFileSystemView();
    
    // 默认图标
    private final Icon defaultIcon;
    
    /**
     * 构造函数
     */
    public SafeFileView() {
        // 使用系统默认文件图标
        Icon icon = UIManager.getIcon("FileView.fileIcon");
        if (icon != null) {
            defaultIcon = icon;
        } else {
            // 如果UIManager中没有默认图标，使用我们自定义的未知文件图标
            defaultIcon = FileIconUtil.getFileTypeIcon("unknown");
        }
    }

    @Override
    public String getName(File f) {
        return null; // 使用默认名称
    }

    @Override
    public String getDescription(File f) {
        return null; // 使用默认描述
    }

    @Override
    public String getTypeDescription(File f) {
        return null; // 使用默认类型描述
    }

    @Override
    public Boolean isTraversable(File f) {
        // 文件夹可遍历
        return f.isDirectory();
    }
    
    /**
     * 获取文件图标
     */
    @Override
    public Icon getIcon(File f) {
        if (f == null) {
            return defaultIcon;
        }
        
        try {
            // 尝试使用系统默认图标
            if (f.isDirectory()) {
                return fsv.getSystemIcon(f);
            }
            
            String name = f.getName();
            
    
            if (name.toLowerCase().endsWith(".lnk")) {
                try {
                    // 尝试获取系统图标
                    Icon icon = fsv.getSystemIcon(f);
                    if (icon != null) {
                        return icon;
                    }
                } catch (Exception e) {
                    System.err.println("获取快捷方式图标错误: " + e.getMessage());
                }
                
                // 如果系统图标获取失败，使用自定义的快捷方式图标
                Icon lnkIcon = FileIconUtil.getFileTypeIcon("lnk");
                if (lnkIcon != null) {
                    return lnkIcon;
                }
                
                // 如果自定义图标也不存在，返回默认图标
                return defaultIcon;
            }
            
            // 对于普通文件，使用扩展名缓存
            String extension = getExtension(f);
            
            // 检查缓存
            if (iconCache.containsKey(extension)) {
                return iconCache.get(extension);
            }
            
            // 先尝试获取系统图标
            Icon icon = fsv.getSystemIcon(f);
            
            // 如果系统图标获取失败，使用自定义图标
            if (icon == null) {
                icon = FileIconUtil.getFileTypeIcon(extension);
            }
            
            // 如果仍然为空，使用默认图标
            if (icon == null) {
                icon = defaultIcon;
            }
            
            // 缓存图标
            iconCache.put(extension, icon);
            return icon;
            
        } catch (Exception e) {
            System.err.println("获取图标错误: " + e.getMessage());
            return defaultIcon;
        }
    }
    
    /**
     * 获取文件扩展名
     */
    private String getExtension(File f) {
        if (f == null) {
            return "";
        }
        
        String name = f.getName();
        
        // 检查缓存
        if (extensionCache.containsKey(name)) {
            return extensionCache.get(name);
        }
        
        // 获取扩展名
        String extension = "";
        int i = name.lastIndexOf('.');
        if (i > 0 && i < name.length() - 1) {
            extension = name.substring(i + 1).toLowerCase();
        }
        
        // 缓存扩展名
        extensionCache.put(name, extension);
        return extension;
    }
} 