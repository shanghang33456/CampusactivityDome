package view;
// 管理员主界面
import entity.SignIn;
import entity.User;
import entity.Apply;
import service.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.io.*;

import java.util.Map;

public class AdminMainFrame extends JFrame {
    private User admin;
    private ActivityService activityService = new ActivityService();
    private ApplyService applyService = new ApplyService();
    private SignInService signInService = new SignInService();
    private UserService userService = new UserService();
    private ActivityReviewService reviewService = new ActivityReviewService();

    // 统计信息标签
private JLabel totalActivitiesLabel;
    private JLabel pendingActivitiesLabel;
    private JLabel totalAppliesLabel;
    private JLabel pendingAppliesLabel;
    private JLabel totalUsersLabel;
    private JLabel totalReviewsLabel;

    public AdminMainFrame(User admin) {
        this.admin = admin;
        initializeUI();
        loadStatistics();
    }

    private void initializeUI() {
        setTitle("管理员主界面 - " + admin.getUsername());
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(240, 245, 250));

        // 顶部标题和用户信息面板
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // 中心内容面板 - 使用选项卡
        JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
        tabbedPane.setFont(new Font("微软雅黑", Font.BOLD, 14));

        // 仪表板选项卡
        JPanel dashboardPanel = createDashboardPanel();
        tabbedPane.addTab("仪表板", dashboardPanel);

        // 活动管理选项卡
        JPanel activityPanel = createActivityPanel();
        tabbedPane.addTab("活动管理", activityPanel);

        // 报名管理选项卡
        JPanel applyPanel = createApplyPanel();
        tabbedPane.addTab("报名管理", applyPanel);

        // 签到管理选项卡
        JPanel signInPanel = createSignInPanel();
        tabbedPane.addTab("签到管理", signInPanel);

        // 回顾管理选项卡
        JPanel reviewPanel = createReviewPanel();
        tabbedPane.addTab("回顾管理", reviewPanel);

