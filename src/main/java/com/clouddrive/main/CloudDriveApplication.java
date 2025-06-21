package com.clouddrive.main;

import com.clouddrive.view.LoginFrame;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.util.Enumeration;

/**
 * 云盘应用程序的主类。
 * 启动登录界面。
 */
public class CloudDriveApplication {
    /**
     * 设置全局用户界面（UI）字体。
     * 遍历UIManager中的所有键，如果对应的值是FontUIResource的实例，
     * 则将其替换为指定的字体。
     *
     * @param font 要设置为全局UI的 {@link FontUIResource} 字体资源。
     */
    private static void setUIFont(FontUIResource font) {
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof FontUIResource) {
                UIManager.put(key, font); // 将匹配到的UI元素的字体设置为指定字体
            }
        }
    }

    /**
     * 配置全局JFileChooser组件的默认文本。
     * 此方法通过 {@link UIManager#put(Object, Object)} 方法
     * 为文件选择器的各个按钮、标签和提示文本设置字符串。
     */
    private static void configureFileChooser() {
        // 为JFileChooser的各部分设置文本
        UIManager.put("FileChooser.openButtonText", "打开");
        UIManager.put("FileChooser.cancelButtonText", "取消");
        UIManager.put("FileChooser.lookInLabelText", "查看");
        UIManager.put("FileChooser.fileNameLabelText", "文件名");
        UIManager.put("FileChooser.filesOfTypeLabelText", "文件类型");
        UIManager.put("FileChooser.saveButtonText", "保存");
        UIManager.put("FileChooser.saveInLabelText", "保存到");
        UIManager.put("FileChooser.openDialogTitleText", "打开");
        UIManager.put("FileChooser.saveDialogTitleText", "保存");
        UIManager.put("FileChooser.cancelButtonToolTipText", "取消对话框");
        UIManager.put("FileChooser.openButtonToolTipText", "打开选择的文件");
        UIManager.put("FileChooser.saveButtonToolTipText", "保存选择的文件");
        UIManager.put("FileChooser.directoryOpenButtonText", "打开");
        UIManager.put("FileChooser.directoryOpenButtonToolTipText", "打开选择的目录");
        UIManager.put("FileChooser.upFolderToolTipText", "向上一级");
        UIManager.put("FileChooser.homeFolderToolTipText", "主目录");
        UIManager.put("FileChooser.newFolderToolTipText", "新建文件夹");
        UIManager.put("FileChooser.listViewButtonToolTipText", "列表");
        UIManager.put("FileChooser.detailsViewButtonToolTipText", "详细信息");
        UIManager.put("FileChooser.fileNameHeaderText", "名称");
        UIManager.put("FileChooser.fileSizeHeaderText", "大小");
        UIManager.put("FileChooser.fileTypeHeaderText", "类型");
        UIManager.put("FileChooser.fileDateHeaderText", "修改日期");
        UIManager.put("FileChooser.fileAttrHeaderText", "属性");
        UIManager.put("FileChooser.acceptAllFileFilterText", "所有文件");
    }

    /**
     * 配置全局JOptionPane组件的图标和布局。
     * 此方法尝试加载自定义图标用于信息、错误、警告和问题对话框。
     * 同时，调整了图标内边距、消息区边框、按钮区边框以及对话框的最小尺寸。
     */
    private static void configureOptionPane() {
        try {
            int iconWidth = 24;
            int iconHeight = 24;

            // 加载并缩放自定义对话框图标
            ImageIcon infoIcon = loadAndResizeIcon(System.getProperty("user.dir") + "/src/main/resources/icons/dialog/info.png", iconWidth, iconHeight);
            ImageIcon errorIcon = loadAndResizeIcon(System.getProperty("user.dir") + "/src/main/resources/icons/dialog/error.png", iconWidth, iconHeight);
            ImageIcon warningIcon = loadAndResizeIcon(System.getProperty("user.dir") + "/src/main/resources/icons/dialog/warning.png", iconWidth, iconHeight);
            ImageIcon questionIcon = loadAndResizeIcon(System.getProperty("user.dir") + "/src/main/resources/icons/dialog/question.png", iconWidth, iconHeight);

            // 设置JOptionPane的自定义图标
            if (infoIcon != null) UIManager.put("OptionPane.informationIcon", infoIcon);
            if (errorIcon != null) UIManager.put("OptionPane.errorIcon", errorIcon);
            if (warningIcon != null) UIManager.put("OptionPane.warningIcon", warningIcon);
            if (questionIcon != null) UIManager.put("OptionPane.questionIcon", questionIcon);
        } catch (Exception e) {
            System.err.println("无法加载自定义图标: " + e.getMessage());
        }

        // 调整JOptionPane的布局和尺寸
        UIManager.put("OptionPane.iconPadding", 5);
        UIManager.put("OptionPane.messageAreaBorder", BorderFactory.createEmptyBorder(5, 5, 5, 5));
        UIManager.put("OptionPane.buttonAreaBorder", BorderFactory.createEmptyBorder(5, 5, 5, 5));
        UIManager.put("OptionPane.minimumSize", new Dimension(250, 100)); // 设置对话框的最小尺寸
    }

    /**
     * 加载指定路径的图像文件，并将其调整为指定的宽度和高度。
     *
     * @param path 图像文件的路径。
     * @param width 调整后图像的目标宽度。
     * @param height 调整后图像的目标高度。
     * @return 调整大小后的 {@link ImageIcon} 对象；如果加载或调整失败，则返回 {@code null}。
     */
    private static ImageIcon loadAndResizeIcon(String path, int width, int height) {
        try {
            ImageIcon icon = new ImageIcon(path);
            if (icon.getIconWidth() <= 0) { // 检查图标是否有效加载
                return null;
            }
            Image img = icon.getImage();
            Image resizedImg = img.getScaledInstance(width, height, Image.SCALE_SMOOTH); // 平滑缩放图像
            return new ImageIcon(resizedImg);
        } catch (Exception e) {
            System.err.println("无法加载图标: " + path + " - " + e.getMessage());
            return null;
        }
    }

    /**
     * 应用程序的主入口点。
     * 初始化UI设置（如观感、全局字体、文件选择器和消息对话框的配置），
     * 然后在事件调度线程中创建并显示登录窗口。
     *
     * @param args 命令行参数（未使用）。
     */
    public static void main(String[] args) {
        try {
            // 设置应用程序的观感为当前系统的默认观感
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            // 设置全局字体
            setUIFont(new FontUIResource("Microsoft YaHei", Font.PLAIN, 14));

            // 配置文件选择器的本地化文本
            configureFileChooser();

            // 配置消息对话框的图标和布局
            configureOptionPane();

        } catch (Exception e) {
            e.printStackTrace(); // 打印初始化UI时发生的异常
        }

        // 在事件调度线程中创建并显示登录窗口
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame().setVisible(true); // 创建并显示登录界面
            }
        });
    }
}