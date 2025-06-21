package com.clouddrive.view;

import com.clouddrive.controller.FileController;
import com.clouddrive.model.CloudFile;
import com.clouddrive.model.User;
import com.clouddrive.util.FileIconUtil;
import com.clouddrive.util.SafeFileView;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.DefaultCellEditor;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.DefaultTreeCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Image;
import java.util.ArrayList;
import java.util.Stack;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.dnd.*;


/**
 * 云盘主界面
 */
public class MainFrame extends JFrame {
    private static final String[] TABLE_HEADERS = {"选择", "文件名", "类型", "大小", "修改时间", "路径"};

    private User currentUser;
    private FileController fileController;
    private JTree directoryTree;
    private JTable fileTable;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private JProgressBar spaceProgressBar;
    private int currentDirectoryId; // 当前目录ID
    
    // 视图相关
    private boolean isThumbnailView = true; // 默认是缩略模式
    private JPanel fileDisplayPanel; // 文件显示面板，可以容纳表格或缩略图
    private JScrollPane fileScrollPane; // 文件滚动面板
    private JPanel thumbnailPanel; // 缩略图面板
    private JButton viewToggleButton; // 视图切换按钮
    private JPanel loadingPanel; // 加载指示器面板
    private JLabel loadingLabel; // 加载提示文本
    
    // 导航相关
    private JPanel navigationPanel; // 导航面板
    private JLabel pathLabel; // 路径标签
    private Stack<Integer> directoryHistory = new Stack<>(); // 目录历史记录
    
    // 图标路径
    private static final String UPLOAD_ICON_PATH = System.getProperty("user.dir") + "/src/main/resources/icons/upload.png";
    private static final String DOWNLOAD_ICON_PATH = System.getProperty("user.dir") + "/src/main/resources/icons/download.png";
    private static final String NEW_FOLDER_ICON_PATH = System.getProperty("user.dir") + "/src/main/resources/icons/newFolder.png";
    private static final String DELETE_ICON_PATH = System.getProperty("user.dir") + "/src/main/resources/icons/delete.png";
    private static final String REFRESH_ICON_PATH = System.getProperty("user.dir") + "/src/main/resources/icons/refresh.png";
    private static final String LOGOUT_ICON_PATH = System.getProperty("user.dir") + "/src/main/resources/icons/logout.png";
    private static final String LIST_VIEW_ICON_PATH = System.getProperty("user.dir") + "/src/main/resources/icons/listView.png";
    private static final String THUMBNAIL_VIEW_ICON_PATH = System.getProperty("user.dir") + "/src/main/resources/icons/thumbnailView.png";
    private static final String LOADING_ICON_PATH = System.getProperty("user.dir") + "/src/main/resources/icons/loading.png";
    private static final String BACK_ICON_PATH = System.getProperty("user.dir") + "/src/main/resources/icons/back.png";
    private static final String RENAME_ICON_PATH = System.getProperty("user.dir") + "/src/main/resources/icons/rename.png";
    private static final String SEARCH_ICON_PATH = "src/main/resources/icons/search.png";
    private static final String CLEAR_ICON_PATH = "src/main/resources/icons/clear.png";

    // 按钮颜色
    private static final Color PRIMARY_BUTTON_COLOR = new Color(9, 170, 255); // 主要按钮颜色（蓝色）
    private static final Color PRIMARY_BUTTON_HOVER_COLOR = new Color(41, 182, 246); // 主要按钮悬浮颜色（稍亮蓝色）
    private static final Color PRIMARY_BUTTON_PRESSED_COLOR = new Color(3, 155, 229); // 主要按钮按下颜色（稍深蓝色）
    private static final Color SECONDARY_BUTTON_COLOR = new Color(217, 230, 255); // 次要按钮颜色（浅蓝色）
    private static final Color SECONDARY_BUTTON_HOVER_COLOR = new Color(227, 238, 255); // 次要按钮悬浮颜色（稍亮浅蓝色）
    private static final Color SECONDARY_BUTTON_PRESSED_COLOR = new Color(197, 215, 255); // 次要按钮按下颜色（稍深浅蓝色）
    private static final Color BUTTON_TEXT_COLOR = Color.WHITE; // 主要按钮文字颜色
    private static final Color SECONDARY_TEXT_COLOR = new Color(51, 122, 255); // 次要按钮文字颜色
    
    // 缩略图相关
    private static final int THUMBNAIL_SIZE = 64; // 缩略图大小
    private static final int THUMBNAIL_SPACING = 20; // 缩略图间距
    private static final int THUMBNAIL_PANEL_PADDING = 15; // 缩略图面板内边距

    private static final int NEW_THUMBNAIL_SIZE = 96;

    // 用于跟踪选中的文件
    private List<CloudFile> selectedFiles = new ArrayList<>();
    
    // 防止递归更新勾选框的标志位
    private boolean isUpdatingCheckbox = false;
    
    // 搜索相关
    private JTextField searchField; // 搜索输入框
    private JButton searchButton; // 搜索按钮
    private JButton clearSearchButton; // 清除搜索按钮
    private boolean isSearchMode = false; // 是否处于搜索模式
    private String currentSearchKeyword = ""; // 当前搜索关键词

