package view;
//登录界面
import entity.User;
import service.UserService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;


public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> userTypeCombo;
    private UserService userService = new UserService();

    public LoginFrame() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("校园活动报名系统 - 登录");
        setSize(450, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // 创建背景面板
        JPanel backgroundPanel = new JPanel() {
            private BufferedImage backgroundImage;
            
            {

                try {
                    File imageFile = new File("img/login_background.png");
                    if (imageFile.exists()) {
                        backgroundImage = javax.imageio.ImageIO.read(imageFile);

                    }
                } catch (Exception e) {
                    System.out.println("加载背景图片失败: " + e.getMessage());
                }
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    // 绘制背景图片
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    // 如果没有图片，使用渐变背景
                    Graphics2D g2d = (Graphics2D) g;
                    GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(135, 206, 250),
                        getWidth(), getHeight(), new Color(70, 130, 180)
                    );
                    g2d.setPaint(gradient);
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        backgroundPanel.setLayout(new BorderLayout());

        // 主面板（半透明）
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setColor(new Color(255, 255, 255, 200)); // 半透明白色背景
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        mainPanel.setOpaque(false);

        // 标题面板
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        JLabel titleLabel = new JLabel("校园活动报名系统", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 120, 215));
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // 表单面板
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 15));
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        // 用户类型
        JLabel typeLabel = new JLabel("用户类型:");
        typeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        formPanel.add(typeLabel);

        userTypeCombo = new JComboBox<>(new String[]{"管理员", "社团", "普通用户"});
        userTypeCombo.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        formPanel.add(userTypeCombo);

        // 用户名
        JLabel userLabel = new JLabel("用户名:");
        userLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        formPanel.add(userLabel);

        usernameField = new JTextField();
        usernameField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        formPanel.add(usernameField);

        // 密码
        JLabel passLabel = new JLabel("密码:");
        passLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        formPanel.add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        formPanel.add(passwordField);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setOpaque(false);

        JButton loginBtn = createStyledButton("登录", new Color(0, 120, 215));
        JButton registerBtn = createStyledButton("注册", new Color(40, 167, 69));

        buttonPanel.add(loginBtn);
        buttonPanel.add(registerBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // 将主面板添加到背景面板
        backgroundPanel.add(mainPanel, BorderLayout.CENTER);
        add(backgroundPanel);

        // 事件处理
        loginBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });

        registerBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new RegisterFrame().setVisible(true);
            }
        });

        // 回车键登录
        getRootPane().setDefaultButton(loginBtn);
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(100, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 悬停效果
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button; 
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String userType = (String) userTypeCombo.getSelectedItem();
    
        // 输入验证
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
    
        User user = userService.login(username, password);
        if (user == null) {
            // 重新获取用户信息以检查具体原因
            User tempUser = userService.getUserByUsername(username);
            if (tempUser != null) {
                if ("禁用".equals(tempUser.getStatus())) {
                    JOptionPane.showMessageDialog(this, "您的账户已被禁用，请联系管理员！", "账户禁用", JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "用户名或密码错误！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "用户名或密码错误！", "错误", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }
    
        // 验证用户类型
        if (!user.getUsertype().equals(userType)) {
            JOptionPane.showMessageDialog(this,
                    "用户类型不匹配！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
    
        dispose();
    
        // 根据用户类型打开相应主界面 - 添加异常处理
        try {
            switch (user.getUsertype()) {
                case "管理员":
                    new AdminMainFrame(user).setVisible(true);
                    break;
                case "社团":
                    new ClubMainFrame(user).setVisible(true);
                    break;
                case "普通用户":
                    new StudentMainFrame(user).setVisible(true);
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();

            new LoginFrame().setVisible(true);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }
}