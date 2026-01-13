package view;
//用户注册界面
import entity.User;
import service.UserService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

import static javax.swing.SwingUtilities.getRootPane;

public class RegisterFrame extends JFrame {
    private UserService userService = new UserService();

    // 表单组件
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField contactField;
    private JTextField clubField;
    private JComboBox<String> userTypeCombo;
    private JButton registerButton;

    // 验证状态标签
    private JLabel usernameStatusLabel;
    private JLabel passwordStatusLabel;
    private JLabel confirmStatusLabel;
    private JLabel contactStatusLabel;
    private JLabel clubStatusLabel;

    // 新增：社团面板引用
    private JPanel clubPanel;
    // 界面颜色定义 - 优化色彩方案
    private final Color PRIMARY_COLOR = new Color(74, 107, 255); // 更现代的蓝色
    private final Color SUCCESS_COLOR = new Color(34, 197, 94);  // 更亮的绿色
    private final Color WARNING_COLOR = new Color(255, 159, 28); // 更温暖的橙色
    private final Color ERROR_COLOR = new Color(239, 68, 68);    // 更鲜艳的红色
    private final Color SECONDARY_COLOR = new Color(107, 114, 128);
    private final Color BACKGROUND_COLOR = new Color(249, 250, 251); // 更浅的背景
    private final Color CARD_COLOR = Color.WHITE;
    private final Color BORDER_COLOR = new Color(229, 231, 235); // 更浅的边框
    private final Color HOVER_COLOR = new Color(243, 244, 246);
    private final Color SHADOW_COLOR = new Color(0, 0, 0, 15);  // 阴影颜色

    public RegisterFrame() {
        initializeUI();
    }



    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 40, 0)); // 增加边距

        // 标题 - 使用更大的字体和更好的间距
        JLabel titleLabel = new JLabel("创建账户", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 32));
        titleLabel.setForeground(PRIMARY_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 副标题 - 增加间距
        JLabel subtitleLabel = new JLabel("填写信息注册新账户", JLabel.CENTER);
        subtitleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        subtitleLabel.setForeground(SECONDARY_COLOR);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        topPanel.add(titleLabel);
        topPanel.add(Box.createRigidArea(new Dimension(0, 15))); // 增加间距
        topPanel.add(subtitleLabel);

        return topPanel;
    }

    private JPanel createContentPanel() {
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(BACKGROUND_COLOR);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60)); // 增加边距确保内容完全显示