        // 用户管理选项卡
        JPanel userPanel = createUserPanel();
        tabbedPane.addTab("用户管理", userPanel);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // 底部状态栏
        JPanel statusPanel = createStatusPanel();
        mainPanel.add(statusPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(240, 245, 250));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // 左侧标题和欢迎信息
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(240, 245, 250));

        JLabel titleLabel = new JLabel("校园活动报名系统 - 管理员工作台", JLabel.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 120, 215));
        titlePanel.add(titleLabel);

        JLabel welcomeLabel = new JLabel("欢迎您，" + admin.getUsername() + "！");
        welcomeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        welcomeLabel.setForeground(Color.DARK_GRAY);
        titlePanel.add(welcomeLabel);

        // 右侧用户信息和操作
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setBackground(new Color(240, 245, 250));

        JLabel userInfoLabel = new JLabel("管理员 | 最后登录: " +
                new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date()));
        userInfoLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        userInfoLabel.setForeground(Color.GRAY);
        userPanel.add(userInfoLabel);

        JButton logoutBtn = createStyledButton("退出登录", new Color(220, 53, 69), 100, 30);
        logoutBtn.addActionListener(e -> logout());
        userPanel.add(logoutBtn);

        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(userPanel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createDashboardPanel() {
        JPanel dashboardPanel = new JPanel(new BorderLayout(10, 10));
        dashboardPanel.setBackground(Color.WHITE);
        dashboardPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 统计卡片面板
        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        statsPanel.setBackground(Color.WHITE);

        // 创建统计卡片
        statsPanel.add(createStatCard("总活动数", "0", new Color(0, 123, 255), totalActivitiesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("待审核活动", "0", new Color(255, 193, 7), pendingActivitiesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("总报名数", "0", new Color(40, 167, 69), totalAppliesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("待审核报名", "0", new Color(220, 53, 69), pendingAppliesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("总用户数", "0", new Color(111, 66, 193), totalUsersLabel = new JLabel("0")));
        statsPanel.add(createStatCard("活动回顾", "0", new Color(23, 162, 184), totalReviewsLabel = new JLabel("0")));

        dashboardPanel.add(statsPanel, BorderLayout.CENTER);

        // 快速操作面板
        JPanel quickActionsPanel = createQuickActionsPanel();
        dashboardPanel.add(quickActionsPanel, BorderLayout.SOUTH);

        return dashboardPanel;
    }

    private JPanel createStatCard(String title, String value, Color color, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.white);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // 标题
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        titleLabel.setForeground(Color.DARK_GRAY);

        // 数值
        valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 32));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        // 添加悬停效果
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBackground(new Color(245, 245, 245));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBackground(Color.WHITE);
            }
        });

        return card;
    }

    private JPanel createQuickActionsPanel() {
        JPanel quickPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        quickPanel.setBackground(Color.WHITE);
        quickPanel.setBorder(BorderFactory.createTitledBorder("快速操作"));

        JButton refreshBtn = createStyledButton("刷新统计", new Color(0, 123, 255), 120, 35);
        JButton activityManageBtn = createStyledButton("活动管理", new Color(40, 167, 69), 120, 35);
        JButton applyReviewBtn = createStyledButton("报名审核", new Color(255, 193, 7), 120, 35);
        JButton userManageBtn = createStyledButton("用户管理", new Color(111, 66, 193), 120, 35);
        JButton dataExportBtn = createStyledButton("数据导出", new Color(23, 162, 184), 120, 35);

        refreshBtn.addActionListener(e -> loadStatistics());
        activityManageBtn.addActionListener(e -> new ActivityManageFrame(admin).setVisible(true));
        applyReviewBtn.addActionListener(e -> showApplyReviewDialog());
        userManageBtn.addActionListener(e -> new UserManageFrame(admin).setVisible(true));
        dataExportBtn.addActionListener(e -> exportData());

        quickPanel.add(refreshBtn);
        quickPanel.add(activityManageBtn);
        quickPanel.add(applyReviewBtn);
        quickPanel.add(userManageBtn);
        quickPanel.add(dataExportBtn);

        return quickPanel;
    }

    private JPanel createActivityPanel() {
JPanel activityPanel = new JPanel(new BorderLayout(10, 10));
        activityPanel.setBackground(Color.WHITE);
        activityPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("活动管理功能", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 120, 215));

        JPanel contentPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        contentPanel.setBackground(Color.WHITE);

        // 活动管理功能按钮
        JButton allActivitiesBtn = createFunctionButton("所有活动", new Color(154, 119, 29), "查看和管理所有活动");
        JButton pendingActivitiesBtn = createFunctionButton("待审核活动", new Color(255, 193, 7), "审核社团提交的活动");
        JButton publishActivityBtn = createFunctionButton("发布活动", new Color(40, 167, 69), "发布新的校园活动");
        JButton activityStatsBtn = createFunctionButton("活动统计", new Color(111, 66, 193), "查看活动数据统计");

        allActivitiesBtn.addActionListener(e -> new ActivityManageFrame(admin).setVisible(true));
        pendingActivitiesBtn.addActionListener(e -> showPendingActivities());
        publishActivityBtn.addActionListener(e -> new ActivityPublishFrame(admin).setVisible(true));
        activityStatsBtn.addActionListener(e -> showActivityStatistics());

        contentPanel.add(allActivitiesBtn);
        contentPanel.add(pendingActivitiesBtn);
        contentPanel.add(publishActivityBtn);
        contentPanel.add(activityStatsBtn);

        activityPanel.add(titleLabel, BorderLayout.NORTH);
        activityPanel.add(contentPanel, BorderLayout.CENTER);

        return activityPanel;
    }

    private JPanel createApplyPanel() {
        JPanel applyPanel = new JPanel(new BorderLayout(10, 10));
        applyPanel.setBackground(Color.WHITE);
        applyPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("报名管理功能", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 120, 215));

        JPanel contentPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        contentPanel.setBackground(Color.WHITE);

        // 报名管理功能按钮
        JButton reviewAppliesBtn = createFunctionButton("审核报名", new Color(255, 193, 7), "审核活动报名申请");
        JButton applyStatsBtn = createFunctionButton("报名统计", new Color(0, 123, 255), "查看报名数据统计");
        JButton exportAppliesBtn = createFunctionButton("导出报名", new Color(40, 167, 69), "导出报名数据到Excel");
        JButton batchAuditBtn = createFunctionButton("批量审核", new Color(111, 66, 193), "批量审核报名申请");

        reviewAppliesBtn.addActionListener(e -> showApplyReviewDialog());
        applyStatsBtn.addActionListener(e -> showApplyStatistics());
        exportAppliesBtn.addActionListener(e -> exportAppliesData());
        batchAuditBtn.addActionListener(e -> showBatchAuditDialog());

        contentPanel.add(reviewAppliesBtn);
        contentPanel.add(applyStatsBtn);
        contentPanel.add(exportAppliesBtn);
        contentPanel.add(batchAuditBtn);

        applyPanel.add(titleLabel, BorderLayout.NORTH);
        applyPanel.add(contentPanel, BorderLayout.CENTER);

        return applyPanel;
    }

    private void showAddUserDialog() {
        // 创建添加用户对话框
        JDialog dialog = new JDialog(this, "添加用户", true);
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 表单面板
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createTitledBorder("用户信息"));

        // 用户名
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        userPanel.setBackground(Color.WHITE);
        userPanel.setMaximumSize(new Dimension(350, 35));
        JLabel userLabel = new JLabel("用户名*:");
        userLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        userLabel.setPreferredSize(new Dimension(80, 25));
        JTextField usernameField = new JTextField(20);
        userPanel.add(userLabel);
        userPanel.add(usernameField);
        formPanel.add(userPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 密码
        JPanel passPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        passPanel.setBackground(Color.WHITE);
        passPanel.setMaximumSize(new Dimension(350, 35));
        JLabel passLabel = new JLabel("密码*:");
        passLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        passLabel.setPreferredSize(new Dimension(80, 25));
        JPasswordField passwordField = new JPasswordField(20);
        passPanel.add(passLabel);
        passPanel.add(passwordField);
        formPanel.add(passPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 用户类型
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        typePanel.setBackground(Color.WHITE);
        typePanel.setMaximumSize(new Dimension(350, 35));
        JLabel typeLabel = new JLabel("用户类型*:");
        typeLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        typeLabel.setPreferredSize(new Dimension(80, 25));
        String[] userRoles = {"管理员", "社团", "普通用户"};
        JComboBox<String> typeCombo = new JComboBox<>(userRoles);
        typePanel.add(typeLabel);
        typePanel.add(typeCombo);
        formPanel.add(typePanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 社团名称
        JPanel clubPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        clubPanel.setBackground(Color.WHITE);
        clubPanel.setMaximumSize(new Dimension(350, 35));
        JLabel clubLabel = new JLabel("社团名称:");
        clubLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        clubLabel.setPreferredSize(new Dimension(80, 25));
        JTextField clubField = new JTextField(20);
        clubPanel.add(clubLabel);
        clubPanel.add(clubField);
        formPanel.add(clubPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 联系方式
        JPanel contactPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        contactPanel.setBackground(Color.WHITE);
        contactPanel.setMaximumSize(new Dimension(350, 35));
        JLabel contactLabel = new JLabel("联系方式:");
        contactLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        contactLabel.setPreferredSize(new Dimension(80, 25));
        JTextField contactField = new JTextField(20);
        contactPanel.add(contactLabel);
        contactPanel.add(contactField);
        formPanel.add(contactPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("保存");
        JButton cancelBtn = new JButton("取消");

        saveBtn.addActionListener(e -> {
            // 验证并保存用户
            if (saveNewUser(usernameField.getText(), new String(passwordField.getPassword()),
                    (String) typeCombo.getSelectedItem(), clubField.getText(), contactField.getText())) {
                dialog.dispose();
                loadStatistics(); // 刷新统计信息
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private boolean saveNewUser(String username, String password, String userType, String clubName, String contact) {
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "密码长度不能少于6个字符！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setUsertype(userType);
        user.setClubname("社团".equals(userType) ? clubName : null);
        user.setContact(contact);
        user.setStatus("正常");

        if (userService.registerUser(user)) {
            JOptionPane.showMessageDialog(this, "用户添加成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            return true;
        } else {
            JOptionPane.showMessageDialog(this, "用户添加失败！用户名可能已存在。", "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void showApplyStatistics() {
        // 显示报名统计窗口
        ApplyStatsFrame applyStatsFrame = new ApplyStatsFrame(admin);
        applyStatsFrame.setVisible(true);
    }

    private JPanel createSignInPanel() {
        JPanel signInPanel = new JPanel(new BorderLayout(10, 10));
        signInPanel.setBackground(Color.WHITE);
        signInPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("签到管理功能", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 120, 215));
        JPanel contentPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        contentPanel.setBackground(Color.WHITE);

        // 签到管理功能按钮
        JButton signInManageBtn = createFunctionButton("签到管理", new Color(0, 123, 255), "管理活动签到记录");
        JButton signInStatsBtn = createFunctionButton("签到统计", new Color(40, 167, 69), "查看签到数据统计");
        JButton exportSignInBtn = createFunctionButton("导出签到", new Color(255, 193, 7), "导出签到数据到Excel");
        JButton qrSignInBtn = createFunctionButton("二维码签到", new Color(111, 66, 193), "生成活动签到二维码");

        signInManageBtn.addActionListener(e -> showSignInManageDialog());
        signInStatsBtn.addActionListener(e -> showSignInStatistics());
        exportSignInBtn.addActionListener(e -> exportSignInsData());
        qrSignInBtn.addActionListener(e -> showQRCodeDialog());

        contentPanel.add(signInManageBtn);
        contentPanel.add(signInStatsBtn);
        contentPanel.add(exportSignInBtn);
        contentPanel.add(qrSignInBtn);

        signInPanel.add(titleLabel, BorderLayout.NORTH);
        signInPanel.add(contentPanel, BorderLayout.CENTER);

        return signInPanel;
    }


    private JPanel createReviewPanel() {
        JPanel reviewPanel = new JPanel(new BorderLayout(10, 10));
        reviewPanel.setBackground(Color.WHITE);
        reviewPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("回顾管理功能", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 120, 215));
JPanel contentPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        contentPanel.setBackground(Color.WHITE);

        // 回顾管理功能按钮
        JButton allReviewsBtn = createFunctionButton("所有回顾", new Color(0, 123, 255), "查看所有活动回顾");
        JButton reviewManageBtn = createFunctionButton("回顾管理", new Color(255, 193, 7), "管理活动回顾内容");
        JButton uploadReviewBtn = createFunctionButton("上传回顾", new Color(40, 167, 69), "上传活动回顾");
        JButton reviewStatsBtn = createFunctionButton("回顾统计", new Color(111, 66, 193), "查看回顾数据统计");

        allReviewsBtn.addActionListener(e -> showAllReviews());
        reviewManageBtn.addActionListener(e -> showReviewManageDialog());
        uploadReviewBtn.addActionListener(e -> new ActivityReviewUploadFrame(admin).setVisible(true));
        reviewStatsBtn.addActionListener(e -> showReviewStatistics());
        contentPanel.add(allReviewsBtn);
        contentPanel.add(reviewManageBtn);
        contentPanel.add(uploadReviewBtn);
        contentPanel.add(reviewStatsBtn);

        reviewPanel.add(titleLabel, BorderLayout.NORTH);
        reviewPanel.add(contentPanel, BorderLayout.CENTER);

        return reviewPanel;
    }


    private JPanel createUserPanel() {
        JPanel userPanel = new JPanel(new BorderLayout(10, 10));
        userPanel.setBackground(Color.WHITE);
        userPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("用户管理功能", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 120, 215));

        JPanel contentPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        contentPanel.setBackground(Color.WHITE);

        // 用户管理功能按钮
        JButton allUsersBtn = createFunctionButton("所有用户", new Color(0, 123, 255), "查看和管理所有用户");
        JButton addUserBtn = createFunctionButton("添加用户", new Color(40, 167, 69), "添加新用户");
        JButton userStatsBtn = createFunctionButton("用户统计", new Color(255, 193, 7), "查看用户数据统计");
        JButton roleManageBtn = createFunctionButton("角色管理", new Color(111, 66, 193), "管理用户角色权限");

        allUsersBtn.addActionListener(e -> new UserManageFrame(admin).setVisible(true));
        addUserBtn.addActionListener(e -> showAddUserDialog());
        userStatsBtn.addActionListener(e -> showUserStatistics());
        roleManageBtn.addActionListener(e -> showRoleManageDialog());

        contentPanel.add(allUsersBtn);
        contentPanel.add(addUserBtn);
        contentPanel.add(userStatsBtn);
        contentPanel.add(roleManageBtn);

        userPanel.add(titleLabel, BorderLayout.NORTH);
        userPanel.add(contentPanel, BorderLayout.CENTER);

        return userPanel;
    }

    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(new Color(240, 245, 250));
        statusPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)));

        JLabel statusLabel = new JLabel("就绪 | 系统运行正常 | 最后更新: " +
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statusLabel.setForeground(Color.GRAY);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        statusPanel.add(statusLabel, BorderLayout.WEST);

        return statusPanel;
    }

    private JButton createStyledButton(String text, Color color, int width, int height) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 12));
button.setBackground(color);
        button.setForeground(Color.WHITE);
button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(width, height));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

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

    private JButton createFunctionButton(String text, Color color, String tooltip) {
JButton button = new JButton("<html><center><b>" + text + "</b></center></html>");
        button.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(150, 80));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setToolTipText(tooltip);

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

    private void loadStatistics() {
        // 从Service获取真实数据
        int totalActivities = activityService.getTotalActivityCount();
        int pendingActivities = activityService.getActivityCountByStatus("待审核");
        int totalApplies = applyService.getApplyCountByStatus("已通过") + applyService.getApplyCountByStatus("待审核");
        int pendingApplies = applyService.getApplyCountByStatus("待审核");
        int totalUsers = userService.getTotalUserCount();
        int totalReviews = reviewService.getTotalReviewCount();

        totalActivitiesLabel.setText(String.format("%,d", totalActivities));
        pendingActivitiesLabel.setText(String.format("%,d", pendingActivities));
        totalAppliesLabel.setText(String.format("%,d", totalApplies));
        pendingAppliesLabel.setText(String.format("%,d", pendingApplies));
        totalUsersLabel.setText(String.format("%,d", totalUsers));
        totalReviewsLabel.setText(String.format("%,d", totalReviews));
    }

    private void logout() {
        int result = JOptionPane.showConfirmDialog(this,
                "确定要退出登录吗？", "确认退出",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    private void showApplyReviewDialog() {
        String activityIdStr = JOptionPane.showInputDialog(this,
                "请输入要审核的活动ID：", "报名审核", JOptionPane.QUESTION_MESSAGE);

        if (activityIdStr != null && !activityIdStr.trim().isEmpty()) {
            try {
                int activityId = Integer.parseInt(activityIdStr.trim());
                new ApplyReviewFrame(activityId, admin).setVisible(true);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "活动ID必须是数字！", "输入错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showPendingActivities() {
        // JOptionPane.showMessageDialog(this, "待审核活动功能待实现", "提示", JOptionPane.INFORMATION_MESSAGE);
        new ActivityAuditFrame(admin).setVisible(true);
    }

    private void showActivityStatistics() {
// JOptionPane.showMessageDialog(this, "活动统计功能待实现", "提示", JOptionPane.INFORMATION_MESSAGE);
        new SimpleStatsFrame(admin).setVisible(true);
    }

   

    private void showUserStatistics() {
        // 创建并显示用户统计窗口
        UserStatsFrame userStatsFrame = new UserStatsFrame(admin);
        userStatsFrame.setVisible(true);
    }

    private void showRoleManageDialog() {
        // 创建并显示角色管理窗口
        RoleManageFrame roleManageFrame = new RoleManageFrame(admin);
        roleManageFrame.setVisible(true);
    }

    private void showBatchAuditDialog() {
        // 获取所有待审核的报名记录
        List<Apply> pendingApplies = applyService.getAllApplies().stream()
                .filter(apply -> "待审核".equals(apply.getAuditStatus()))
                .collect(java.util.stream.Collectors.toList());

        if (pendingApplies.isEmpty()) {
            JOptionPane.showMessageDialog(this, "当前没有待审核的报名记录！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 创建批量审核对话框
        JDialog batchAuditDialog = new JDialog(this, "批量审核报名", true);
        batchAuditDialog.setSize(900, 650);
        batchAuditDialog.setLocationRelativeTo(this);
        batchAuditDialog.setLayout(new BorderLayout(10, 10));

        // 顶部标题和说明
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("批量审核报名申请", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 120, 215));

        JLabel infoLabel = new JLabel("请选择要审核的报名记录（共 " + pendingApplies.size() + " 条待审核记录）", JLabel.CENTER);
        infoLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        infoLabel.setForeground(Color.GRAY);

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(infoLabel, BorderLayout.CENTER);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 报名记录列表
        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.setBorder(BorderFactory.createTitledBorder("待审核报名记录"));

        // 创建表格模型
        String[] columnNames = {"选择", "报名ID", "活动名称", "用户名", "学号", "报名时间", "审核状态"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Boolean.class : String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0;
            }
        };

        // 填充数据
        for (Apply apply : pendingApplies) {
            Object[] row = {
                    false,
                    apply.getApplyId(),
                    apply.getActivityName() != null ? apply.getActivityName() : "活动" + apply.getActivityId(),
                    apply.getUsername() != null ? apply.getUsername() : "用户" + apply.getUserId(),
                    apply.getStudentId() != null ? apply.getStudentId() : "",
                    apply.getApplyTime() != null ? new SimpleDateFormat("yyyy-MM-dd HH:mm").format(apply.getApplyTime()) : "",
                    apply.getAuditStatus() != null ? apply.getAuditStatus() : "待审核"
            };
            tableModel.addRow(row);
        }

        JTable applyTable = new JTable(tableModel);
        applyTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        applyTable.setRowHeight(30);
        JScrollPane scrollPane = new JScrollPane(applyTable);
        listPanel.add(scrollPane, BorderLayout.CENTER);

        // 底部操作面板
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JButton selectAllBtn = createStyledButton("全选", new Color(0, 123, 255), 100, 35);
        JButton selectNoneBtn = createStyledButton("全不选", new Color(108, 117, 125), 100, 35);
        JButton batchApproveBtn = createStyledButton("批量通过", new Color(40, 167, 69), 120, 35);
        JButton batchRejectBtn = createStyledButton("批量驳回", new Color(220, 53, 69), 120, 35);
        JButton cancelBtn = createStyledButton("取消", new Color(108, 117, 125), 100, 35);

        selectAllBtn.addActionListener(e -> {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                tableModel.setValueAt(true, i, 0);
            }
        });

        selectNoneBtn.addActionListener(e -> {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                tableModel.setValueAt(false, i, 0);
            }
        });

        batchApproveBtn.addActionListener(e -> {
            performBatchAudit(tableModel, "通过", batchAuditDialog);
        });

        batchRejectBtn.addActionListener(e -> {
            performBatchAudit(tableModel, "驳回", batchAuditDialog);
        });

        cancelBtn.addActionListener(e -> batchAuditDialog.dispose());

        actionPanel.add(selectAllBtn);
        actionPanel.add(selectNoneBtn);
        actionPanel.add(batchApproveBtn);
        actionPanel.add(batchRejectBtn);
        actionPanel.add(cancelBtn);

        // 组装对话框
        batchAuditDialog.add(headerPanel, BorderLayout.NORTH);
        batchAuditDialog.add(listPanel, BorderLayout.CENTER);
        batchAuditDialog.add(actionPanel, BorderLayout.SOUTH);

        batchAuditDialog.setVisible(true);
    }

    private void performBatchAudit(DefaultTableModel tableModel, String status, JDialog dialog) {
        // 获取选中的报名ID
        java.util.List<Integer> selectedIds = new java.util.ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Boolean selected = (Boolean) tableModel.getValueAt(i, 0);
            if (selected != null && selected) {
                int applyId = (int) tableModel.getValueAt(i, 1);
                selectedIds.add(applyId);
            }
        }

        if (selectedIds.isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "请先选择要审核的报名记录！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int[] applyIds = selectedIds.stream().mapToInt(Integer::intValue).toArray();

        // 执行批量审核（这里可以调用ApplyService的批量审核方法）
        String action = "通过".equals(status) ? "通过" : "驳回";
        String opinion = JOptionPane.showInputDialog(dialog,
                "请输入" + action + "意见（可选）:", "审核意见", JOptionPane.PLAIN_MESSAGE);

        if (opinion == null) {
            return; // 用户取消
        }

        if (opinion.trim().isEmpty()) {
            opinion = "批量" + action + "审核";
        }

        int confirm = JOptionPane.showConfirmDialog(dialog,
                "确定要" + action + "选中的" + applyIds.length + "条报名记录吗？",
                "确认批量审核", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            // 这里调用ApplyService的批量审核方法
            boolean success = applyService.batchAuditApplies(applyIds, status, opinion, admin.getUserid());

            if (success) {
                JOptionPane.showMessageDialog(dialog,
                        "批量审核成功！\n成功处理 " + applyIds.length + " 条报名记录。",
                        "批量审核成功", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();

                // 刷新统计信息
                loadStatistics();
            } else {
                JOptionPane.showMessageDialog(dialog,
                        "批量审核失败，请重试！", "批量审核失败",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showSignInStatistics() {
        // 显示签到统计窗口
        new SignInStatsFrame(admin).setVisible(true);
    }

    private void showSignInManageDialog() {
        String activityIdStr = JOptionPane.showInputDialog(this,
                "请输入要管理的活动ID：", "签到管理", JOptionPane.QUESTION_MESSAGE);

        if (activityIdStr != null && !activityIdStr.trim().isEmpty()) {
            try {
                int activityId = Integer.parseInt(activityIdStr.trim());
                // 显示签到管理窗口
                new SignInManageFrame(activityId, admin).setVisible(true);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "活动ID必须是数字！", "输入错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    private void showReviewStatistics() {
        // 创建并显示回顾统计窗口
        new ReviewStatsFrame(admin).setVisible(true);
    }

    private void showReviewManageDialog() {
        // 回顾管理：显示所有回顾，包含操作列
        // 需要先输入活动ID
        String activityIdStr = JOptionPane.showInputDialog(this,
                "请输入要管理的活动ID：", "回顾管理", JOptionPane.QUESTION_MESSAGE);

        if (activityIdStr != null && !activityIdStr.trim().isEmpty()) {
            try {
                int activityId = Integer.parseInt(activityIdStr.trim());
                new ActivityReviewListFrame(activityId, admin).setVisible(true);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "活动ID必须是数字！", "输入错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showAllReviews() {
        // 所有回顾：显示所有回顾，不显示操作列（只读模式）
        ActivityReviewListFrame frame = new ActivityReviewListFrame(admin);
        frame.setTitle("所有活动回顾（只读）");
        frame.setVisible(true);
    }

    // 删除重复的showReviewStatistics()方法定义

    private void showQRCodeDialog() {
        // 显示二维码签到对话框
        JOptionPane.showMessageDialog(this, "二维码签到功能正在开发中...", "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    private void exportData() {
        // 创建导出选项对话框
        String[] options = {"活动数据", "报名数据", "签到数据", "用户数据", "统计报表", "取消"};
        int choice = JOptionPane.showOptionDialog(this,
                "请选择要导出的数据类型：",
                "数据导出选项",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);

        switch (choice) {
            case 0:
                exportActivitiesData();
                break;
            case 1:
                exportAppliesData();
                break;
            case 2:
                exportSignInsData();
                break;
            case 3:
                exportUsersData();
                break;
            case 4:
                exportStatisticsReport();
                break;
            default:
                // 取消操作
                break;
        }
    }

    private void exportActivitiesData() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出活动数据");
        fileChooser.setSelectedFile(new File("活动数据_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".csv"));

        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".csv");
            }

            @Override
            public String getDescription() {
                return "CSV文件 (*.csv)";
            }
        });

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".csv")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".csv");
            }

            if (fileToSave.exists()) {
                int result = JOptionPane.showConfirmDialog(this,
                        "文件已存在，是否覆盖？", "确认覆盖",
                        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (result != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            final File finalFileToSave = fileToSave;
            showExportProgress("活动数据", () -> exportActivitiesToCSV(finalFileToSave));
        }
    }
private void exportUsersData() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出用户数据");
fileChooser.setSelectedFile(new File("用户数据_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".csv"));

        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".csv");
            }

            @Override
            public String getDescription() {
                return "CSV文件 (*.csv)";
            }
        });

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".csv")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".csv");
            }

            if (fileToSave.exists()) {
                int result = JOptionPane.showConfirmDialog(this,
                        "文件已存在，是否覆盖？", "确认覆盖",
                        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (result != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            final File finalFileToSave = fileToSave;
            showExportProgress("用户数据", () -> exportUsersToCSV(finalFileToSave));
        }
    }
private void exportStatisticsReport() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出统计报表");
        fileChooser.setSelectedFile(new File("系统统计报表_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".txt"));

        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".txt");
            }

            @Override
            public String getDescription() {
                return "文本文件 (*.txt)";
            }
        });

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".txt")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".txt");
            }

            if (fileToSave.exists()) {
                int result = JOptionPane.showConfirmDialog(this,
                        "文件已存在，是否覆盖？", "确认覆盖",
                        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (result != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            final File finalFileToSave = fileToSave;
            showExportProgress("统计报表", () -> exportStatisticsToText(finalFileToSave));
}
    }

    private void exportAppliesData() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出报名数据");
        fileChooser.setSelectedFile(new File("报名数据_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".csv"));

        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".csv");
            }

            @Override
            public String getDescription() {
                return "CSV文件 (*.csv)";
            }
        });

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".csv")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".csv");
            }

            if (fileToSave.exists()) {
                int result = JOptionPane.showConfirmDialog(this,
                        "文件已存在，是否覆盖？", "确认覆盖",
                        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (result != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            final File finalFileToSave = fileToSave;
            showExportProgress("报名数据", () -> exportAppliesToCSV(finalFileToSave));
        }
    }

    private void exportSignInsData() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出签到数据");
        fileChooser.setSelectedFile(new File("签到数据_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".csv"));

        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".csv");
            }

            @Override
            public String getDescription() {
                return "CSV文件 (*.csv)";
            }
        });

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".csv")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".csv");
            }

            if (fileToSave.exists()) {
                int result = JOptionPane.showConfirmDialog(this,
                        "文件已存在，是否覆盖？", "确认覆盖",
                        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (result != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            final File finalFileToSave = fileToSave;
            showExportProgress("签到数据", () -> exportSignInsToCSV(finalFileToSave));
        }
    }


    private boolean exportAppliesToCSV(File file) {
        try (java.io.PrintWriter writer = new java.io.PrintWriter(
                new java.io.OutputStreamWriter(new java.io.FileOutputStream(file), "UTF-8"))) {

            // 写入CSV头部
            writer.println("报名ID,活动ID,活动名称,用户ID,用户名,学号,学生姓名,电话,邮箱,附加信息,报名时间,审核状态,审核时间,审核意见,审核人ID,社团名称,活动时间,活动地点");

            // 获取所有报名数据
            List<Apply> applies = applyService.getAllApplies();

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (Apply apply : applies) {
                writer.printf("%d,%d,%s,%d,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%d,%s,%s,%s%n",
                        apply.getApplyId(),
                        apply.getActivityId(),
                        escapeCSV(apply.getActivityName() != null ? apply.getActivityName() : ""),
                        apply.getUserId(),
                        escapeCSV(apply.getUsername() != null ? apply.getUsername() : ""),
                        escapeCSV(apply.getStudentId() != null ? apply.getStudentId() : ""),
                        escapeCSV(apply.getStudentName() != null ? apply.getStudentName() : ""),
                        escapeCSV(apply.getPhone() != null ? apply.getPhone() : ""),
                        escapeCSV(apply.getEmail() != null ? apply.getEmail() : ""),
                        escapeCSV(apply.getAdditionalInfo() != null ? apply.getAdditionalInfo() : ""),
                        apply.getApplyTime() != null ? dateFormat.format(apply.getApplyTime()) : "",
                        escapeCSV(apply.getAuditStatus() != null ? apply.getAuditStatus() : ""),
                        apply.getAuditTime() != null ? dateFormat.format(apply.getAuditTime()) : "",
                        escapeCSV(apply.getAuditOpinion() != null ? apply.getAuditOpinion() : ""),
                        apply.getAuditorId(),
                        escapeCSV(apply.getClubname() != null ? apply.getClubname() : ""),
                        apply.getActivityTime() != null ? dateFormat.format(apply.getActivityTime()) : "",
                        escapeCSV(apply.getLocation() != null ? apply.getLocation() : "")
                );
            }

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean exportSignInsToCSV(File file) {
        try (java.io.PrintWriter writer = new java.io.PrintWriter(
                new java.io.OutputStreamWriter(new java.io.FileOutputStream(file), "UTF-8"))) {

            // 写入CSV头部
            writer.println("签到ID,活动ID,活动名称,用户ID,用户名,签到时间,签到状态,签到方式,签到地点,IP地址,设备信息,操作人ID,创建时间,社团名称,活动时间,活动地点");

            // 获取所有签到数据
            List<SignIn> signIns = signInService.getAllSignIns();

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (SignIn signIn : signIns) {
                writer.printf("%d,%d,%s,%d,%s,%s,%s,%s,%s,%s,%s,%d,%s,%s,%s,%s%n",
                        signIn.getSignId(),
                        signIn.getActivityId(),
                        escapeCSV(signIn.getActivityName() != null ? signIn.getActivityName() : ""),
                        signIn.getUserId(),
                        escapeCSV(signIn.getUsername() != null ? signIn.getUsername() : ""),
                        signIn.getSignTime() != null ? dateFormat.format(signIn.getSignTime()) : "",
                        escapeCSV(signIn.getSignStatus() != null ? signIn.getSignStatus() : ""),
                        escapeCSV(signIn.getSignMethod() != null ? signIn.getSignMethod() : ""),
                        escapeCSV(signIn.getSignLocation() != null ? signIn.getSignLocation() : ""),
                        escapeCSV(signIn.getSignIp() != null ? signIn.getSignIp() : ""),
                        escapeCSV(signIn.getDeviceInfo() != null ? signIn.getDeviceInfo() : ""),
                        signIn.getOperatorId(),
                        signIn.getCreateTime() != null ? dateFormat.format(signIn.getCreateTime()) : "",
                        escapeCSV(signIn.getClubname() != null ? signIn.getClubname() : ""),
                        signIn.getActivityTime() != null ? dateFormat.format(signIn.getActivityTime()) : "",
                        escapeCSV(signIn.getLocation() != null ? signIn.getLocation() : "")
                );
            }

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void showExportProgress(String dataType, Runnable exportTask) {
        JDialog progressDialog = new JDialog(this, "正在导出数据", true);
        JPanel progressPanel = new JPanel(new BorderLayout());
        JLabel progressLabel = new JLabel("正在获取" + dataType + "...", JLabel.CENTER);
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);

        progressPanel.add(progressLabel, BorderLayout.NORTH);
        progressPanel.add(progressBar, BorderLayout.CENTER);
        progressPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        progressDialog.add(progressPanel);
        progressDialog.setSize(300, 120);
        progressDialog.setLocationRelativeTo(this);

        final AdminMainFrame finalThis = this;
        final JDialog finalProgressDialog = progressDialog;

        new Thread(() -> {
            try {
                SwingUtilities.invokeLater(() -> finalProgressDialog.setVisible(true));

                // 执行导出任务
                final boolean[] success = {false};
                try {
                    exportTask.run();
                    success[0] = true;
                } catch (Exception e) {
                    throw e;
                }

                SwingUtilities.invokeLater(() -> {
                    finalProgressDialog.dispose();
                    if (success[0]) {
                        JOptionPane.showMessageDialog(finalThis,
                                dataType + "导出成功！", "导出成功",
                                JOptionPane.INFORMATION_MESSAGE);
                    }
                });

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    finalProgressDialog.dispose();
                    JOptionPane.showMessageDialog(finalThis,
                            dataType + "导出失败：" + ex.getMessage(),
                            "导出错误", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    private boolean exportActivitiesToCSV(File file) {
        try (java.io.PrintWriter writer = new java.io.PrintWriter(
                new java.io.OutputStreamWriter(new java.io.FileOutputStream(file), "UTF-8"))) {
            
            // 写入CSV头部
            writer.println("活动ID,活动名称,活动时间,活动地点,发布者,状态,报名人数,签到人数");
            
            // 获取所有活动数据
            List<entity.Activity> activities = activityService.getAllActivities();
            
            for (entity.Activity activity : activities) {
                writer.printf("%d,%s,%s,%s,%s,%s,%d,%d%n",
                    activity.getActivityId(),
                    escapeCSV(activity.getActivityName()),
                    activity.getActivityTime() != null ? 
                        new SimpleDateFormat("yyyy-MM-dd HH:mm").format(activity.getActivityTime()) : "",
                    escapeCSV(activity.getLocation() != null ? activity.getLocation() : ""),
                    escapeCSV(activity.getPublisherName() != null ? activity.getPublisherName() : ""),
                    escapeCSV(activity.getStatus() != null ? activity.getStatus() : ""),
                    applyService.getActivityApplyCount(activity.getActivityId()),
                    signInService.getActivitySignInCount(activity.getActivityId())
                );
            }
            
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean exportUsersToCSV(File file) {
        try (java.io.PrintWriter writer = new java.io.PrintWriter(
                new java.io.OutputStreamWriter(new java.io.FileOutputStream(file), "UTF-8"))) {

            // 写入CSV头部
            writer.println("用户ID,用户名,姓名,角色,邮箱,电话,注册时间,状态");

            // 获取所有用户数据
            List<User> users = userService.getAllUsers();

            for (User user : users) {
                writer.printf("%d,%s,%s,%s,%s,%s,%s,%s%n",
                        user.getUserid(),
                        escapeCSV(user.getUsername()),
                        escapeCSV(user.getUsername()), // 使用用户名代替姓名
                        escapeCSV(user.getUsertype() != null ? user.getUsertype() : ""), // 使用用户类型代替角色
                        escapeCSV(user.getContact() != null ? user.getContact() : ""), // 使用联系方式代替邮箱
                        escapeCSV(user.getContact() != null ? user.getContact() : ""), // 使用联系方式代替电话
                        user.getCreateTime() != null ?
                                new SimpleDateFormat("yyyy-MM-dd HH:mm").format(user.getCreateTime()) : "",
                        escapeCSV(user.getStatus() != null ? user.getStatus() : "")
                );
            }

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean exportStatisticsToText(File file) {
        try (java.io.PrintWriter writer = new java.io.PrintWriter(
                new java.io.OutputStreamWriter(new java.io.FileOutputStream(file), "UTF-8"))) {

            // 写入报表头部
            writer.println("校园活动报名系统 - 统计报表");
            writer.println("生成时间：" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
            writer.println("生成用户：" + admin.getUsername());
            writer.println("==========================================");
            writer.println();

            // 获取统计数据
            int totalActivities = activityService.getTotalActivityCount();
            int pendingActivities = activityService.getActivityCountByStatus("待审核");
            int totalApplies = applyService.getTotalApplyCount();
            int pendingApplies = applyService.getApplyCountByStatus("待审核");
            int totalUsers = userService.getTotalUserCount();
            int totalReviews = reviewService.getTotalReviewCount();
            int totalSignIns = signInService.getTotalSignInCount();

            // 写入统计信息
            writer.println("系统总体统计：");
            writer.println("总活动数：" + totalActivities);
            writer.println("待审核活动：" + pendingActivities);
            writer.println("总报名数：" + totalApplies);
            writer.println("待审核报名：" + pendingApplies);
            writer.println("总用户数：" + totalUsers);
            writer.println("活动回顾数：" + totalReviews);
            writer.println("总签到数：" + totalSignIns);
            writer.println();

            // 活动统计
            writer.println("活动统计：");
            Map<String, Integer> activityStats = activityService.getActivityStatusStatistics();
            for (Map.Entry<String, Integer> entry : activityStats.entrySet()) {
                writer.println(entry.getKey() + "：" + entry.getValue());
            }
            writer.println();

            // 用户统计
            writer.println("用户统计：");
            Map<String, Integer> userStats = userService.getUserTypeStatistics();
            for (Map.Entry<String, Integer> entry : userStats.entrySet()) {
                writer.println(entry.getKey() + "：" + entry.getValue());
            }

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private String escapeCSV(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}