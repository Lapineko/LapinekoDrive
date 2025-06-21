package com.clouddrive.view;

import com.clouddrive.controller.UserController;
import com.clouddrive.model.User;
import com.clouddrive.util.MessageUtil;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.geom.RoundRectangle2D;
import java.awt.BasicStroke;

/**
 * 登录界面
 */
public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private UserController userController;

    // 定义颜色常量
    private final Color BORDER_COLOR = new Color(100, 181, 246);
    private final Color FOCUS_COLOR = new Color(33, 150, 243);
    private final Color BUTTON_COLOR = new Color(33, 150, 243);
    private final Color BUTTON_HOVER_COLOR = new Color(41, 182, 246); // 悬停颜色（较柔和的亮蓝色）
    private final Color BUTTON_PRESSED_COLOR = new Color(3, 155, 229); // 按下颜色（较柔和的深蓝色）
    private final Color BUTTON_TEXT_COLOR = Color.WHITE;

    /**
     * 构造函数
     */
    public LoginFrame() {
        userController = new UserController();
        initComponents();
        setTitle("云盘系统 - 登录");
        setSize(400, 370);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    /**
     * 初始化界面组件
     */
    private void initComponents() {
        // 创建面板，使用绝对布局以便精确控制组件位置和大小
        JPanel mainPanel = new JPanel(null);
        mainPanel.setBackground(Color.WHITE);

        // 标题面板
        JPanel titlePanel = new JPanel();
        titlePanel.setBounds(20, 20, 360, 50);
        titlePanel.setBackground(Color.WHITE);
        JLabel titleLabel = new JLabel("欢迎使用云盘系统");
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 24));
        titleLabel.setForeground(new Color(50, 50, 50));
        titlePanel.add(titleLabel);

        // 圆角边框
        Border roundedBorder = new LineBorder(BORDER_COLOR, 1, true);
        EmptyBorder margin = new EmptyBorder(10, 10, 10, 10);

        // 用户名标签
        JLabel usernameLabel = new JLabel("用户名");
        usernameLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 16));
        usernameLabel.setBounds(50, 80, 300, 25);

        // 用户名输入框
        usernameField = new JTextField();
        usernameField.setFont(new Font("Microsoft YaHei", Font.PLAIN, 16));
        usernameField.setBorder(BorderFactory.createCompoundBorder(roundedBorder, margin));
        usernameField.setBounds(50, 105, 300, 40);

        // 密码标签
        JLabel passwordLabel = new JLabel("密码");
        passwordLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 16));
        passwordLabel.setBounds(50, 155, 300, 25);

        // 密码输入框
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Microsoft YaHei", Font.PLAIN, 16));
        passwordField.setBorder(BorderFactory.createCompoundBorder(roundedBorder, margin));
        passwordField.setBounds(50, 180, 300, 40);

        // 添加焦点监听器，实现获取焦点时边框变色效果
        addFocusListener(usernameField);
        addFocusListener(passwordField);

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBounds(50, 240, 300, 60);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(Color.WHITE);

        // 登录按钮
        loginButton = new JButton("登录") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // 设置按钮背景色
                if (getModel().isPressed()) {
                    // 按下状态颜色稍深
                    g2.setColor(BUTTON_PRESSED_COLOR);
                } else if (getModel().isRollover()) {
                    // 悬停状态颜色稍亮
                    g2.setColor(BUTTON_HOVER_COLOR);
                } else {
                    // 普通状态
                    g2.setColor(BUTTON_COLOR);
                }
                
                // 绘制圆角矩形
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 8, 8));
                
                g2.dispose();
                
                super.paintComponent(g);
            }
        };
        loginButton.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        loginButton.setForeground(BUTTON_TEXT_COLOR);
        loginButton.setContentAreaFilled(false); // 不使用默认填充，使用自定义绘制
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setOpaque(false); // 设置为透明
        loginButton.setPreferredSize(new Dimension(120, 40));

        // 美化注册按钮
        registerButton = new JButton("注册") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // 设置按钮背景色 - 注册按钮使用白色背景
                g2.setColor(Color.WHITE);
                
                // 绘制圆角矩形
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 8, 8));
                
                // 绘制蓝色边框
                g2.setColor(BUTTON_COLOR);
                g2.setStroke(new BasicStroke(1));
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth()-1, getHeight()-1, 8, 8));
                
                g2.dispose();
                
                super.paintComponent(g);
            }
        };
        registerButton.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        registerButton.setForeground(BUTTON_COLOR);
        registerButton.setContentAreaFilled(false);
        registerButton.setFocusPainted(false);
        registerButton.setBorderPainted(false);
        registerButton.setOpaque(false);
        registerButton.setPreferredSize(new Dimension(120, 40));

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        // 添加所有组件到主面板
        mainPanel.add(titlePanel);
        mainPanel.add(usernameLabel);
        mainPanel.add(usernameField);
        mainPanel.add(passwordLabel);
        mainPanel.add(passwordField);
        mainPanel.add(buttonPanel);

        // 内容面板
        setContentPane(mainPanel);

        // 添加事件监听器
        addEventListeners();
    }

    /**
     * 为输入框添加焦点监听器
     */
    private void addFocusListener(JTextField textField) {
        final Border defaultBorder = textField.getBorder();
        final Border focusBorder = BorderFactory.createCompoundBorder(
                new LineBorder(FOCUS_COLOR, 2, true),
                new EmptyBorder(9, 9, 9, 9)
        );

        textField.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                textField.setBorder(focusBorder);
            }

            @Override
            public void focusLost(FocusEvent e) {
                textField.setBorder(defaultBorder);
            }
        });
    }

    /**
     * 添加事件监听器
     */
    private void addEventListeners() {
        // 登录按钮事件
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText();
                String password = new String(passwordField.getPassword());

                if (username.isEmpty() || password.isEmpty()) {
                    MessageUtil.showErrorMessage(
                            LoginFrame.this,
                            "用户名和密码不能为空",
                            "登录失败"
                    );
                    return;
                }

                User user = userController.login(username, password);
                if (user != null) {
                    // 使用MessageUtil显示登录成功消息
                    MessageUtil.showInfoMessage(
                            LoginFrame.this,
                            "登录成功",
                            "提示"
                    );

                    // 打开主界面
                    MainFrame mainFrame = new MainFrame(user);
                    mainFrame.setVisible(true);

                    // 关闭登录界面
                    LoginFrame.this.dispose();
                } else {
                    MessageUtil.showErrorMessage(
                            LoginFrame.this,
                            "用户名或密码错误",
                            "登录失败"
                    );
                }
            }
        });

        // 注册按钮事件
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 打开注册界面
                RegisterFrame registerFrame = new RegisterFrame();
                registerFrame.setVisible(true);

                // 隐藏登录界面
                LoginFrame.this.setVisible(false);
            }
        });
    }

    /**
     * 主方法，程序入口
     */
    public static void main(String[] args) {
        try {
            // 设置外观样式
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 创建并显示登录窗口
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }
} 