// 顶部区域
        JPanel topPanel = createTopPanel();
        contentPanel.add(topPanel, BorderLayout.NORTH);

        // 注册表单区域
        JPanel formPanel = createFormPanel();
        contentPanel.add(formPanel, BorderLayout.CENTER);

        // 底部链接区域
        JPanel bottomPanel = createBottomPanel();
        contentPanel.add(bottomPanel, BorderLayout.SOUTH);

        return contentPanel;
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);

        // 表单卡片 - 优化尺寸和间距
        JPanel cardPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // 绘制阴影 - 增强阴影效果
                g2.setColor(SHADOW_COLOR);
                g2.fillRoundRect(3, 3, getWidth() - 3, getHeight() - 3, 15, 15);

                // 绘制卡片背景
                g2.setColor(CARD_COLOR);
                g2.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 3, 12, 12);

                // 添加边框
                g2.setColor(BORDER_COLOR);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 3, getHeight() - 3, 12, 12);

                g2.dispose();
            }
        };
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40)); // 增加内边距
        cardPanel.setMaximumSize(new Dimension(480, Integer.MAX_VALUE)); // 限制最大宽度

        // 用户类型选择 - 增加间距
        cardPanel.add(createLabel("用户类型 *"));
        cardPanel.add(Box.createRigidArea(new Dimension(0, 15))); // 增加间距
        userTypeCombo = createComboBox(new String[]{"普通用户", "社团"});
        userTypeCombo.addActionListener(e -> toggleClubField());
        cardPanel.add(userTypeCombo);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 30))); // 增加间距

        // 用户名输入
        cardPanel.add(createLabel("用户名 *"));
        cardPanel.add(Box.createRigidArea(new Dimension(0, 15))); // 增加间距
        usernameField = createTextField();
        usernameField.getDocument().addDocumentListener(new SimpleDocumentListener(() -> validateUsername()));
        cardPanel.add(usernameField);
        usernameStatusLabel = createStatusLabel();
        cardPanel.add(usernameStatusLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 25))); // 增加间距

        // 密码输入
        cardPanel.add(createLabel("密码 *"));
        cardPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        passwordField = createPasswordField();
        passwordField.getDocument().addDocumentListener(new SimpleDocumentListener(() -> validatePassword()));
        cardPanel.add(passwordField);
        passwordStatusLabel = createStatusLabel();
        cardPanel.add(passwordStatusLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // 确认密码
        cardPanel.add(createLabel("确认密码 *"));
        cardPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        confirmPasswordField = createPasswordField();
        confirmPasswordField.getDocument().addDocumentListener(new SimpleDocumentListener(() -> validateConfirmPassword()));
        cardPanel.add(confirmPasswordField);
        confirmStatusLabel = createStatusLabel();
        cardPanel.add(confirmStatusLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // 联系方式 - 确保不会被挡住
        cardPanel.add(createLabel("联系方式"));
        cardPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        contactField = createTextField();
        contactField.getDocument().addDocumentListener(new SimpleDocumentListener(() -> validateContact()));
        cardPanel.add(contactField);
        contactStatusLabel = createStatusLabel();
        cardPanel.add(contactStatusLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // 社团名称（初始隐藏）
        clubPanel = new JPanel();
        clubPanel.setLayout(new BoxLayout(clubPanel, BoxLayout.Y_AXIS));
        clubPanel.setOpaque(false);
        clubPanel.add(createLabel("社团名称 *"));
        clubPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        clubField = createTextField();
        clubField.getDocument().addDocumentListener(new SimpleDocumentListener(() -> validateClubName()));
        clubPanel.add(clubField);
        clubStatusLabel = createStatusLabel();
        clubPanel.add(clubStatusLabel);
        clubPanel.setVisible(false);
        cardPanel.add(clubPanel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 35))); // 增加间距

// 注册按钮
        registerButton = createRegisterButton();
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(registerButton);

        cardPanel.add(Box.createRigidArea(new Dimension(0, 30))); // 增加间距

        // 登录链接
        JPanel loginPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        loginPanel.setOpaque(false);

        JLabel loginLabel = new JLabel("已有账户？");
        loginLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        loginLabel.setForeground(SECONDARY_COLOR);

        JLabel loginLink = new JLabel("立即登录");
        loginLink.setFont(new Font("微软雅黑", Font.BOLD, 14));
        loginLink.setForeground(PRIMARY_COLOR);
        loginLink.setCursor(new Cursor(Cursor.HAND_CURSOR));

        loginLink.addMouseListener(new MouseAdapter() {
            @Override
public void mouseClicked(MouseEvent e) {
                new LoginFrame().setVisible(true);
                dispose();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                loginLink.setForeground(PRIMARY_COLOR.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                loginLink.setForeground(PRIMARY_COLOR);
            }
        });

        loginPanel.add(loginLabel);
        loginPanel.add(loginLink);
        cardPanel.add(loginPanel);

        formPanel.add(cardPanel);
        return formPanel;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

        // 添加滚动提示
        JLabel scrollHintLabel = new JLabel("💡 提示：使用 PageUp/PageDown 或 ↑↓ 键进行滚动", JLabel.CENTER);
        scrollHintLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        scrollHintLabel.setForeground(new Color(156, 163, 175));
        scrollHintLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        bottomPanel.add(scrollHintLabel);

        return bottomPanel;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("微软雅黑", Font.BOLD, 16)); // 增加字体大小
        label.setForeground(new Color(55, 65, 81));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        comboBox.setBackground(Color.WHITE);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        comboBox.setMaximumSize(new Dimension(400, 50)); // 增加高度
        comboBox.setFocusable(true);

        // 美化下拉框
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setFont(new Font("微软雅黑", Font.PLAIN, 14));
                setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
                return this;
            }
        });
