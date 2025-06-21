package com.clouddrive.util;

import javax.swing.*;
import java.awt.*;

/**
 * 消息对话框工具类
 * 提供优化的消息对话框显示，解决图标显示不完整的问题
 */
public class MessageUtil {
    
    /**
     * 显示信息消息对话框
     * 
     * @param parentComponent 父组件
     * @param message 消息内容
     * @param title 标题
     */
    public static void showInfoMessage(Component parentComponent, String message, String title) {
        // 直接使用UIManager配置的图标
        JOptionPane.showMessageDialog(
                parentComponent,
                message,
                title,
                JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    /**
     * 显示警告消息对话框
     * 
     * @param parentComponent 父组件
     * @param message 消息内容
     * @param title 标题
     */
    public static void showWarningMessage(Component parentComponent, String message, String title) {
        JOptionPane.showMessageDialog(
                parentComponent,
                message,
                title,
                JOptionPane.WARNING_MESSAGE
        );
    }
    
    /**
     * 显示错误消息对话框
     * 
     * @param parentComponent 父组件
     * @param message 消息内容
     * @param title 标题
     */
    public static void showErrorMessage(Component parentComponent, String message, String title) {
        JOptionPane.showMessageDialog(
                parentComponent,
                message,
                title,
                JOptionPane.ERROR_MESSAGE
        );
    }
    
    /**
     * 显示确认对话框
     * 
     * @param parentComponent 父组件
     * @param message 消息内容
     * @param title 标题
     * @return 用户选择的选项
     */
    public static int showConfirmDialog(Component parentComponent, String message, String title) {
        return JOptionPane.showConfirmDialog(
                parentComponent,
                message,
                title,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
    }
} 