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

/**
 * 注册界面
 */
public class RegisterFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField emailField;
    private JTextField phoneField;
    private JButton registerButton;
    private JButton cancelButton;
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
    public RegisterFrame() {
        userController = new UserController();
        initComponents();
        setTitle("云盘系统 - 注册");
        setSize(450, 580);  // 调整窗口高度
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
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
        titlePanel.setBounds(20, 20, 410, 40);
        titlePanel.setBackground(Color.WHITE);
        JLabel titleLabel = new JLabel("用户注册");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setForeground(new Color(50, 50, 50));
        titlePanel.add(titleLabel);
        
        // 创建圆角边框
        Border roundedBorder = new LineBorder(BORDER_COLOR, 1, true);
        EmptyBorder margin = new EmptyBorder(10, 10, 10, 10);
        
        // 设置各个标签和输入框的位置和大小
        // 用户名
        JLabel usernameLabel = createLabelWithFont("用户名");
        usernameLabel.setBounds(50, 70, 350, 25);
        
        usernameField = new JTextField();
        usernameField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        usernameField.setBorder(BorderFactory.createCompoundBorder(roundedBorder, margin));
        usernameField.setBounds(50, 95, 350, 40);
        
        // 密码
        JLabel passwordLabel = createLabelWithFont("密码");
        passwordLabel.setBounds(50, 145, 350, 25);
        
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(roundedBorder, margin));
        passwordField.setBounds(50, 170, 350, 40);
        
        // 确认密码
        JLabel confirmPasswordLabel = createLabelWithFont("确认密码");
        confirmPasswordLabel.setBounds(50, 220, 350, 25);
        
        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        confirmPasswordField.setBorder(BorderFactory.createCompoundBorder(roundedBorder, margin));
        confirmPasswordField.setBounds(50, 245, 350, 40);
        
        // 邮箱
        JLabel emailLabel = createLabelWithFont("邮箱");
        emailLabel.setBounds(50, 295, 350, 25);
        
        emailField = new JTextField();
        emailField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        emailField.setBorder(BorderFactory.createCompoundBorder(roundedBorder, margin));
        emailField.setBounds(50, 320, 350, 40);
        
        // 手机号
        JLabel phoneLabel = createLabelWithFont("手机号");
        phoneLabel.setBounds(50, 370, 350, 25);
        
        phoneField = new JTextField();
        phoneField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        phoneField.setBorder(BorderFactory.createCompoundBorder(roundedBorder, margin));
        phoneField.setBounds(50, 395, 350, 40);
        
        // 添加焦点监听器
        addFocusListener(usernameField);
        addFocusListener(passwordField);
        addFocusListener(confirmPasswordField);
        addFocusListener(emailField);
        addFocusListener(phoneField);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBounds(50, 455, 350, 50);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 5));
        buttonPanel.setBackground(Color.WHITE);
        
        // 美化注册按钮
        registerButton = new JButton("注册") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // 设置按钮背景色
                if (getModel().isPressed()) {
                    // 按下状态颜色
                    g2.setColor(BUTTON_PRESSED_COLOR);
                } else if (getModel().isRollover()) {
                    // 悬停状态颜色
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
        registerButton.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        registerButton.setForeground(BUTTON_TEXT_COLOR);
        registerButton.setContentAreaFilled(false);
        registerButton.setFocusPainted(false);
        registerButton.setBorderPainted(false);
        registerButton.setOpaque(false);
        registerButton.setPreferredSize(new Dimension(120, 40));
        
        // 美化取消按钮
        cancelButton = new JButton("取消") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // 设置按钮背景色 - 取消按钮使用白色背景
                g2.setColor(Color.WHITE);
                
                // 绘制圆角矩形
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 8, 8));
                
                // 绘制边框 - 边框颜色根据状态变化
                if (getModel().isPressed()) {
                    g2.setColor(BUTTON_PRESSED_COLOR);
                } else if (getModel().isRollover()) {
                    g2.setColor(BUTTON_HOVER_COLOR);
                } else {
                    g2.setColor(BUTTON_COLOR);
                }
                // 使用普通的线条设置，避免使用BasicStroke
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth()-1, getHeight()-1, 8, 8));
                
                g2.dispose();
                super.paintComponent(g);
            }
        };
        cancelButton.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        cancelButton.setForeground(BUTTON_COLOR);
        cancelButton.setContentAreaFilled(false);
        cancelButton.setFocusPainted(false);
        cancelButton.setBorderPainted(false);
        cancelButton.setOpaque(false);
        cancelButton.setPreferredSize(new Dimension(120, 40));
        
        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);
        
        // 添加所有组件到主面板
        mainPanel.add(titlePanel);
        
        mainPanel.add(usernameLabel);
        mainPanel.add(usernameField);
        
        mainPanel.add(passwordLabel);
        mainPanel.add(passwordField);
        
        mainPanel.add(confirmPasswordLabel);
        mainPanel.add(confirmPasswordField);
        
        mainPanel.add(emailLabel);
        mainPanel.add(emailField);
        
        mainPanel.add(phoneLabel);
        mainPanel.add(phoneField);
        
        mainPanel.add(buttonPanel);
        
        // 设置内容面板
        setContentPane(mainPanel);
        
        // 添加事件监听器
        addEventListeners();
    }
    
    /**
     * 创建带字体的标签
     */
    private JLabel createLabelWithFont(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        return label;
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
        // 注册按钮事件
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText();
                String password = new String(passwordField.getPassword());
                String confirmPassword = new String(confirmPasswordField.getPassword());
                String email = emailField.getText();
                String phone = phoneField.getText();
                
                // 验证输入
                if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                    MessageUtil.showErrorMessage(
                            RegisterFrame.this,
                            "用户名和密码不能为空",
                            "注册失败"
                    );
                    return;
                }
                
                if (!password.equals(confirmPassword)) {
                    MessageUtil.showErrorMessage(
                            RegisterFrame.this,
                            "两次输入的密码不一致",
                            "注册失败"
                    );
                    return;
                }
                
                // 进行注册
                User newUser = userController.register(username, password, email, phone);
                if (newUser != null) {
                    MessageUtil.showInfoMessage(
                            RegisterFrame.this,
                            "注册成功",
                            "提示"
                    );
                    
                    // 打开登录界面
                    LoginFrame loginFrame = new LoginFrame();
                    loginFrame.setVisible(true);
                    
                    // 关闭注册界面
                    RegisterFrame.this.dispose();
                } else {
                    MessageUtil.showErrorMessage(
                            RegisterFrame.this,
                            "注册失败，用户名可能已存在",
                            "注册失败"
                    );
                }
            }
        });
        
        // 取消按钮事件
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 打开登录界面
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
                
                // 关闭注册界面
                RegisterFrame.this.dispose();
            }
        });
    }
}