return comboBox;
    }

    private JTextField createTextField() {
        JTextField textField = new JTextField();
        textField.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        textField.setMaximumSize(new Dimension(400, 50)); // 增加高度
        textField.setBackground(Color.WHITE);

        // 焦点效果
        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                textField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                        BorderFactory.createEmptyBorder(11, 14, 11, 14)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                textField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR, 1),
                        BorderFactory.createEmptyBorder(12, 15, 12, 15)
                ));
            }
        });

        return textField;
    }

    private JPasswordField createPasswordField() {
        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        passwordField.setMaximumSize(new Dimension(400, 50)); // 增加高度
        passwordField.setBackground(Color.WHITE);

        // 焦点效果
        passwordField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                passwordField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                        BorderFactory.createEmptyBorder(11, 14, 11, 14)
                ));
            }
            @Override
            public void focusLost(FocusEvent e) {
                passwordField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR, 1),
                        BorderFactory.createEmptyBorder(12, 15, 12, 15)
                ));
            }
        });

        return passwordField;
    }

    private JLabel createStatusLabel() {
        JLabel label = new JLabel();
        label.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        label.setForeground(SECONDARY_COLOR);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(5, 5, 0, 0));
        return label;
    }

    private JButton createRegisterButton() {
        JButton button = new JButton("注册账户");
        button.setFont(new Font("微软雅黑", Font.BOLD, 16));
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setMaximumSize(new Dimension(400, 55)); // 增加按钮高度
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 悬停效果
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(PRIMARY_COLOR.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(PRIMARY_COLOR);
            }
        });

        button.addActionListener(e -> registerUser());

        return button;
    }




    private void validateUsername() {
        String username = usernameField.getText().trim();
        if (username.isEmpty()) {
            setStatus(usernameStatusLabel, "请输入用户名", ERROR_COLOR);
            return;
        }
        if (username.length() < 3) {
            setStatus(usernameStatusLabel, "用户名至少3个字符", ERROR_COLOR);
            return;
        }
        if (!username.matches("^[a-zA-Z0-9_]+$")) {
            setStatus(usernameStatusLabel, "只能包含字母、数字和下划线", ERROR_COLOR);
            return;
        }
        setStatus(usernameStatusLabel, "用户名格式正确", SUCCESS_COLOR);
    }

    private void validatePassword() {
        String password = new String(passwordField.getPassword()).trim();
        if (password.isEmpty()) {
            setStatus(passwordStatusLabel, "请输入密码", ERROR_COLOR);
            return;
        }
        if (password.length() < 6) {
            setStatus(passwordStatusLabel, "密码至少6个字符", ERROR_COLOR);
            return;
        }
        setStatus(passwordStatusLabel, "密码格式正确", SUCCESS_COLOR);
    }

    private void validateConfirmPassword() {
        String password = new String(passwordField.getPassword()).trim();
        String confirm = new String(confirmPasswordField.getPassword()).trim();
        if (confirm.isEmpty()) {
            setStatus(confirmStatusLabel, "请确认密码", ERROR_COLOR);
            return;
        }
        if (!password.equals(confirm)) {
            setStatus(confirmStatusLabel, "两次输入的密码不一致", ERROR_COLOR);
            return;
        }
        setStatus(confirmStatusLabel, "密码匹配", SUCCESS_COLOR);
    }

    private void validateContact() {
        String contact = contactField.getText().trim();
        if (!contact.isEmpty() && !contact.matches("^1[3-9]\\d{9}$")) {
            setStatus(contactStatusLabel, "请输入正确的手机号码", ERROR_COLOR);
return;
        }
        setStatus(contactStatusLabel, contact.isEmpty() ? "选填" : "联系方式正确", SECONDARY_COLOR);
    }

    private void validateClubName() {
        String selectedType = (String) userTypeCombo.getSelectedItem();
        String clubName = clubField.getText().trim();
        if ("社团".equals(selectedType)) {
            if (clubName.isEmpty()) {
                setStatus(clubStatusLabel, "请输入社团名称", ERROR_COLOR);
                return;
            }
            setStatus(clubStatusLabel, "社团名称正确", SUCCESS_COLOR);
        } else {
            setStatus(clubStatusLabel, "", SECONDARY_COLOR);
        }
    }

    private void setStatus(JLabel label, String text, Color color) {
        label.setText(text);
        label.setForeground(color);
    }

    private void registerUser() {
        // 最终验证
        if (!validateFinalInput()) {
            return;
        }

        // 收集数据
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String userType = (String) userTypeCombo.getSelectedItem();
        String contact = contactField.getText().trim();
        String clubName = "社团".equals(userType) ? clubField.getText().trim() : "";

        // 创建用户对象
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setUsertype(userType); // 修复：改为 setUsertype（小写t）
        user.setContact(contact);
        user.setClubname(clubName);
        user.setStatus("正常"); // 修改：新注册用户直接激活，不需要审核

        // 显示加载状态
        registerButton.setText("注册中...");
        registerButton.setEnabled(false);

        // 在新线程中执行注册
        new Thread(() -> {
            boolean success = userService.register(user);
            SwingUtilities.invokeLater(() -> {
                if (success) {
                    registerSuccess();
                } else {
                    showErrorDialog("注册失败，用户名可能已存在");
                    registerButton.setText("注册账户");
                    registerButton.setEnabled(true);
                }
            });
        }).start();
    }

    private boolean validateFinalInput() {
        // 验证所有必填字段
        if (usernameField.getText().trim().isEmpty()) {
            showErrorDialog("请输入用户名");
            usernameField.requestFocus();
            return false;
        }
        if (new String(passwordField.getPassword()).trim().isEmpty()) {
            showErrorDialog("请输入密码");
            passwordField.requestFocus();
            return false;
        }
        if (new String(confirmPasswordField.getPassword()).trim().isEmpty()) {
            showErrorDialog("请确认密码");
            confirmPasswordField.requestFocus();
            return false;
        }
        if ("社团".equals(userTypeCombo.getSelectedItem()) && clubField.getText().trim().isEmpty()) {
            showErrorDialog("请输入社团名称");
            clubField.requestFocus();
            return false;
        }

        // 验证格式
        if (!usernameField.getText().trim().matches("^[a-zA-Z0-9_]{3,}$")) {
            showErrorDialog("用户名格式不正确（3-20位字母、数字、下划线）");
            usernameField.requestFocus();
            return false;
        }
        if (new String(passwordField.getPassword()).trim().length() < 6) {
            showErrorDialog("密码至少6位");
            passwordField.requestFocus();
            return false;
        }
        if (!new String(passwordField.getPassword()).trim().equals(new String(confirmPasswordField.getPassword()).trim())) {
            showErrorDialog("两次输入的密码不一致");
            confirmPasswordField.requestFocus();
            return false;
        }
        if (!contactField.getText().trim().isEmpty() && !contactField.getText().trim().matches("^1[3-9]\\d{9}$")) {
            showErrorDialog("请输入正确的手机号码");
            contactField.requestFocus();
            return false;
        }

        return true;
    }

    private void registerSuccess() {
        showSuccessDialog("注册成功！欢迎使用校园活动报名系统");
        // 直接关闭注册窗口，返回到原来的登录窗口
        dispose();
    }

    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "错误", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccessDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "成功", JOptionPane.INFORMATION_MESSAGE);
    }

    // 简单的文档监听器
    class SimpleDocumentListener implements javax.swing.event.DocumentListener {
        private Runnable callback;

        public SimpleDocumentListener(Runnable callback) {
            this.callback = callback;
        }

        @Override
        public void insertUpdate(javax.swing.event.DocumentEvent e) {
            callback.run();
        }

        @Override
        public void removeUpdate(javax.swing.event.DocumentEvent e) {
            callback.run();
        }

        @Override
        public void changedUpdate(javax.swing.event.DocumentEvent e) {
            callback.run();
        }
    }

    private JScrollPane scrollPane; // 添加滚动面板引用

    private void initializeUI() {
        setTitle("用户注册 - 校园活动报名系统");
        setSize(600, 600); // 调整窗口高度，为滚动留出空间
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // 创建可滚动的内容面板
        scrollPane = createScrollableContent();
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel);

        // 添加键盘快捷键支持
        setupKeyboardShortcuts();

        // 设置焦点到用户名输入框
        SwingUtilities.invokeLater(() -> usernameField.requestFocusInWindow());
    }

    private void setupKeyboardShortcuts() {
        // 添加键盘监听器
        KeyStroke pageUpKey = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_UP, 0);
        KeyStroke pageDownKey = KeyStroke.getKeyStroke(KeyEvent.VK_PAGE_DOWN, 0);
        KeyStroke upKey = KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0);
        KeyStroke downKey = KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0);
        KeyStroke homeKey = KeyStroke.getKeyStroke(KeyEvent.VK_HOME, 0);
        KeyStroke endKey = KeyStroke.getKeyStroke(KeyEvent.VK_END, 0);

        // 注册键盘动作
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(pageUpKey, "pageUp");
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(pageDownKey, "pageDown");
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(upKey, "scrollUp");
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(downKey, "scrollDown");
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(homeKey, "scrollToTop");
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(endKey, "scrollToBottom");

        getRootPane().getActionMap().put("pageUp", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                scrollPageUp();
            }
        });

        getRootPane().getActionMap().put("pageDown", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                scrollPageDown();
            }
        });

        getRootPane().getActionMap().put("scrollUp", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                scrollUp();
            }
        });

        getRootPane().getActionMap().put("scrollDown", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                scrollDown();
            }
        });

        getRootPane().getActionMap().put("scrollToTop", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                scrollToTop();
            }
        });

        getRootPane().getActionMap().put("scrollToBottom", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                scrollToBottom();
            }
        });
    }

    private void scrollPageUp() {
        JScrollBar verticalBar = scrollPane.getVerticalScrollBar();
        int currentValue = verticalBar.getValue();
        int pageSize = verticalBar.getVisibleAmount();
        verticalBar.setValue(Math.max(0, currentValue - pageSize));
    }

    private void scrollPageDown() {
        JScrollBar verticalBar = scrollPane.getVerticalScrollBar();
        int currentValue = verticalBar.getValue();
        int pageSize = verticalBar.getVisibleAmount();
        int maximum = verticalBar.getMaximum();
        verticalBar.setValue(Math.min(maximum, currentValue + pageSize));
    }

    private void scrollUp() {
        JScrollBar verticalBar = scrollPane.getVerticalScrollBar();
        int currentValue = verticalBar.getValue();
        verticalBar.setValue(Math.max(0, currentValue - 50)); // 每次滚动50像素
    }

    private void scrollDown() {
        JScrollBar verticalBar = scrollPane.getVerticalScrollBar();
        int currentValue = verticalBar.getValue();
        int maximum = verticalBar.getMaximum();
        verticalBar.setValue(Math.min(maximum, currentValue + 50)); // 每次滚动50像素
    }

    private void scrollToTop() {
        scrollPane.getVerticalScrollBar().setValue(0);
    }

    private void scrollToBottom() {
        JScrollBar verticalBar = scrollPane.getVerticalScrollBar();
        verticalBar.setValue(verticalBar.getMaximum());
    }

    private JScrollPane createScrollableContent() {
        // 内容面板
        JPanel contentPanel = createContentPanel();

        // 创建滚动面板
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); // 设置滚动速度
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        // 美化滚动条
        JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
        verticalScrollBar.setPreferredSize(new Dimension(8, 0));
        verticalScrollBar.setBackground(BACKGROUND_COLOR);
        verticalScrollBar.setBorder(BorderFactory.createEmptyBorder());

        // 添加平滑滚动效果
        verticalScrollBar.addAdjustmentListener(e -> {
            // 平滑滚动效果
            if (e.getValueIsAdjusting()) {
                // 用户正在拖动滚动条
            }
        });

        return scrollPane;
    }



    private void toggleClubField() {
        String selectedType = (String) userTypeCombo.getSelectedItem();
        boolean isClub = "社团".equals(selectedType);

        // 直接控制社团面板的可见性
        if (clubPanel != null) {
            clubPanel.setVisible(isClub);
        }

        revalidate();
        repaint();
    }


}