    /**
     * 构造函数
     *
     * @param user 当前用户
     */
    public MainFrame(User user) {
        this.currentUser = user;
        this.fileController = new FileController();
        this.currentDirectoryId = 0; // 根目录
        this.isThumbnailView = true; // 默认使用缩略图模式

        initComponents();
        loadUserDirectories();
        updateFileTable(); // 这里会调用updateThumbnailPanel和updateFileDisplay
        updateStatusBar();

        setTitle("云盘系统 - " + user.getUsername());
        setSize(1120, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    /**
     * 初始化组件
     */
    private void initComponents() {
        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(5, 5, 5, 5));

        // 创建工具栏
        JToolBar toolBar = createToolBar();
        mainPanel.add(toolBar, BorderLayout.NORTH);

        // 创建目录树
        directoryTree = new JTree(new DefaultMutableTreeNode("我的云盘"));
        directoryTree.setPreferredSize(new Dimension(200, 0));

        // 初始化文件显示面板
        fileDisplayPanel = new JPanel(new BorderLayout());
        
        // 创建导航面板 - 使用更明显的样式
        navigationPanel = new JPanel(new BorderLayout());
        navigationPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        navigationPanel.setBackground(new Color(240, 240, 240));
        
        // 创建路径标签
        pathLabel = new JLabel("我的云盘");
        pathLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        pathLabel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
        
        // 添加组件到导航面板
        navigationPanel.add(pathLabel, BorderLayout.CENTER);
        
        // 添加导航面板到文件显示面板
        fileDisplayPanel.add(navigationPanel, BorderLayout.NORTH);
        
        thumbnailPanel = new JPanel();
        thumbnailPanel.setBackground(Color.WHITE);
        
        // 初始化加载面板 - 使用loading.png
        loadingPanel = new JPanel(new BorderLayout());
        loadingPanel.setBackground(Color.WHITE);
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(Color.WHITE);
        
        // 创建加载提示文本
        loadingLabel = new JLabel("正在加载文件，请稍候...");
        loadingLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        loadingLabel.setForeground(new Color(41, 128, 185)); // 柔和的蓝色
        loadingLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // 创建一个简洁的面板
        JPanel contentPanel = new JPanel(new BorderLayout(0, 15));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        // 添加loading.png图标
        try {
            File loadingFile = new File(LOADING_ICON_PATH);
            if (loadingFile.exists()) {
                ImageIcon loadingIcon = new ImageIcon(loadingFile.getAbsolutePath());
                // 调整图标大小为合适的尺寸
                if (loadingIcon.getIconWidth() > 0) {
                    int size = 64; // 合适的图标大小
                    Image scaledImage = loadingIcon.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
                    loadingIcon = new ImageIcon(scaledImage);
                }
                JLabel iconLabel = new JLabel(loadingIcon);
                iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
                contentPanel.add(iconLabel, BorderLayout.CENTER);
            } else {
                System.err.println("加载图标不存在: " + LOADING_ICON_PATH);
            }
        } catch (Exception e) {
            System.err.println("无法加载图标: " + e.getMessage());
        }
        
        // 添加文本到面板
        contentPanel.add(loadingLabel, BorderLayout.SOUTH);
        
        // 添加到中心面板
        centerPanel.add(contentPanel);
        loadingPanel.add(centerPanel, BorderLayout.CENTER);
        
        // 创建文件表格
        tableModel = new DefaultTableModel(null, TABLE_HEADERS) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0; // 只有选择列可编辑
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) {
                    return Boolean.class; // 第一列是复选框
                }
                return super.getColumnClass(columnIndex);
            }
        };
        fileTable = new JTable(tableModel);
        fileTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION); // 允许多选
        fileTable.setAutoCreateRowSorter(true);

        // 设置多选框列的渲染器和编辑器
        fileTable.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            private JCheckBox checkBox = new JCheckBox();
            
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                checkBox.setSelected(value != null && (Boolean) value);
                checkBox.setHorizontalAlignment(JCheckBox.CENTER);
                
                if (isSelected) {
                    checkBox.setBackground(new Color(232, 242, 254));
                } else {
                    checkBox.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 248, 248));
                }
                checkBox.setOpaque(true);
                
                // 确保复选框状态与数据模型同步
                checkBox.setSelected(value != null && (Boolean) value);
                
                return checkBox;
            }
        });
        
        fileTable.getColumnModel().getColumn(0).setCellEditor(new DefaultCellEditor(new JCheckBox()) {
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value,
                    boolean isSelected, int row, int column) {
                JCheckBox checkBox = (JCheckBox) super.getTableCellEditorComponent(table, value, isSelected, row, column);
                checkBox.setHorizontalAlignment(JCheckBox.CENTER);
                return checkBox;
            }
        });


        fileTable.setRowHeight(30); // 设置行高
        fileTable.setFont(new Font("微软雅黑", Font.PLAIN, 12)); // 设置字体
        fileTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12)); // 设置表头字体
        fileTable.setShowGrid(false); // 不显示网格线
        fileTable.setIntercellSpacing(new Dimension(0, 0)); // 设置单元格间距

        // 设置表格渲染器
        fileTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                if (isSelected) {
                    label.setBackground(new Color(232, 242, 254)); // 选中行的背景色
                    label.setForeground(Color.BLACK);
                } else {
                    label.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 248, 248)); // 斑马线效果
                    label.setForeground(Color.BLACK);
                }

                // 设置图标和颜色
                if (column == 1) { // 文件名列
                    String type = (String) table.getValueAt(row, 2); // 获取类型列的值，现在是第3列

                    // 获取文件名，可能包含扩展名
                    String fileName = value.toString();
                    String fileExtension = "";

                    // 从文件名获取扩展名
                    int dotIndex = fileName.lastIndexOf('.');
                    if (dotIndex > 0 && dotIndex < fileName.length() - 1) {
                        fileExtension = fileName.substring(dotIndex + 1).toLowerCase();
                    }

                    // 优先使用文件扩展名获取图标，如果没有扩展名则使用类型
                    Icon icon = null;
                    if (!fileExtension.isEmpty()) {
                        icon = FileIconUtil.getFileTypeIcon(fileExtension);
                    }

                    // 如果没有从扩展名获取到图标，尝试使用类型
                    if (icon == null || (icon instanceof ImageIcon && ((ImageIcon) icon).getIconWidth() <= 0)) {
                        icon = FileIconUtil.getFileTypeIcon(type);
                    }
                    
                    // 调整图标大小为表格行高的合适尺寸
                    int iconSize = table.getRowHeight() - 4; // 稍小于行高，留出间距
                    Icon resizedIcon = getHighQualityIcon(icon, iconSize);
                    label.setIcon(resizedIcon);

                    if ("文件夹".equals(type)) {
                        label.setForeground(new Color(66, 133, 244)); // 文件夹用蓝色
                    }
                } else {
                    label.setIcon(null);
                }

                // 设置单元格内边距
                label.setBorder(new EmptyBorder(0, 10, 0, 10));

                return label;
            }
        });


        JTableHeader header = fileTable.getTableHeader();
        header.setBackground(new Color(245, 245, 245));
        header.setForeground(new Color(51, 51, 51));
        header.setPreferredSize(new Dimension(header.getWidth(), 35)); // 设置表头高度

        // 设置表格选择颜色
        fileTable.setSelectionBackground(new Color(232, 242, 254));
        fileTable.setSelectionForeground(Color.BLACK);
        
        // 禁用表格的默认行选择行为对复选框的影响
        fileTable.setRowSelectionAllowed(false);
        fileTable.setColumnSelectionAllowed(false);
        fileTable.setCellSelectionEnabled(false);

        // 设置表格列宽
        fileTable.getColumnModel().getColumn(0).setPreferredWidth(80); // 选择框
        fileTable.getColumnModel().getColumn(0).setMinWidth(60); // 设置最小宽度
        fileTable.getColumnModel().getColumn(0).setMaxWidth(100); // 设置最大宽度
        fileTable.getColumnModel().getColumn(1).setPreferredWidth(200); // 文件名
        fileTable.getColumnModel().getColumn(2).setPreferredWidth(100); // 类型
        fileTable.getColumnModel().getColumn(3).setPreferredWidth(120); // 大小
        fileTable.getColumnModel().getColumn(4).setPreferredWidth(150); // 修改时间
        fileTable.getColumnModel().getColumn(5).setPreferredWidth(300); // 路径

        // 创建缩略图面板
        thumbnailPanel = new JPanel();
        // 初始化缩略图面板为网格布局，一行5个，确保一行显示5个图标
        thumbnailPanel.setLayout(new GridLayout(0, 5, THUMBNAIL_SPACING, THUMBNAIL_SPACING));
        // 减少左侧内边距，从THUMBNAIL_PANEL_PADDING改为左侧只有5
        thumbnailPanel.setBorder(new EmptyBorder(THUMBNAIL_PANEL_PADDING, 
                                               5, 
                                               THUMBNAIL_PANEL_PADDING, 
                                               THUMBNAIL_PANEL_PADDING));
        thumbnailPanel.setBackground(Color.WHITE);
        
        // 默认显示缩略图视图
        fileScrollPane = new JScrollPane(thumbnailPanel);
        fileDisplayPanel.add(fileScrollPane, BorderLayout.CENTER);
        
        // 创建分割面板
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(directoryTree), fileDisplayPanel);
        splitPane.setDividerLocation(200);
        mainPanel.add(splitPane, BorderLayout.CENTER);

        // 创建状态栏
        JPanel statusPanel = createStatusPanel();
        mainPanel.add(statusPanel, BorderLayout.SOUTH);

        // 设置内容面板
        setContentPane(mainPanel);

        // 添加事件监听器
        addEventListeners();
        
        // 设置拖拽上传功能
        setupDragAndDrop();

        // 设置自定义渲染器
        directoryTree.setCellRenderer(new DefaultTreeCellRenderer() {
            @Override
            public Component getTreeCellRendererComponent(JTree tree, Object value,
                                                          boolean sel, boolean expanded, boolean leaf, int row, boolean hasFocus) {
                super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);
                DefaultMutableTreeNode node = (DefaultMutableTreeNode) value;
                Object userObject = node.getUserObject();
                if (userObject instanceof CloudFile) {
                    CloudFile file = (CloudFile) userObject;
                    setText(file.getName()); // 只显示文件夹名
                    setIcon(getDefaultClosedIcon()); // 总是显示文件夹图标
                } else if ("我的云盘".equals(userObject)) {
                    setText("我的云盘");
                    setIcon(getDefaultClosedIcon()); // 根节点也显示文件夹图标
                }
                return this;
            }
        });
        
        // 设置目录树为单击选择模式
        directoryTree.setToggleClickCount(0); // 禁用双击展开/折叠
    }

    /**
     * 创建工具栏
     *
     * @return 工具栏
     */
    private JToolBar createToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setBackground(Color.WHITE);
        toolBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(3, 5, 3, 5) // 添加上下3px的间距
        ));

        // 返回按钮 - 将在后面添加到列表切换按钮的右边
        JButton backToolbarButton = createStyledButton("返回上一级", BACK_ICON_PATH);
        backToolbarButton.setBackground(SECONDARY_BUTTON_COLOR);
        backToolbarButton.setForeground(SECONDARY_TEXT_COLOR);
        backToolbarButton.setFocusable(true);
        
        // 移除之前添加的鼠标监听器
        for (MouseListener listener : backToolbarButton.getMouseListeners()) {
            if (listener instanceof MouseAdapter) {
                backToolbarButton.removeMouseListener(listener);
            }
        }
        
        // 上传按钮
        JButton uploadButton = createStyledButton("上传", UPLOAD_ICON_PATH);
        uploadButton.setBackground(PRIMARY_BUTTON_COLOR);
        uploadButton.setForeground(BUTTON_TEXT_COLOR);
        
        // 下载按钮
        JButton downloadButton = createStyledButton("下载", DOWNLOAD_ICON_PATH);
        downloadButton.setBackground(PRIMARY_BUTTON_COLOR);
        downloadButton.setForeground(BUTTON_TEXT_COLOR);
        
        // 新建文件夹按钮
        JButton newFolderButton = createStyledButton("新建文件夹", NEW_FOLDER_ICON_PATH);
        newFolderButton.setBackground(SECONDARY_BUTTON_COLOR);
        newFolderButton.setForeground(SECONDARY_TEXT_COLOR);
        
        // 删除按钮
        JButton deleteButton = createStyledButton("删除", DELETE_ICON_PATH);
        deleteButton.setBackground(SECONDARY_BUTTON_COLOR);
        deleteButton.setForeground(SECONDARY_TEXT_COLOR);
        
        // 重命名按钮
        JButton renameButton = createStyledButton("重命名", RENAME_ICON_PATH);
        renameButton.setBackground(SECONDARY_BUTTON_COLOR);
        renameButton.setForeground(SECONDARY_TEXT_COLOR);
        
        // 刷新按钮
        JButton refreshButton = createStyledButton("刷新", REFRESH_ICON_PATH);
        refreshButton.setBackground(SECONDARY_BUTTON_COLOR);
        refreshButton.setForeground(SECONDARY_TEXT_COLOR);
        
        // 视图切换按钮
        viewToggleButton = createStyledButton(
            isThumbnailView ? "列表视图" : "缩略图", 
            isThumbnailView ? LIST_VIEW_ICON_PATH : THUMBNAIL_VIEW_ICON_PATH
        );
        viewToggleButton.setBackground(SECONDARY_BUTTON_COLOR);
        viewToggleButton.setForeground(SECONDARY_TEXT_COLOR);
        
        // 创建搜索组件
        createSearchComponents();
        
        // 登出按钮
        JButton logoutButton = createStyledButton("退出登录", LOGOUT_ICON_PATH);
        logoutButton.setBackground(SECONDARY_BUTTON_COLOR);
        logoutButton.setForeground(SECONDARY_TEXT_COLOR);

        // 添加按钮到工具栏
        toolBar.add(uploadButton);
        toolBar.addSeparator(new Dimension(10, 0));
        toolBar.add(downloadButton);
        toolBar.addSeparator(new Dimension(10, 0));
        toolBar.add(newFolderButton);
        toolBar.addSeparator(new Dimension(10, 0));
        toolBar.add(deleteButton);
        toolBar.addSeparator(new Dimension(10, 0));
        toolBar.add(renameButton);
        toolBar.addSeparator(new Dimension(10, 0));
        toolBar.add(refreshButton);
        toolBar.addSeparator(new Dimension(10, 0));
        toolBar.add(viewToggleButton);
        toolBar.addSeparator(new Dimension(10, 0));
        toolBar.add(backToolbarButton);
        
        // 添加搜索组件
        toolBar.addSeparator(new Dimension(15, 0));
        toolBar.add(new JLabel("搜索:"));
        toolBar.addSeparator(new Dimension(5, 0));
        toolBar.add(searchField);
        toolBar.addSeparator(new Dimension(5, 0));
        toolBar.add(searchButton);
        toolBar.addSeparator(new Dimension(5, 0));
        toolBar.add(clearSearchButton);
        
        // 添加弹性空间，让退出登录按钮靠右显示
        toolBar.add(Box.createHorizontalGlue());
        toolBar.add(logoutButton);

        // 设置按钮事件
        uploadButton.addActionListener(e -> uploadFile());
        downloadButton.addActionListener(e -> downloadSelectedFiles());
        newFolderButton.addActionListener(e -> createNewFolder());
        deleteButton.addActionListener(e -> deleteSelectedFiles());
        renameButton.addActionListener(e -> renameSelectedFile());
        refreshButton.addActionListener(e -> refresh());
        // 使用匿名内部类而不是lambda表达式，可能会解决事件处理问题
        backToolbarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navigateBack();
            }
        });
        logoutButton.addActionListener(e -> logout());
        
        // 视图切换事件
        viewToggleButton.addActionListener(e -> {
            isThumbnailView = !isThumbnailView;
            viewToggleButton.setText(isThumbnailView ? "列表视图" : "缩略图");
            viewToggleButton.setIcon(getHighQualityIcon(
                new ImageIcon(isThumbnailView ? LIST_VIEW_ICON_PATH : THUMBNAIL_VIEW_ICON_PATH), 16
            ));
            updateFileDisplay();
        });

        return toolBar;
    }

    /**
     * 创建搜索组件
     */
    private void createSearchComponents() {
        // 创建搜索输入框
        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(150, 28));
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(2, 8, 2, 8)
        ));
        searchField.setToolTipText("输入关键词搜索文件");
        
        // 添加回车键搜索功能
        searchField.addActionListener(e -> performSearch());
        
        // 创建搜索按钮
        searchButton = createStyledButton("", SEARCH_ICON_PATH); // 只显示图标，不显示文字
        searchButton.setBackground(PRIMARY_BUTTON_COLOR);
        searchButton.setForeground(BUTTON_TEXT_COLOR);
        searchButton.setPreferredSize(new Dimension(28, 28));
        searchButton.setToolTipText("搜索文件");
        searchButton.addActionListener(e -> performSearch());
        
        // 创建清除搜索按钮
        clearSearchButton = createStyledButton("", CLEAR_ICON_PATH); // 只显示图标，不显示文字
        clearSearchButton.setBackground(new Color(0, 0, 0, 0)); // 设置为完全透明
        clearSearchButton.setOpaque(false); // 设置为不透明
        clearSearchButton.setContentAreaFilled(false); // 不填充内容区域
        clearSearchButton.setBorderPainted(false); // 不绘制边框
        clearSearchButton.setFocusPainted(false); // 不绘制焦点
        clearSearchButton.setPreferredSize(new Dimension(28, 28));
        clearSearchButton.setToolTipText("清除搜索");
        clearSearchButton.setVisible(false); // 默认隐藏
        clearSearchButton.addActionListener(e -> clearSearch());
    }

    /**
     * 创建自定义样式的按钮
     *
     * @param text      按钮文字
     * @param iconPath  图标路径
     * @return 样式化的按钮
     */
    private JButton createStyledButton(String text, String iconPath) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                // 检查是否是清除按钮，如果是则不绘制背景
                if (this == clearSearchButton) {
                    // 只绘制图标和文字，不绘制背景
                    super.paintComponent(g);
                    return;
                }
                
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // 设置按钮背景色
                g2.setColor(getBackground());
                // 绘制圆角矩形
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };

        // 设置按钮外观
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setFont(new Font("微软雅黑", Font.BOLD, 12));
        button.setMargin(new Insets(4, 8, 4, 8));

        // 图标加载逻辑
        if (iconPath != null && !iconPath.isEmpty()) {
            try {
                // 尝试多种路径方式加载图标
                ImageIcon icon = null;
                
                // 方式1：直接从文件系统加载
                File iconFile = new File(iconPath);
                if (iconFile.exists()) {
                    icon = new ImageIcon(iconFile.getAbsolutePath());
                } else {
                    // 方式2：从类路径加载
                    java.net.URL iconUrl = getClass().getClassLoader().getResource("icons/" + new File(iconPath).getName());
                    if (iconUrl != null) {
                        icon = new ImageIcon(iconUrl);
                    } else {
                        // 方式3：尝试相对于工作目录
                        String workingDir = System.getProperty("user.dir");
                        File altIconFile = new File(workingDir, iconPath);
                        if (altIconFile.exists()) {
                            icon = new ImageIcon(altIconFile.getAbsolutePath());
                        }
                    }
                }
                
                if (icon != null && icon.getImage() != null && icon.getIconWidth() > 0) {
                    Icon highQualityIcon = getHighQualityIcon(icon, 16);
                    button.setIcon(highQualityIcon);
                    button.setIconTextGap(4);
                } else {
                    System.err.println("无法加载图标: " + iconPath);
                    // 如果图标加载失败，至少显示文字
                    if (text.isEmpty()) {
                        button.setText(iconPath.contains("search") ? "搜索" : "清除");
                    }
                }
            } catch (Exception e) {
                System.err.println("图标加载异常: " + iconPath + " - " + e.getMessage());
                e.printStackTrace();
            }
        }

        return button;
    }


    /**
     * 创建状态面板
     *
     * @return 状态面板
     */
    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(new EmptyBorder(3, 5, 3, 5));

        // 状态标签
        statusLabel = new JLabel("就绪");
        statusPanel.add(statusLabel, BorderLayout.WEST);

        // 空间使用进度条
        JPanel spacePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JLabel spaceLabel = new JLabel("空间使用:");
        spaceProgressBar = new JProgressBar(0, 100);
        spaceProgressBar.setStringPainted(true);
        spaceProgressBar.setPreferredSize(new Dimension(200, spaceProgressBar.getPreferredSize().height)); // Give it a preferred width


        spacePanel.add(spaceLabel);
        spacePanel.add(spaceProgressBar);
        statusPanel.add(spacePanel, BorderLayout.EAST);

        return statusPanel;
    }

    /**
     * 设置拖拽上传功能
     */
    private void setupDragAndDrop() {
        // 创建拖拽监听器
        DropTargetListener dropListener = new DropTargetListener() {
            @Override
            public void dragEnter(DropTargetDragEvent dtde) {
                // 检查是否支持文件拖拽
                if (dtde.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                    dtde.acceptDrag(DnDConstants.ACTION_COPY);
                    // 添加视觉反馈
                    fileDisplayPanel.setBackground(new Color(230, 245, 255));
                    fileDisplayPanel.repaint();
                } else {
                    dtde.rejectDrag();
                }
            }
            
            @Override
            public void dragOver(DropTargetDragEvent dtde) {
                // 拖拽过程中的处理
                if (dtde.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                    dtde.acceptDrag(DnDConstants.ACTION_COPY);
                } else {
                    dtde.rejectDrag();
                }
            }
            
            @Override
            public void dropActionChanged(DropTargetDragEvent dtde) {
                // 拖拽动作改变时的处理
            }
            
            @Override
            public void dragExit(DropTargetEvent dte) {
                // 拖拽离开时恢复原始背景
                fileDisplayPanel.setBackground(Color.WHITE);
                fileDisplayPanel.repaint();
            }
            
            @Override
            public void drop(DropTargetDropEvent dtde) {
                try {
                    // 恢复原始背景
                    fileDisplayPanel.setBackground(Color.WHITE);
                    fileDisplayPanel.repaint();
                    
                    // 检查是否支持文件拖拽
                    if (dtde.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                        dtde.acceptDrop(DnDConstants.ACTION_COPY);
                        
                        // 获取拖拽的文件列表
                        Transferable transferable = dtde.getTransferable();
                        @SuppressWarnings("unchecked")
                        List<File> droppedFiles = (List<File>) transferable.getTransferData(DataFlavor.javaFileListFlavor);
                        
                        if (droppedFiles != null && !droppedFiles.isEmpty()) {
                            // 处理拖拽上传
                            handleDragAndDropUpload(droppedFiles);
                            dtde.dropComplete(true);
                        } else {
                            dtde.dropComplete(false);
                        }
                    } else {
                        dtde.rejectDrop();
                    }
                } catch (Exception e) {
                    System.err.println("拖拽上传处理失败: " + e.getMessage());
                    e.printStackTrace();
                    dtde.dropComplete(false);
                    
                    JOptionPane.showMessageDialog(
                        MainFrame.this,
                        "拖拽上传失败: " + e.getMessage(),
                        "上传错误",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };
        
        // 为不同的组件设置拖拽目标
        new DropTarget(fileDisplayPanel, dropListener);
        new DropTarget(thumbnailPanel, dropListener);
        new DropTarget(fileTable, dropListener);
    }

    /**
     * 处理拖拽上传的文件
     * 
     * @param droppedFiles 拖拽的文件列表
     */
    private void handleDragAndDropUpload(List<File> droppedFiles) {
        // 过滤出有效的文件
        List<File> validFiles = new ArrayList<>();
        for (File file : droppedFiles) {
            if (file.isFile()) {
                validFiles.add(file);
            } else if (file.isDirectory()) {
                // 可以选择是否支持文件夹上传，这里先提示用户
                JOptionPane.showMessageDialog(
                    this,
                    "暂不支持文件夹上传，已跳过: " + file.getName(),
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
        }
        
        if (validFiles.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "没有有效的文件可以上传",
                "提示",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        
        // 确认上传
        int option = JOptionPane.showConfirmDialog(
            this,
            "确定要上传 " + validFiles.size() + " 个文件到当前目录吗？",
            "确认上传",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (option != JOptionPane.YES_OPTION) {
            return;
        }
        
        // 使用现有的上传逻辑
        uploadFilesWithProgress(validFiles.toArray(new File[0]));
    }

    /**
     * 使用进度条上传文件列表
     * 
     * @param filesToUpload 要上传的文件数组
     */
    private void uploadFilesWithProgress(File[] filesToUpload) {
        // 创建进度对话框
        JDialog progressDialog = new JDialog(this, "拖拽上传进度", true);
        JProgressBar progressBar = new JProgressBar(0, filesToUpload.length);
        progressBar.setStringPainted(true);
        progressBar.setForeground(new Color(76, 175, 80)); // 绿色进度条
        progressBar.setString("准备上传...");
        
        JLabel statusLabel = new JLabel("正在上传第 0/" + filesToUpload.length + " 个文件");
        statusLabel.setHorizontalAlignment(JLabel.CENTER);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        JPanel progressPanel = new JPanel(new BorderLayout());
        progressPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        progressPanel.add(statusLabel, BorderLayout.NORTH);
        progressPanel.add(progressBar, BorderLayout.CENTER);
        
        progressDialog.setContentPane(progressPanel);
        progressDialog.setSize(400, 150);
        progressDialog.setLocationRelativeTo(this);
        progressDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        
        // 使用SwingWorker在后台执行上传任务
        SwingWorker<Void, Integer> worker = new SwingWorker<Void, Integer>() {
            private int successCount = 0;
            private int failCount = 0;
            
            @Override
            protected Void doInBackground() throws Exception {
                for (int i = 0; i < filesToUpload.length; i++) {
                    File file = filesToUpload[i];
                    try {
                        // 更新进度信息
                        publish(i);
                        
                        CloudFile cloudFile = fileController.uploadFile(
                                file,
                                currentDirectoryId,
                                currentUser.getId()
                        );
                        
                        if (cloudFile != null) {
                            successCount++;
                        } else {
                            failCount++;
                        }
                    } catch (Exception e) {
                        failCount++;
                        System.err.println("拖拽上传文件失败: " + file.getName() + " - " + e.getMessage());
                    }
                }
                return null;
            }
            
            @Override
            protected void process(List<Integer> chunks) {
                // 更新UI
                int currentIndex = chunks.get(chunks.size() - 1);
                progressBar.setValue(currentIndex + 1);
                progressBar.setString((currentIndex + 1) + "/" + filesToUpload.length);
                statusLabel.setText("正在上传第 " + (currentIndex + 1) + "/" + filesToUpload.length + " 个文件: " + 
                                    filesToUpload[currentIndex].getName());
            }
            
            @Override
            protected void done() {
                // 关闭进度对话框
                progressDialog.dispose();
                
                // 显示上传结果
                if (successCount > 0 && failCount == 0) {
                    JOptionPane.showMessageDialog(
                            MainFrame.this,
                            "拖拽上传成功！共上传 " + successCount + " 个文件",
                            "上传成功",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                } else if (successCount > 0 && failCount > 0) {
                    JOptionPane.showMessageDialog(
                            MainFrame.this,
                            "拖拽上传结果：\n成功: " + successCount + " 个文件\n失败: " + failCount + " 个文件",
                            "部分上传成功",
                            JOptionPane.WARNING_MESSAGE
                    );
                } else {
                    JOptionPane.showMessageDialog(
                            MainFrame.this,
                            "拖拽上传失败，所有文件都未能成功上传",
                            "上传失败",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
                
                // 刷新界面
                updateFileTable();
                updateStatusBar();
            }
        };
        
        // 启动后台任务
        worker.execute();
        
        // 显示进度对话框
        progressDialog.setVisible(true);
    }

    /**
     * 添加事件监听器
     */
    private void addEventListeners() {
        // 目录树选择事件
        directoryTree.addTreeSelectionListener(new TreeSelectionListener() {
            @Override
            public void valueChanged(TreeSelectionEvent e) {
                DefaultMutableTreeNode node = (DefaultMutableTreeNode)
                        directoryTree.getLastSelectedPathComponent();
                if (node != null && node.getUserObject() instanceof CloudFile) {
                    CloudFile directory = (CloudFile) node.getUserObject();
                    // 保存当前目录到历史记录，避免添加相同的目录ID
                    if (currentDirectoryId != directory.getId()) {
                        directoryHistory.push(currentDirectoryId);
                        currentDirectoryId = directory.getId();
                        updateFileTable();
                    }
                } else if (node != null && "我的云盘".equals(node.getUserObject())) {
                    // 保存当前目录到历史记录，避免添加相同的目录ID
                    if (currentDirectoryId != 0) {
                        directoryHistory.push(currentDirectoryId);
                        currentDirectoryId = 0; // 根目录
                        updateFileTable();
                    }
                }
            }
        });
        
        // 目录树双击事件
        directoryTree.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    DefaultMutableTreeNode node = (DefaultMutableTreeNode)
                            directoryTree.getLastSelectedPathComponent();
                    if (node != null && node.getUserObject() instanceof CloudFile) {
                        CloudFile directory = (CloudFile) node.getUserObject();
                        // 保存当前目录到历史记录，避免添加相同的目录ID
                        if (currentDirectoryId != directory.getId()) {
                            directoryHistory.push(currentDirectoryId);
                            currentDirectoryId = directory.getId();
                            updateFileTable();
                        }
                    } else if (node != null && "我的云盘".equals(node.getUserObject())) {
                        // 保存当前目录到历史记录，避免添加相同的目录ID
                        if (currentDirectoryId != 0) {
                            directoryHistory.push(currentDirectoryId);
                            currentDirectoryId = 0; // 根目录
                            updateFileTable();
                        }
                    }
                }
            }
        });

        // 文件表格双击事件
        fileTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // 获取点击位置的行和列
                int clickedRow = fileTable.rowAtPoint(e.getPoint());
                int clickedColumn = fileTable.columnAtPoint(e.getPoint());
                
                if (clickedRow == -1 || clickedColumn == -1) {
                    return;
                }
                
                // 转换为模型索引
                int modelRow = fileTable.convertRowIndexToModel(clickedRow);
                String fileName = (String) tableModel.getValueAt(modelRow, 1);

                // 处理复选框列点击
                if (clickedColumn == 0) {
                    return;
                }
                
                // 处理双击事件（文件/文件夹操作）
                if (e.getClickCount() == 2 && clickedColumn != 0) {
                    List<CloudFile> files = fileController.getFilesByParentId(currentDirectoryId, currentUser.getId());
                    CloudFile clickedFile = null;
                    for (CloudFile file : files) {
                        if (file.getName().equals(fileName)) {
                            clickedFile = file;
                            break;
                        }
                    }
                    
                    if (clickedFile != null) {
                        if (clickedFile.isDirectory()) {
                            // 进入文件夹
                            if (currentDirectoryId != clickedFile.getId()) {
                                directoryHistory.push(currentDirectoryId);
                                currentDirectoryId = clickedFile.getId();
                                updateFileTable();
                                updateTreeSelection(clickedFile);
                            }
                        } else {
                            // 下载文件
                            int option = JOptionPane.showConfirmDialog(
                                    MainFrame.this,
                                    "是否要下载文件 " + fileName + "?",
                                    "下载确认",
                                    JOptionPane.YES_NO_OPTION
                            );
                            if (option == JOptionPane.YES_OPTION) {
                                downloadFile();
                            }
                        }
                    }
                }
            }
        });

        // 简化表格模型监听器
        tableModel.addTableModelListener(new TableModelListener() {
            @Override
            public void tableChanged(TableModelEvent e) {
                           
                // 只在非更新状态下处理复选框变化
                if (e.getColumn() == 0 && !isUpdatingCheckbox) {
                    updateSelectedFiles();
                }
            }
        });
    }

    /**
     * 更新选中的文件列表
     */
    private void updateSelectedFiles() {
        selectedFiles.clear();
        List<CloudFile> currentFiles = fileController.getFilesByParentId(currentDirectoryId, currentUser.getId());
        
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Boolean selected = (Boolean) tableModel.getValueAt(i, 0);
            String fileName = (String) tableModel.getValueAt(i, 1);
            
            if (selected != null && selected) {
                for (CloudFile file : currentFiles) {
                    if (file.getName().equals(fileName)) {
                        selectedFiles.add(file);
                        break;
                    }
                }
            }
        }
        
        // 更新工具栏按钮状态
        updateButtonsState();
    }
    
    /**
     * 更新工具栏按钮状态
     */
    private void updateButtonsState() {
        // 根据选中文件数量更新下载和删除按钮状态
        String statusText = "共 " + tableModel.getRowCount() + " 个项目";
        if (!selectedFiles.isEmpty()) {
            statusText += "，已选择 " + selectedFiles.size() + " 个项目";
        }
        statusLabel.setText(statusText);
    }

    /**
     * 上传文件
     */
    private void uploadFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择要上传的文件");
        fileChooser.setFileView(new SafeFileView()); // 使用安全的FileView
        fileChooser.setMultiSelectionEnabled(true); // 启用多选文件
        fileChooser.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14)); // 设置字体

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File[] selectedFiles = fileChooser.getSelectedFiles();
            if (selectedFiles.length == 0) {
                // 如果没有选择文件，可能是单选模式
                File singleFile = fileChooser.getSelectedFile();
                if (singleFile != null) {
                    uploadSingleFile(singleFile);
                }
                return;
            }
            
            // 创建进度对话框
            JDialog progressDialog = new JDialog(this, "文件上传进度", true);
            JProgressBar progressBar = new JProgressBar(0, selectedFiles.length);
            progressBar.setStringPainted(true);
            progressBar.setForeground(new Color(76, 175, 80)); // 绿色进度条
            progressBar.setString("准备上传...");
            
            JLabel statusLabel = new JLabel("正在上传第 0/" + selectedFiles.length + " 个文件");
            statusLabel.setHorizontalAlignment(JLabel.CENTER);
            statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
            
            JPanel progressPanel = new JPanel(new BorderLayout());
            progressPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            progressPanel.add(statusLabel, BorderLayout.NORTH);
            progressPanel.add(progressBar, BorderLayout.CENTER);
            
            progressDialog.setContentPane(progressPanel);
            progressDialog.setSize(400, 150);
            progressDialog.setLocationRelativeTo(this);
            progressDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
            
            // 使用SwingWorker在后台执行上传任务
            SwingWorker<Void, Integer> worker = new SwingWorker<Void, Integer>() {
                private int successCount = 0;
                private int failCount = 0;
                
                @Override
                protected Void doInBackground() throws Exception {
                    for (int i = 0; i < selectedFiles.length; i++) {
                        File file = selectedFiles[i];
                        try {
                            // 更新进度信息
                            publish(i);
                            
                            CloudFile cloudFile = fileController.uploadFile(
                                    file,
                                    currentDirectoryId,
                                    currentUser.getId()
                            );
                            
                            if (cloudFile != null) {
                                successCount++;
                            } else {
                                failCount++;
                            }
                        } catch (Exception e) {
                            failCount++;
                            System.err.println("上传文件失败: " + file.getName() + " - " + e.getMessage());
                        }
                    }
                    return null;
                }
                
                @Override
                protected void process(List<Integer> chunks) {
                    // 更新UI
                    int currentIndex = chunks.get(chunks.size() - 1);
                    progressBar.setValue(currentIndex + 1);
                    progressBar.setString((currentIndex + 1) + "/" + selectedFiles.length);
                    statusLabel.setText("正在上传第 " + (currentIndex + 1) + "/" + selectedFiles.length + " 个文件: " + 
                                        selectedFiles[currentIndex].getName());
                }
                
                @Override
                protected void done() {
                    // 关闭进度对话框
                    progressDialog.dispose();
                    
                    // 显示上传结果
                    if (successCount > 0 && failCount == 0) {
                        JOptionPane.showMessageDialog(
                                MainFrame.this,
                                "成功上传 " + successCount + " 个文件",
                                "上传成功",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    } else if (successCount > 0 && failCount > 0) {
                        JOptionPane.showMessageDialog(
                                MainFrame.this,
                                "上传结果：\n成功: " + successCount + " 个文件\n失败: " + failCount + " 个文件",
                                "部分上传成功",
                                JOptionPane.WARNING_MESSAGE
                        );
                    } else {
                        JOptionPane.showMessageDialog(
                                MainFrame.this,
                                "所有文件上传失败",
                                "上传失败",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                    
                    // 刷新界面
                    updateFileTable();
                    updateStatusBar();
                }
            };
            
            // 启动后台任务
            worker.execute();
            
            // 显示进度对话框
            progressDialog.setVisible(true);
        }
    }
    
    /**
     * 上传单个文件
     * 
     * @param file 要上传的文件
     */
    private void uploadSingleFile(File file) {
        try {
            CloudFile cloudFile = fileController.uploadFile(
                    file,
                    currentDirectoryId,
                    currentUser.getId()
            );

            if (cloudFile != null) {
                JOptionPane.showMessageDialog(
                        this,
                        "文件上传成功",
                        "上传成功",
                        JOptionPane.INFORMATION_MESSAGE
                );

                updateFileTable();
                updateStatusBar();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "文件上传失败",
                        "上传失败",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        } catch (IOException e) {
            // 检查错误信息是否包含"但文件已上传到 HDFS"
            if (e.getMessage() != null && e.getMessage().contains("但文件已上传到 HDFS")) {
                JOptionPane.showMessageDialog(
                        this,
                        "文件已上传到 HDFS，但数据库记录保存失败。\n请刷新页面查看文件。",
                        "部分成功",
                        JOptionPane.WARNING_MESSAGE
                );
                updateFileTable();
                updateStatusBar();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "上传过程中发生错误: " + e.getMessage(),
                        "上传错误",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "上传过程中发生错误: " + e.getMessage(),
                    "上传错误",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * 下载文件
     */
    private void downloadFile() {
        int selectedRow = fileTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "请先选择要下载的文件",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        selectedRow = fileTable.convertRowIndexToModel(selectedRow);
        String fileName = (String) tableModel.getValueAt(selectedRow, 1);
        String fileType = (String) tableModel.getValueAt(selectedRow, 2);

        if ("文件夹".equals(fileType)) {
            JOptionPane.showMessageDialog(
                    this,
                    "不能下载文件夹",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        // 获取文件信息
        List<CloudFile> files = fileController.getFilesByParentId(currentDirectoryId, currentUser.getId());
        CloudFile fileToDownload = null;

        for (CloudFile file : files) {
            if (file.getName().equals(fileName) && !file.isDirectory()) {
                fileToDownload = file;
                break;
            }
        }

        if (fileToDownload == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "文件不存在或无法访问",
                    "下载失败",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // 选择下载位置
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择下载位置");
        fileChooser.setSelectedFile(new File(fileName)); // 默认使用原文件名
        fileChooser.setFileView(new SafeFileView()); // 使用安全的FileView
        fileChooser.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14)); // 设置字体
        
        // 自定义按钮文字
        UIManager.put("FileChooser.saveButtonText", "下载");
        UIManager.put("FileChooser.cancelButtonText", "取消");
        UIManager.put("FileChooser.lookInLabelText", "保存到");
        UIManager.put("FileChooser.fileNameLabelText", "文件名");
        UIManager.put("FileChooser.filesOfTypeLabelText", "文件类型");

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            final File saveFile = fileChooser.getSelectedFile(); // 使用final关键字
            final CloudFile finalFileToDownload = fileToDownload; // 创建最终变量引用
            final String finalFileName = fileName; // 创建最终文件名引用

            // 创建下载进度对话框
            JDialog progressDialog = new JDialog(this, "文件下载进度", true);
            JProgressBar progressBar = new JProgressBar(0, 100);
            progressBar.setStringPainted(true);
            progressBar.setForeground(new Color(76, 175, 80)); // 绿色进度条
            progressBar.setString("0%");
            
            JLabel statusLabel = new JLabel("正在下载: " + finalFileName);
            statusLabel.setHorizontalAlignment(JLabel.CENTER);
            statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
            
            JPanel progressPanel = new JPanel(new BorderLayout());
            progressPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            progressPanel.add(statusLabel, BorderLayout.NORTH);
            progressPanel.add(progressBar, BorderLayout.CENTER);
            
            progressDialog.setContentPane(progressPanel);
            progressDialog.setSize(400, 150);
            progressDialog.setLocationRelativeTo(this);
            progressDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
            
            // 使用SwingWorker在后台执行下载任务
            SwingWorker<Boolean, Integer> worker = new SwingWorker<Boolean, Integer>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    try {
                        // 模拟下载进度 - 真实情况下这里应该由实际下载进度提供
                        for (int i = 0; i <= 100; i += 5) {
                            Thread.sleep(200); // 模拟下载延迟
                            publish(i);
                        }
                        
                        // 执行实际下载
                        return fileController.downloadFile(finalFileToDownload, saveFile.getAbsolutePath());
                    } catch (Exception e) {
                        e.printStackTrace();
                        return false;
                    }
                }
                
                @Override
                protected void process(List<Integer> chunks) {
                    // 更新进度条
                    int progress = chunks.get(chunks.size() - 1);
                    progressBar.setValue(progress);
                    progressBar.setString(progress + "%");
                    
                    if (progress < 50) {
                        statusLabel.setText("正在下载: " + finalFileName + " - 准备中...");
                    } else if (progress < 90) {
                        statusLabel.setText("正在下载: " + finalFileName + " - 下载中...");
                    } else {
                        statusLabel.setText("正在下载: " + finalFileName + " - 即将完成");
                    }
                }
                
                @Override
                protected void done() {
                    // 关闭进度对话框
                    progressDialog.dispose();
                    
                    try {
                        boolean success = get();
                        if (success) {
                            JOptionPane.showMessageDialog(
                                    MainFrame.this,
                                    "文件下载成功",
                                    "下载成功",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                        } else {
                            JOptionPane.showMessageDialog(
                                    MainFrame.this,
                                    "文件下载失败",
                                    "下载失败",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(
                                MainFrame.this,
                                "下载过程中发生错误: " + e.getMessage(),
                                "下载错误",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            };
            
            // 启动后台任务
            worker.execute();
            
            // 显示进度对话框
            progressDialog.setVisible(true);
        }
    }

    /**
     * 创建新文件夹
     */
    private void createNewFolder() {
        String folderName = JOptionPane.showInputDialog(
                this,
                "请输入新文件夹名称:",
                "新建文件夹",
                JOptionPane.QUESTION_MESSAGE
        );

        if (folderName != null && !folderName.trim().isEmpty()) {
            try {
                CloudFile newFolder = fileController.createDirectory(
                        folderName.trim(),
                        currentDirectoryId,
                        currentUser.getId()
                );

                if (newFolder != null) {
                    String message = "文件夹创建成功";
                    if (!newFolder.getName().equals(folderName.trim())) {
                        message += "\n由于名称冲突，已自动重命名为: " + newFolder.getName();
                    }
                    JOptionPane.showMessageDialog(
                            this,
                            message,
                            "创建成功",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    // 更新文件列表和目录树
                    updateFileTable();
                    loadUserDirectories();
                } else {
                    JOptionPane.showMessageDialog(
                            this,
                            "文件夹创建失败",
                            "创建失败",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        this,
                        "创建文件夹时发生错误: " + e.getMessage(),
                        "创建错误",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    /**
     * 删除所选文件
     */
    private void deleteSelectedFiles() {
        if (selectedFiles.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "请先选择要删除的文件或文件夹",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        
        int option = JOptionPane.showConfirmDialog(
                this,
                "确定要删除选中的 " + selectedFiles.size() + " 个项目吗?",
                "删除确认",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        
        if (option == JOptionPane.YES_OPTION) {
            // 创建删除进度对话框
            JDialog progressDialog = new JDialog(this, "批量删除进度", true);
            JProgressBar progressBar = new JProgressBar(0, selectedFiles.size());
            progressBar.setStringPainted(true);
            progressBar.setForeground(new Color(76, 175, 80));
            progressBar.setString("0/" + selectedFiles.size());
            
            JLabel statusLabel = new JLabel("正在准备批量删除...");
            statusLabel.setHorizontalAlignment(JLabel.CENTER);
            statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
            
            JPanel progressPanel = new JPanel(new BorderLayout());
            progressPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            progressPanel.add(statusLabel, BorderLayout.NORTH);
            progressPanel.add(progressBar, BorderLayout.CENTER);
            
            progressDialog.setContentPane(progressPanel);
            progressDialog.setSize(400, 150);
            progressDialog.setLocationRelativeTo(this);
            progressDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
            
            // 使用SwingWorker删除文件
            SwingWorker<Boolean, Integer> worker = new SwingWorker<Boolean, Integer>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    int count = 0;
                    boolean allSuccess = true;
                    
                    for (CloudFile file : selectedFiles) {
                        try {
                            publish(count);
                            statusLabel.setText("正在删除：" + file.getName());
                            
                            boolean success = fileController.deleteFile(file);
                            if (!success) {
                                allSuccess = false;
                            }
                            
                            count++;
                            publish(count);
                            Thread.sleep(200); // 为了更好的用户体验，稍微延迟一下
                        } catch (Exception e) {
                            e.printStackTrace();
                            allSuccess = false;
                            // 继续删除其他文件
                        }
                    }
                    
                    return allSuccess;
                }
                
                @Override
                protected void process(List<Integer> chunks) {
                    int progress = chunks.get(chunks.size() - 1);
                    progressBar.setValue(progress);
                    progressBar.setString(progress + "/" + selectedFiles.size());
                }
                
                @Override
                protected void done() {
                    progressDialog.dispose();
                    try {
                        boolean allSuccess = get();
                        if (allSuccess) {
                            JOptionPane.showMessageDialog(
                                    MainFrame.this,
                                    "所有项目删除成功",
                                    "删除成功",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                        } else {
                            JOptionPane.showMessageDialog(
                                    MainFrame.this,
                                    "部分项目删除失败",
                                    "删除结果",
                                    JOptionPane.WARNING_MESSAGE
                            );
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(
                                MainFrame.this,
                                "删除过程中发生错误",
                                "删除错误",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                    
                    // 更新文件列表和目录树
                    updateFileTable();
                    loadUserDirectories();
                    updateStatusBar();
                }
            };
            
            worker.execute();
            progressDialog.setVisible(true);
        }
    }

    /**
     * 刷新
     */
    private void refresh() {
        showLoadingPanel("正在刷新，请稍候...");
        
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                // 重新加载用户目录树
                loadUserDirectories();
                return null;
            }
            
            @Override
            protected void done() {
                // 更新文件表格
                updateFileTable();
                // 更新状态栏（空间使用情况）
                updateStatusBar();
            }
        };
        
        worker.execute();
    }

    /**
     * 退出登录
     */
    private void logout() {
        int option = JOptionPane.showConfirmDialog(
                this,
                "确定要退出登录吗?",
                "退出确认",
                JOptionPane.YES_NO_OPTION
        );

        if (option == JOptionPane.YES_OPTION) {
            // 打开登录界面
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);

            // 关闭主界面
            this.dispose();
        }
    }

    /**
     * 加载用户目录到树
     */
    private void loadUserDirectories() {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("我的云盘");


        try {
            List<CloudFile> directories = fileController.getAllDirectories(currentUser.getId());

            // 构建目录树结构

            for (CloudFile dir : directories) {
                if (dir.getParentId() == 0) {
                    DefaultMutableTreeNode dirNode = new DefaultMutableTreeNode(dir);
                    root.add(dirNode);
                    addChildrenToNode(dirNode, dir, directories);
                }
            }
            DefaultTreeModel treeModel = new DefaultTreeModel(root);
            directoryTree.setModel(treeModel);


            if (directoryTree.getRowCount() > 0) {
                directoryTree.expandRow(0);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "加载目录结构失败: " + e.getMessage(),
                    "加载错误",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    private void addChildrenToNode(DefaultMutableTreeNode parentNode, CloudFile parentDirectory, List<CloudFile> allDirectories) {
        for (CloudFile subDir : allDirectories) {
            if (subDir.getParentId() == parentDirectory.getId()) {
                DefaultMutableTreeNode subNode = new DefaultMutableTreeNode(subDir);
                parentNode.add(subNode);
                addChildrenToNode(subNode, subDir, allDirectories);
            }
        }
    }



    private void addDirectoryToTree(DefaultMutableTreeNode parentNode, CloudFile directory,
                                    List<CloudFile> allDirectories) {

        boolean shouldAdd = false;
        if (parentNode.getUserObject() instanceof String && "我的云盘".equals(parentNode.getUserObject())) {
            if (directory.getParentId() == 0) {
                shouldAdd = true;
            }
        } else if (parentNode.getUserObject() instanceof CloudFile) {
            if (((CloudFile) parentNode.getUserObject()).getId() == directory.getParentId()) {
                shouldAdd = true;
            }
        }

        if (shouldAdd) {
            DefaultMutableTreeNode dirNode = new DefaultMutableTreeNode(directory);
            parentNode.add(dirNode);


            for (CloudFile subDir : allDirectories) {
                if (subDir.getParentId() == directory.getId()) {
                    addDirectoryToTree(dirNode, subDir, allDirectories);
                }
            }
        } else if (parentNode.getUserObject() instanceof String && "我的云盘".equals(parentNode.getUserObject())) {

            for (int i = 0; i < parentNode.getChildCount(); i++) {
                DefaultMutableTreeNode child = (DefaultMutableTreeNode) parentNode.getChildAt(i);
                if (child.getUserObject() instanceof CloudFile) {
                    addDirectoryToTree(child, directory, allDirectories);
                }
            }
        }
    }


    /**
     * 更新文件表格
     */
    private void updateFileTable() {
        // 如果处于搜索模式，不更新文件表格
        if (isSearchMode) {
            return;
        }
        
        // 显示加载面板
        showLoadingPanel("正在加载文件，请稍候...");
        
        // 使用SwingWorker在后台线程加载文件
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            private List<CloudFile> files;
            
            @Override
            protected Void doInBackground() throws Exception {
                // 清空表格数据
                tableModel.setRowCount(0);
                // 清空选择的文件
                selectedFiles.clear();
                
                try {
                    // 获取当前目录下的文件
                    files = fileController.getFilesByParentId(currentDirectoryId, currentUser.getId());
                } catch (Exception e) {
                    // 捕获异常，稍后在done()方法中处理
                    files = null;
                }
                return null;
            }
            
            @Override
            protected void done() {
                try {
                    if (files != null) {
                        for (CloudFile file : files) {
                            String type = file.isDirectory() ? "文件夹" : file.getType();
                            String size = file.isDirectory() ? "--" : file.getFormattedSize();

                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            String modifiedTime = dateFormat.format(file.getLastModified());

                            Object[] rowData = {
                                    false, // 默认未选择
                                    file.getName(),
                                    type,
                                    size,
                                    modifiedTime,
                                    file.getPath()
                            };

                            tableModel.addRow(rowData);
                        }

                        // 更新状态栏
                        statusLabel.setText("共 " + files.size() + " 个项目");
                        
                        // 更新路径标签
                        updatePathLabel();
                        
                        // 更新缩略图面板
                        updateThumbnailPanel();
                        
                        // 更新文件显示
                        updateFileDisplay();
                    } else {
                        JOptionPane.showMessageDialog(
                                MainFrame.this,
                                "加载文件列表失败",
                                "加载错误",
                                JOptionPane.ERROR_MESSAGE
                        );
                        statusLabel.setText("加载文件列表失败");
                    }
                } finally {
                    // 隐藏加载面板
                    hideLoadingPanel();
                }
            }
        };
        
        // 启动工作线程
        worker.execute();
    }

    /**
     * 显示加载面板
     * @param message 加载提示消息
     */
    private void showLoadingPanel(String message) {
        // 更新加载消息
        loadingLabel.setText(message);
        
        // 移除当前显示的内容
        fileDisplayPanel.removeAll();
        
        // 添加加载面板
        fileDisplayPanel.add(loadingPanel, BorderLayout.CENTER);
        
        // 强制重绘
        fileDisplayPanel.revalidate();
        fileDisplayPanel.repaint();
    }
    
    /**
     * 隐藏加载面板
     */
    private void hideLoadingPanel() {
        // 移除加载面板
        fileDisplayPanel.remove(loadingPanel);
        
        // 重新添加文件显示面板
        if (isThumbnailView) {
            fileScrollPane = new JScrollPane(thumbnailPanel);
            
            // 增强鼠标滚轮滚动速度
            enhanceScrollSpeed(fileScrollPane);
        } else {
            fileScrollPane = new JScrollPane(fileTable);
        }
        
        fileDisplayPanel.add(fileScrollPane, BorderLayout.CENTER);
        fileDisplayPanel.revalidate();
        fileDisplayPanel.repaint();
    }

    /**
     * 为滚动面板增强鼠标滚轮滚动速度
     * 
     * @param scrollPane 要增强的滚动面板
     */
    private void enhanceScrollSpeed(JScrollPane scrollPane) {
        scrollPane.addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                // 将滚动单位乘以7
                int scrollAmount = e.getUnitsToScroll() * 7;
                JScrollBar scrollBar = scrollPane.getVerticalScrollBar();
                int newValue = scrollBar.getValue() + scrollAmount * scrollBar.getUnitIncrement();
                
                // 确保新值在有效范围内
                newValue = Math.max(scrollBar.getMinimum(), Math.min(newValue, scrollBar.getMaximum() - scrollBar.getVisibleAmount()));
                scrollBar.setValue(newValue);
                
                // 消费事件，防止默认滚动
                e.consume();
            }
        });
    }

    /**
     * 更新状态栏
     */
    private void updateStatusBar() {
        try {
            // 更新用户空间使用情况
            fileController.updateUserSpaceUsage(currentUser.getId());

            // 重新获取用户信息
            User updatedUser = fileController.getUserById(currentUser.getId());
            if (updatedUser != null) {
                currentUser = updatedUser;

                // 更新进度条
                double usedSpaceGB = currentUser.getUsedSpace() / (1024.0 * 1024 * 1024);
                double totalSpaceGB = currentUser.getTotalSpace() / (1024.0 * 1024 * 1024);
                double usagePercentage = currentUser.getUsagePercentage();

                spaceProgressBar.setValue((int) usagePercentage);
                spaceProgressBar.setString(String.format("%.2f GB / %.2f GB (%.1f%%)",
                        usedSpaceGB,
                        totalSpaceGB,
                        usagePercentage));

                // 根据使用情况设置颜色
                if (usagePercentage < 70) {
                    spaceProgressBar.setForeground(new Color(76, 175, 80));
                } else if (usagePercentage < 90) {
                    spaceProgressBar.setForeground(new Color(255, 193, 7));
                } else {
                    spaceProgressBar.setForeground(new Color(244, 67, 54));
                }
            } else {
                statusLabel.setText("无法获取更新后的用户信息。");
            }
        } catch (Exception e) {

            System.err.println("空间信息更新失败: " + e.getMessage());
            if (statusLabel.getText().startsWith("共") || statusLabel.getText().equals("就绪")) {
                statusLabel.setText(statusLabel.getText() + " (空间信息更新失败)");
            } else {
                statusLabel.setText("空间信息更新失败");
            }
        }
    }

    /**
     * 更新目录树选择
     *
     * @param directory 目录
     */
    private void updateTreeSelection(CloudFile directory) {
        DefaultMutableTreeNode root = (DefaultMutableTreeNode) directoryTree.getModel().getRoot();
        // 查找对应的节点
        DefaultMutableTreeNode targetNode = findNodeByDirectory(root, directory);

        if (targetNode != null) {
            // 创建路径并设置选中
            javax.swing.tree.TreePath path = new javax.swing.tree.TreePath(targetNode.getPath());
            directoryTree.setSelectionPath(path);
            directoryTree.scrollPathToVisible(path);
        }
    }

    /**
     * 在树中查找对应目录的节点
     *
     * @param parentNode      父节点
     * @param targetDirectory 目标目录
     * @return 找到的节点，如果未找到则返回null
     */
    private DefaultMutableTreeNode findNodeByDirectory(DefaultMutableTreeNode parentNode, CloudFile targetDirectory) {
        // 检查当前节点
        if (parentNode.getUserObject() instanceof CloudFile) {
            CloudFile nodeFile = (CloudFile) parentNode.getUserObject();
            if (nodeFile.getId() == targetDirectory.getId()) {
                return parentNode;
            }
        }

        // 递归检查子节点
        for (int i = 0; i < parentNode.getChildCount(); i++) {
            DefaultMutableTreeNode childNode = (DefaultMutableTreeNode) parentNode.getChildAt(i);
            DefaultMutableTreeNode result = findNodeByDirectory(childNode, targetDirectory);
            if (result != null) {
                return result;
            }
        }

        // 未找到
        return null;
    }

    /**
     * 切换视图（表格/缩略图）
     */
    private void toggleView() {
        isThumbnailView = !isThumbnailView; // 切换视图模式
        
        // 更新按钮文本和图标
        viewToggleButton.setText(isThumbnailView ? "列表视图" : "缩略图");
        
        try {
            // 加载合适的图标
            String iconPath = isThumbnailView ? LIST_VIEW_ICON_PATH : THUMBNAIL_VIEW_ICON_PATH;
            File iconFile = new File(iconPath);
            if (iconFile.exists()) {
                ImageIcon originalIcon = new ImageIcon(iconFile.getAbsolutePath());
                
                if (originalIcon.getImage() != null && originalIcon.getIconWidth() > 0) {
                    // 使用高质量图标
                    Icon highQualityIcon = getHighQualityIcon(originalIcon, 16);
                    viewToggleButton.setIcon(highQualityIcon);
                }
            }
        } catch (Exception e) {
            System.err.println("无法加载视图切换按钮图标: " + e.getMessage());
        }
        
        // 显示加载指示器
        showLoadingPanel("正在切换视图，请稍候...");
        
        // 使用SwingWorker异步切换视图
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                // 给一些时间显示加载指示器
                Thread.sleep(500);
                return null;
            }
            
            @Override
            protected void done() {
                // 更新显示
                updateFileDisplay();
                hideLoadingPanel();
            }
        };
        
        worker.execute();
    }
    
    /**
     * 更新文件显示（根据当前视图模式）
     */
    private void updateFileDisplay() {
        // 先移除当前显示的内容
        fileDisplayPanel.remove(fileScrollPane);
        
        if (isThumbnailView) {
            // 使用缩略图模式
            updateThumbnailPanel();
            fileScrollPane = new JScrollPane(thumbnailPanel);
            
            // 增强鼠标滚轮滚动速度
            enhanceScrollSpeed(fileScrollPane);
        } else {
            // 使用表格模式
            fileScrollPane = new JScrollPane(fileTable);
        }
        
        // 添加到显示面板并更新UI
        fileDisplayPanel.add(fileScrollPane, BorderLayout.CENTER);
        fileDisplayPanel.revalidate();
        fileDisplayPanel.repaint();
    }
    
    /**
     * 创建缩略图面板
     */
    private void updateThumbnailPanel() {
        thumbnailPanel.removeAll();
        selectedFiles.clear();
        
        try {
            // 获取当前目录下的文件
            List<CloudFile> files = fileController.getFilesByParentId(currentDirectoryId, currentUser.getId());
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            
            for (CloudFile file : files) {
                // 创建包含整个缩略图项的外层面板
                JPanel itemPanel = new JPanel();
                itemPanel.setLayout(new BorderLayout(0, 0));
                // 不设置首选大小，让GridLayout控制大小
                itemPanel.setBackground(Color.WHITE);
                // 修改边框填充，减少左侧空白：将左侧边距从10减少到5
                itemPanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 10));
                
                // 创建内层面板，使用固定布局保持固定间距
                JPanel innerPanel = new JPanel();
                innerPanel.setLayout(null); // 使用绝对定位
                innerPanel.setOpaque(false);
                // 设置内层面板的大小足够容纳所有元素
                innerPanel.setPreferredSize(new Dimension(NEW_THUMBNAIL_SIZE + 20, NEW_THUMBNAIL_SIZE + 60));
                
                // 添加选择框
                JCheckBox selectBox = new JCheckBox();
                selectBox.setOpaque(false);
                // 向左移动选择框位置
                selectBox.setBounds(0, 5, 20, 20);
                innerPanel.add(selectBox);
                
                // 获取文件图标
                String fileType = file.isDirectory() ? "文件夹" : file.getType();
                String fileExtension = "";
                
                // 尝试从文件名获取扩展名
                String fileName = file.getName();
                int dotIndex = fileName.lastIndexOf('.');
                if (dotIndex > 0 && dotIndex < fileName.length() - 1) {
                    fileExtension = fileName.substring(dotIndex + 1).toLowerCase();
                }
                
                // 优先使用文件扩展名获取图标，如果没有扩展名则使用类型
                Icon originalIcon = null;
                if (!fileExtension.isEmpty()) {
                    originalIcon = FileIconUtil.getFileTypeIcon(fileExtension);
                }
                
                // 如果没有从扩展名获取到图标，尝试使用类型
                if (originalIcon == null || (originalIcon instanceof ImageIcon && ((ImageIcon) originalIcon).getIconWidth() <= 0)) {
                    originalIcon = FileIconUtil.getFileTypeIcon(fileType);
                }
                
                // 创建更大尺寸的图标，提高分辨率
                Icon largeIcon = originalIcon;
                if (originalIcon instanceof ImageIcon) {
                    ImageIcon imgIcon = (ImageIcon) originalIcon;
                    if (imgIcon.getIconWidth() > 0) {
                        try {
                            // 使用高质量图像处理
                            largeIcon = getHighQualityIcon(imgIcon, NEW_THUMBNAIL_SIZE);
                        } catch (Exception e) {
                            System.err.println("设置图标时出错: " + e.getMessage());
                        }
                    }
                }
                
                // 创建图标标签
                JLabel iconLabel = new JLabel(largeIcon);
                iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
                // 精确定位图标位置，使其位于面板顶部并居中，向左偏移5像素
                int iconX = (innerPanel.getPreferredSize().width - NEW_THUMBNAIL_SIZE) / 2 - 5;
                iconLabel.setBounds(iconX, 0, NEW_THUMBNAIL_SIZE, NEW_THUMBNAIL_SIZE);
                innerPanel.add(iconLabel);
                
                // 处理文件名 - 限制最大长度，过长则显示省略号
                String displayName = fileName;
                if (fileName.length() > 15) {
                    // 如果文件名超长，保留前后，中间用...替代
                    int frontChars = 7;
                    int backChars = 7;
                    if (dotIndex > 0) {
                        // 对于有扩展名的文件，确保扩展名完整显示
                        backChars = fileName.length() - dotIndex;
                        frontChars = 15 - backChars - 3; // 3是...的长度
                        frontChars = Math.max(1, frontChars); // 至少显示1个字符
                    }
                    
                    displayName = fileName.substring(0, frontChars) + "..." + 
                                 fileName.substring(fileName.length() - backChars);
                }
                
                // 创建文件名标签
                JLabel nameLabel = new JLabel(displayName);
                nameLabel.setHorizontalAlignment(SwingConstants.CENTER);
                nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 14)); // 更大更粗的字体
                // 精确定位文件名位置，在图标下方固定距离
                int nameWidth = innerPanel.getPreferredSize().width;
                nameLabel.setBounds(0, NEW_THUMBNAIL_SIZE + 5, nameWidth, 20);
                innerPanel.add(nameLabel);
                
                // 确保信息标签有固定宽度，以避免被截断
                JLabel infoLabel = new JLabel();
                infoLabel.setHorizontalAlignment(SwingConstants.CENTER);
                infoLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
                infoLabel.setForeground(Color.GRAY);
                
                // 设置文件信息标签内容
                if (file.isDirectory()) {
                    infoLabel.setText("文件夹");
                } else {
                    String formattedSize = file.getFormattedSize();
                    String lastModified = dateFormat.format(file.getLastModified());
                    infoLabel.setText(formattedSize + " | " + lastModified);
                }
                
                // 精确定位信息标签位置，同样修改左侧边距为0
                infoLabel.setBounds(0, NEW_THUMBNAIL_SIZE + 25, nameWidth, 20);
                innerPanel.add(infoLabel);
                
                // 添加内层面板到外层面板
                itemPanel.add(innerPanel, BorderLayout.CENTER);
                
                // 添加选择框事件监听
                final CloudFile currentFile = file; // 创建final变量供Lambda表达式使用
                selectBox.addActionListener(e -> {
                    boolean isSelected = selectBox.isSelected();
                    if (isSelected) {
                        if (!selectedFiles.contains(currentFile)) {
                            selectedFiles.add(currentFile);
                        }
                    } else {
                        selectedFiles.remove(currentFile);
                    }
                    updateButtonsState();
                });
                
                // 文件点击事件
                itemPanel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        // 检查点击位置是否在复选框区域内
                        Point pointInPanel = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), innerPanel);
                        // 复选框的位置和大小，更新为新位置
                        Rectangle checkBoxBounds = new Rectangle(0, 5, 20, 20);
                        
                        if (checkBoxBounds.contains(pointInPanel)) {
                            // 点击的是复选框，切换选择状态
                            selectBox.setSelected(!selectBox.isSelected());
                            selectBox.getActionListeners()[0].actionPerformed(
                                new ActionEvent(selectBox, ActionEvent.ACTION_PERFORMED, "")
                            );
                            return;
                        }
                        
                        // 双击事件处理
                        if (e.getClickCount() == 2) {
                            if (currentFile.isDirectory()) {
                                // 文件夹双击时进入文件夹
                                // 保存当前目录到历史记录，避免添加相同的目录ID
                                if (currentDirectoryId != currentFile.getId()) {
                                    directoryHistory.push(currentDirectoryId);
                                    currentDirectoryId = currentFile.getId();
                                    updateFileTable();
                                    
                                    // 更新目录树选择
                                    updateTreeSelection(currentFile);
                                }
                            } else {
                                // 询问是否下载文件
                                int option = JOptionPane.showConfirmDialog(
                                    MainFrame.this,
                                    "是否要下载文件 " + currentFile.getName() + "?",
                                    "下载确认",
                                    JOptionPane.YES_NO_OPTION
                                );
                                
                                if (option == JOptionPane.YES_OPTION) {
                                    downloadSelectedFiles();
                                }
                            }
                        } else if (e.getClickCount() == 1) {
                            // 单击事件处理 - 根据文件类型决定行为
                            if (currentFile.isDirectory()) {
                                // 文件夹单击时进入文件夹
                                if (currentDirectoryId != currentFile.getId()) {
                                    directoryHistory.push(currentDirectoryId);
                                    currentDirectoryId = currentFile.getId();
                                    updateFileTable();
                                    
                                    // 更新目录树选择
                                    updateTreeSelection(currentFile);
                                }
                            } else {
                                // 文件单击时切换选择状态
                                selectBox.setSelected(!selectBox.isSelected());
                                selectBox.getActionListeners()[0].actionPerformed(
                                    new ActionEvent(selectBox, ActionEvent.ACTION_PERFORMED, "")
                                );
                            }
                        }
                    }
                });
                
                thumbnailPanel.add(itemPanel);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this,
                "加载文件列表失败: " + e.getMessage(),
                "加载错误",
                JOptionPane.ERROR_MESSAGE
            );
        }
        
        thumbnailPanel.revalidate();
        thumbnailPanel.repaint();
    }

    /**
     * 获取高质量放大后的图标
     * 
     * @param originalIcon 原始图标
     * @param size 目标尺寸
     * @return 高质量放大后的图标
     */
    private Icon getHighQualityIcon(Icon originalIcon, int size) {
        if (originalIcon == null) {
            return null;
        }
        
        try {
            if (originalIcon instanceof ImageIcon) {
                ImageIcon imageIcon = (ImageIcon) originalIcon;
                Image image = imageIcon.getImage();
                
                if (image != null && imageIcon.getIconWidth() > 0) {
                    // 如果图标已经是合适的尺寸，直接返回
                    if (imageIcon.getIconWidth() == size && imageIcon.getIconHeight() == size) {
                        return imageIcon;
                    }
                    
                    // 使用高质量图像缩放
                    Image scaledImage = image.getScaledInstance(size, size, Image.SCALE_SMOOTH);
                    return new ImageIcon(scaledImage);
                }
            }
        } catch (Exception e) {
            System.err.println("获取高质量图标失败: " + e.getMessage());
        }
        
        return originalIcon;
    }

    /**
     * 下载所选文件
     */
    private void downloadSelectedFiles() {
        if (selectedFiles.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "请先选择要下载的文件",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        
        // 过滤掉文件夹，只下载文件
        List<CloudFile> filesToDownload = new ArrayList<>();
        for (CloudFile file : selectedFiles) {
            if (!file.isDirectory()) {
                filesToDownload.add(file);
            }
        }
        
        if (filesToDownload.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "所选项中没有可下载的文件（不能下载文件夹）",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        
        // 选择下载目录
        JFileChooser dirChooser = new JFileChooser();
        dirChooser.setDialogTitle("选择下载位置");
        dirChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        dirChooser.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
        
        int result = dirChooser.showDialog(this, "选择目录");
        if (result == JFileChooser.APPROVE_OPTION) {
            final File targetDir = dirChooser.getSelectedFile();
            
            // 创建下载进度对话框
            JDialog progressDialog = new JDialog(this, "批量下载进度", true);
            JProgressBar progressBar = new JProgressBar(0, filesToDownload.size());
            progressBar.setStringPainted(true);
            progressBar.setForeground(new Color(76, 175, 80));
            progressBar.setString("0/" + filesToDownload.size());
            
            JLabel statusLabel = new JLabel("正在准备批量下载...");
            statusLabel.setHorizontalAlignment(JLabel.CENTER);
            statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
            
            JPanel progressPanel = new JPanel(new BorderLayout());
            progressPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            progressPanel.add(statusLabel, BorderLayout.NORTH);
            progressPanel.add(progressBar, BorderLayout.CENTER);
            
            progressDialog.setContentPane(progressPanel);
            progressDialog.setSize(400, 150);
            progressDialog.setLocationRelativeTo(this);
            progressDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
            
            // 使用SwingWorker下载文件
            SwingWorker<Void, Integer> worker = new SwingWorker<Void, Integer>() {
                @Override
                protected Void doInBackground() throws Exception {
                    int count = 0;
                    for (CloudFile file : filesToDownload) {
                        try {
                            publish(count);
                            statusLabel.setText("正在下载：" + file.getName());
                            
                            // 下载文件
                            String targetPath = targetDir.getAbsolutePath() + File.separator + file.getName();
                            boolean success = fileController.downloadFile(file, targetPath);
                            
                            if (!success) {
                                throw new Exception("下载失败：" + file.getName());
                            }
                            
                            count++;
                            publish(count);
                            Thread.sleep(500); // 为了更好的用户体验，稍微延迟一下
                        } catch (Exception e) {
                            e.printStackTrace();
                            // 继续下载其他文件
                        }
                    }
                    return null;
                }
                
                @Override
                protected void process(List<Integer> chunks) {
                    int progress = chunks.get(chunks.size() - 1);
                    progressBar.setValue(progress);
                    progressBar.setString(progress + "/" + filesToDownload.size());
                }
                
                @Override
                protected void done() {
                    progressDialog.dispose();
                    JOptionPane.showMessageDialog(
                            MainFrame.this,
                            "批量下载完成",
                            "下载成功",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                }
            };
            
            worker.execute();
            progressDialog.setVisible(true);
        }
    }

    /**
     * 返回上一级目录
     */
    private void navigateBack() {
        if (!directoryHistory.isEmpty()) {
            try {
                // 获取上一级目录ID
                int previousDirectoryId = directoryHistory.pop();
                
                // 如果当前已经在根目录，不执行任何操作
                if (currentDirectoryId == 0) {
                    return;
                }
                
                // 如果历史记录中的目录ID与当前目录ID相同，继续弹出历史记录
                if (previousDirectoryId == currentDirectoryId && !directoryHistory.isEmpty()) {
                    previousDirectoryId = directoryHistory.pop();
                }
                
                // 设置当前目录ID为上一级目录ID
                final int finalPreviousDirectoryId = previousDirectoryId;
                currentDirectoryId = finalPreviousDirectoryId;
                
                // 更新文件表格
                updateFileTable();
                
                // 更新目录树选择
                if (finalPreviousDirectoryId == 0) {
                    // 如果是根目录，选择根节点
                    DefaultMutableTreeNode root = (DefaultMutableTreeNode) directoryTree.getModel().getRoot();
                    directoryTree.setSelectionPath(new javax.swing.tree.TreePath(root.getPath()));
                } else {
                    // 否则查找对应目录节点
                    try {
                        // 获取当前目录对象
                        CloudFile directory = fileController.getFilesByParentId(0, currentUser.getId())
                                                         .stream()
                                                         .filter(f -> f.getId() == finalPreviousDirectoryId)
                                                         .findFirst()
                                                         .orElse(null);
                        
                        if (directory != null) {
                            updateTreeSelection(directory);
                        } else {
                            // 如果找不到目录，尝试返回到根目录
                            currentDirectoryId = 0;
                            updateFileTable();
                            DefaultMutableTreeNode root = (DefaultMutableTreeNode) directoryTree.getModel().getRoot();
                            directoryTree.setSelectionPath(new javax.swing.tree.TreePath(root.getPath()));
                        }
                    } catch (Exception e) {
                        // 出错时返回到根目录
                        currentDirectoryId = 0;
                        updateFileTable();
                        DefaultMutableTreeNode root = (DefaultMutableTreeNode) directoryTree.getModel().getRoot();
                        directoryTree.setSelectionPath(new javax.swing.tree.TreePath(root.getPath()));
                    }
                }
                
                // 更新路径标签
                updatePathLabel();
            } catch (Exception e) {
                // 出错时返回到根目录
                currentDirectoryId = 0;
                updateFileTable();
                DefaultMutableTreeNode root = (DefaultMutableTreeNode) directoryTree.getModel().getRoot();
                directoryTree.setSelectionPath(new javax.swing.tree.TreePath(root.getPath()));
                updatePathLabel();
            }
        } else {
            // 如果没有历史记录但不在根目录，则返回根目录
            if (currentDirectoryId != 0) {
                currentDirectoryId = 0;
                updateFileTable();
                DefaultMutableTreeNode root = (DefaultMutableTreeNode) directoryTree.getModel().getRoot();
                directoryTree.setSelectionPath(new javax.swing.tree.TreePath(root.getPath()));
                updatePathLabel();
            }
        }
    }

    /**
     * 更新路径标签
     */
    private void updatePathLabel() {
        // 如果处于搜索模式，不更新路径标签
        if (isSearchMode) {
            return;
        }
        
        if (currentDirectoryId == 0) {
            pathLabel.setText("我的云盘");
        } else {
            try {
                // 获取当前目录的文件列表
                List<CloudFile> files = fileController.getFilesByParentId(currentDirectoryId, currentUser.getId());
                if (!files.isEmpty()) {
                    // 获取第一个文件的路径，并截取父目录路径
                    String path = files.get(0).getPath();
                    int lastSlashIndex = path.lastIndexOf('/');
                    if (lastSlashIndex > 0) {
                        pathLabel.setText(path.substring(0, lastSlashIndex));
                    } else {
                        pathLabel.setText(path);
                    }
                } else {
                    pathLabel.setText("我的云盘");
                }
            } catch (Exception e) {
                System.err.println("获取目录路径失败: " + e.getMessage());
                pathLabel.setText("我的云盘");
            }
        }
    }
    
    /**
     * 重命名选中的文件或文件夹
     */
    private void renameSelectedFile() {
        if (selectedFiles.isEmpty() || selectedFiles.size() > 1) {
            JOptionPane.showMessageDialog(
                    this,
                    "不支持多重命名，请选择单个文件或文件夹进行重命名",
                    "提示",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        
        CloudFile fileToRename = selectedFiles.get(0);
        String oldName = fileToRename.getName();
        
        String newName = JOptionPane.showInputDialog(
                this,
                "请输入新名称:",
                "重命名",
                JOptionPane.QUESTION_MESSAGE
        );
        
        if (newName != null && !newName.trim().isEmpty() && !newName.equals(oldName)) {
            try {
                CloudFile renamedFile = fileController.renameFile(fileToRename, newName.trim());
                
                if (renamedFile != null) {
                    JOptionPane.showMessageDialog(
                            this,
                            "重命名成功",
                            "成功",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    
                    // 更新文件列表和目录树
                    updateFileTable();
                    loadUserDirectories();
                    updateStatusBar();
                } else {
                    JOptionPane.showMessageDialog(
                            this,
                            "重命名失败",
                            "错误",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        this,
                        "重命名过程中发生错误: " + e.getMessage(),
                        "重命名错误",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    /**
     * 执行搜索操作
     */
    private void performSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "请输入搜索关键词",
                "搜索提示",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        
        try {
            // 显示加载状态
            showLoadingPanel("正在搜索，请稍候...");
            
            // 执行搜索（从根目录开始搜索）
            List<CloudFile> searchResults = fileController.searchFiles(keyword, currentUser.getId());
            
            // 更新界面状态
            isSearchMode = true;
            currentSearchKeyword = keyword;
            clearSearchButton.setVisible(true);
            
            // 更新路径标签
            pathLabel.setText("搜索结果: \"" + keyword + "\" (" + searchResults.size() + "个结果)");
            
            // 显示搜索结果
            displaySearchResults(searchResults);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this,
                "搜索时发生错误: " + e.getMessage(),
                "搜索错误",
                JOptionPane.ERROR_MESSAGE
            );
            hideLoadingPanel();
        }
    }

    /**
     * 清除搜索，返回正常浏览模式
     */
    private void clearSearch() {
        searchField.setText("");
        isSearchMode = false;
        currentSearchKeyword = "";
        clearSearchButton.setVisible(false);
        
        // 返回当前目录的正常浏览
        updateFileTable();
        updatePathLabel();
    }

    /**
     * 显示搜索结果
     */
    private void displaySearchResults(List<CloudFile> searchResults) {
        if (isThumbnailView) {
            updateThumbnailPanelWithResults(searchResults);
        } else {
            updateTableWithResults(searchResults);
        }
        hideLoadingPanel();
    }

    /**
     * 使用搜索结果更新缩略图面板
     */
    private void updateThumbnailPanelWithResults(List<CloudFile> files) {
        thumbnailPanel.removeAll();
        selectedFiles.clear();
        
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            
            for (CloudFile file : files) {
                // 创建包含整个缩略图项的外层面板
                JPanel itemPanel = new JPanel();
                itemPanel.setLayout(new BorderLayout(0, 0));
                itemPanel.setBackground(Color.WHITE);
                itemPanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 10));
                
                // 创建内层面板，使用固定布局保持固定间距
                JPanel innerPanel = new JPanel();
                innerPanel.setLayout(null); // 使用绝对定位
                innerPanel.setOpaque(false);
                innerPanel.setPreferredSize(new Dimension(NEW_THUMBNAIL_SIZE + 20, NEW_THUMBNAIL_SIZE + 60));
                
                // 添加选择框
                JCheckBox selectBox = new JCheckBox();
                selectBox.setOpaque(false);
                selectBox.setBounds(0, 5, 20, 20);
                innerPanel.add(selectBox);
                
                // 获取文件图标
                String fileType = file.isDirectory() ? "文件夹" : file.getType();
                String fileExtension = "";
                
                // 尝试从文件名获取扩展名
                String fileName = file.getName();
                int dotIndex = fileName.lastIndexOf('.');
                if (dotIndex > 0 && dotIndex < fileName.length() - 1) {
                    fileExtension = fileName.substring(dotIndex + 1).toLowerCase();
                }
                
                // 优先使用文件扩展名获取图标，如果没有扩展名则使用类型
                Icon originalIcon = null;
                if (!fileExtension.isEmpty()) {
                    originalIcon = FileIconUtil.getFileTypeIcon(fileExtension);
                }
                
                // 如果没有从扩展名获取到图标，尝试使用类型
                if (originalIcon == null || (originalIcon instanceof ImageIcon && ((ImageIcon) originalIcon).getIconWidth() <= 0)) {
                    originalIcon = FileIconUtil.getFileTypeIcon(fileType);
                }
                
                // 创建更大尺寸的图标，提高分辨率
                Icon largeIcon = originalIcon;
                if (originalIcon instanceof ImageIcon) {
                    ImageIcon imgIcon = (ImageIcon) originalIcon;
                    if (imgIcon.getIconWidth() > 0) {
                        try {
                            largeIcon = getHighQualityIcon(imgIcon, NEW_THUMBNAIL_SIZE);
                        } catch (Exception e) {
                            System.err.println("设置图标时出错: " + e.getMessage());
                        }
                    }
                }
                
                // 创建图标标签
                JLabel iconLabel = new JLabel(largeIcon);
                iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
                int iconX = (innerPanel.getPreferredSize().width - NEW_THUMBNAIL_SIZE) / 2 - 5;
                iconLabel.setBounds(iconX, 0, NEW_THUMBNAIL_SIZE, NEW_THUMBNAIL_SIZE);
                innerPanel.add(iconLabel);
                
                // 处理文件名 - 限制最大长度，过长则显示省略号
                String displayName = fileName;
                if (fileName.length() > 15) {
                    int frontChars = 7;
                    int backChars = 7;
                    if (dotIndex > 0) {
                        backChars = fileName.length() - dotIndex;
                        frontChars = 15 - backChars - 3;
                        frontChars = Math.max(1, frontChars);
                    }
                    
                    displayName = fileName.substring(0, frontChars) + "..." + 
                                 fileName.substring(fileName.length() - backChars);
                }
                
                // 创建文件名标签
                JLabel nameLabel = new JLabel(displayName);
                nameLabel.setHorizontalAlignment(SwingConstants.CENTER);
                nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
                int nameWidth = innerPanel.getPreferredSize().width;
                nameLabel.setBounds(0, NEW_THUMBNAIL_SIZE + 5, nameWidth, 20);
                innerPanel.add(nameLabel);
                
                // 创建信息标签
                JLabel infoLabel = new JLabel();
                infoLabel.setHorizontalAlignment(SwingConstants.CENTER);
                infoLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
                infoLabel.setForeground(Color.GRAY);
                
                // 设置文件信息标签内容
                if (file.isDirectory()) {
                    infoLabel.setText("文件夹");
                } else {
                    String formattedSize = file.getFormattedSize();
                    String lastModified = dateFormat.format(file.getLastModified());
                    infoLabel.setText(formattedSize + " | " + lastModified);
                }
                
                infoLabel.setBounds(0, NEW_THUMBNAIL_SIZE + 25, nameWidth, 20);
                innerPanel.add(infoLabel);
                
                // 添加内层面板到外层面板
                itemPanel.add(innerPanel, BorderLayout.CENTER);
                
                // 添加选择框事件监听
                final CloudFile currentFile = file;
                selectBox.addActionListener(e -> {
                    boolean isSelected = selectBox.isSelected();
                    if (isSelected) {
                        if (!selectedFiles.contains(currentFile)) {
                            selectedFiles.add(currentFile);
                        }
                    } else {
                        selectedFiles.remove(currentFile);
                    }
                    updateButtonsState();
                });
                
                // 文件点击事件
                itemPanel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        Point pointInPanel = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), innerPanel);
                        Rectangle checkBoxBounds = new Rectangle(0, 5, 20, 20);
                        
                        if (checkBoxBounds.contains(pointInPanel)) {
                            selectBox.setSelected(!selectBox.isSelected());
                            selectBox.getActionListeners()[0].actionPerformed(
                                new ActionEvent(selectBox, ActionEvent.ACTION_PERFORMED, "")
                            );
                            return;
                        }
                        
                        if (e.getClickCount() == 2) {
                            if (currentFile.isDirectory()) {
                                // 文件夹双击时进入文件夹
                                if (currentDirectoryId != currentFile.getId()) {
                                    directoryHistory.push(currentDirectoryId);
                                    currentDirectoryId = currentFile.getId();
                                    clearSearch(); // 清除搜索状态
                                    updateFileTable();
                                    updateTreeSelection(currentFile);
                                }
                            } else {
                                // 询问是否下载文件
                                int option = JOptionPane.showConfirmDialog(
                                    MainFrame.this,
                                    "是否要下载文件 " + currentFile.getName() + "?",
                                    "下载确认",
                                    JOptionPane.YES_NO_OPTION
                                );
                                
                                if (option == JOptionPane.YES_OPTION) {
                                    downloadSelectedFiles();
                                }
                            }
                        } else if (e.getClickCount() == 1) {
                            if (currentFile.isDirectory()) {
                                // 文件夹单击时进入文件夹
                                if (currentDirectoryId != currentFile.getId()) {
                                    directoryHistory.push(currentDirectoryId);
                                    currentDirectoryId = currentFile.getId();
                                    clearSearch(); // 清除搜索状态
                                    updateFileTable();
                                    updateTreeSelection(currentFile);
                                }
                            } else {
                                // 文件单击时切换选择状态
                                selectBox.setSelected(!selectBox.isSelected());
                                selectBox.getActionListeners()[0].actionPerformed(
                                    new ActionEvent(selectBox, ActionEvent.ACTION_PERFORMED, "")
                                );
                            }
                        }
                    }
                });
                
                thumbnailPanel.add(itemPanel);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this,
                "加载搜索结果失败: " + e.getMessage(),
                "加载错误",
                JOptionPane.ERROR_MESSAGE
            );
        }
        
        thumbnailPanel.revalidate();
        thumbnailPanel.repaint();
    }

    /**
     * 使用搜索结果更新表格
     */
    private void updateTableWithResults(List<CloudFile> files) {
        tableModel.setRowCount(0);
        selectedFiles.clear();
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        for (CloudFile file : files) {
            String type = file.isDirectory() ? "文件夹" : file.getType();
            String size = file.isDirectory() ? "--" : file.getFormattedSize();
            String modifiedTime = dateFormat.format(file.getLastModified());
            
            Object[] rowData = {
                false, // 默认未选择
                file.getName(),
                type,
                size,
                modifiedTime,
                file.getPath()
            };
            
            tableModel.addRow(rowData);
        }
        
        // 更新状态栏
        statusLabel.setText("搜索结果: " + files.size() + " 个项目");
    }
}