package view;

import entity.Activity;
import entity.ActivityReview;
import entity.Apply;
import entity.User;
import service.ActivityService;
import service.ApplyService;
import service.SignInService;
import service.ActivityReviewService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.io.PrintWriter;
import java.io.FileWriter;

public class ClubMainFrame extends JFrame {
    private User clubUser;
    private ActivityService activityService = new ActivityService();
    private ApplyService applyService = new ApplyService();
    private SignInService signInService = new SignInService();
    private ActivityReviewService reviewService = new ActivityReviewService();

    // 统计信息标签
    private JLabel myActivitiesLabel;
    private JLabel pendingAppliesLabel;
    private JLabel signedCountLabel;
    private JLabel myReviewsLabel;
    private JLabel statusLabel; // 添加statusLabel成员变量
    
    // 添加全选复选框成员变量
    private JCheckBox selectAllCheckBox;

    public ClubMainFrame(User clubUser) {
        this.clubUser = clubUser;
        initializeUI();
        loadStatistics();
    }

    private void initializeUI() {
        setTitle("社团主界面 - " + clubUser.getUsername() + " (" + clubUser.getClubname() + ")");
        setSize(900, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(240, 245, 250));

        // 顶部标题面板
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // 中心内容面板 - 使用选项卡
        JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
        tabbedPane.setFont(new Font("微软雅黑", Font.BOLD, 14));

        // 仪表板选项卡
        JPanel dashboardPanel = createDashboardPanel();
tabbedPane.addTab("工作台", dashboardPanel);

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

        // 左侧标题和社团信息
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(240, 245, 250));

        JLabel titleLabel = new JLabel("社团工作台 - " + clubUser.getClubname(), JLabel.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 120, 215));
        titlePanel.add(titleLabel);

        JLabel welcomeLabel = new JLabel("欢迎您，" + clubUser.getUsername() + "！");
        welcomeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        welcomeLabel.setForeground(Color.DARK_GRAY);
        titlePanel.add(welcomeLabel);

        // 右侧用户信息和操作
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setBackground(new Color(240, 245, 250));

        JLabel userInfoLabel = new JLabel("社团账号 | 登录时间: " +
new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(new java.util.Date()));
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
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        statsPanel.setBackground(Color.WHITE);

        // 创建统计卡片
        statsPanel.add(createStatCard("我的活动", "0", new Color(0, 123, 255), myActivitiesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("待审核报名", "0", new Color(255, 193, 7), pendingAppliesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("已签到人数", "0", new Color(40, 167, 69), signedCountLabel = new JLabel("0")));
        statsPanel.add(createStatCard("我的回顾", "0", new Color(111, 66, 193), myReviewsLabel = new JLabel("0")));

        dashboardPanel.add(statsPanel, BorderLayout.CENTER);

        // 快速操作面板
        JPanel quickPanel = createQuickActionsPanel();
        dashboardPanel.add(quickPanel, BorderLayout.SOUTH);

        return dashboardPanel;
    }
private JPanel createStatCard(String title, String value, Color color, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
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

    // 快速操作面板
    private JPanel createQuickActionsPanel() {
        JPanel quickPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        quickPanel.setBackground(Color.WHITE);
        quickPanel.setBorder(BorderFactory.createTitledBorder("快速操作"));
        quickPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton publishActivityBtn = createStyledButton("发布活动", new Color(40, 167, 69), 120, 35);
        JButton myActivitiesBtn = createStyledButton("我的活动", new Color(0, 123, 255), 120, 35);
        JButton uploadReviewBtn = createStyledButton("上传回顾", new Color(255, 193, 7), 120, 35);
        JButton signInManageBtn = createStyledButton("签到管理", new Color(111, 66, 193), 120, 35);
        JButton refreshBtn = createStyledButton("刷新统计", new Color(108, 117, 125), 120, 35);

        publishActivityBtn.addActionListener(e -> new ActivityPublishFrame(clubUser).setVisible(true));
        myActivitiesBtn.addActionListener(e -> new MyActivitiesFrame(clubUser).setVisible(true));
        uploadReviewBtn.addActionListener(e -> new ActivityReviewUploadFrame(clubUser).setVisible(true));
        signInManageBtn.addActionListener(e -> showSignInManageDialog());
        refreshBtn.addActionListener(e -> loadStatistics());

        quickPanel.add(publishActivityBtn);
        quickPanel.add(myActivitiesBtn);
        quickPanel.add(uploadReviewBtn);
        quickPanel.add(signInManageBtn);
        quickPanel.add(refreshBtn);

        return quickPanel;
    }
    // 活动管理选项卡
    private JPanel createActivityPanel() {
        JPanel activityPanel = new JPanel(new BorderLayout(10, 10));
        activityPanel.setBackground(Color.WHITE);
        activityPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("活动管理", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 120, 215));

        JPanel contentPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 活动管理功能按钮
        JButton publishActivityBtn = createFunctionButton("发布活动", new Color(40, 167, 69), "发布新的社团活动");
        JButton myActivitiesBtn = createFunctionButton("我的活动", new Color(0, 123, 255), "查看我发布的活动");
JButton activityStatsBtn = createFunctionButton("活动统计", new Color(255, 193, 7), "查看活动数据统计");
        JButton pendingActivitiesBtn = createFunctionButton("待审核活动", new Color(111, 66, 193), "查看待审核的活动");

        publishActivityBtn.addActionListener(e -> new ActivityPublishFrame(clubUser).setVisible(true));
        myActivitiesBtn.addActionListener(e -> new MyActivitiesFrame(clubUser).setVisible(true));
        activityStatsBtn.addActionListener(e -> showActivityStatistics());
        pendingActivitiesBtn.addActionListener(e -> showPendingActivities());
contentPanel.add(publishActivityBtn);
        contentPanel.add(myActivitiesBtn);
        contentPanel.add(activityStatsBtn);
        contentPanel.add(pendingActivitiesBtn);

        activityPanel.add(titleLabel, BorderLayout.NORTH);
        activityPanel.add(contentPanel, BorderLayout.CENTER);

        return activityPanel;
    }

    // 报名管理选项卡
    private JPanel createApplyPanel() {
        JPanel applyPanel = new JPanel(new BorderLayout(10, 10));
applyPanel.setBackground(Color.WHITE);
        applyPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("报名管理", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 120, 215));

        JPanel contentPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 报名管理功能按钮
        JButton reviewAppliesBtn = createFunctionButton("审核报名", new Color(0, 123, 255), "审核活动报名申请");
        JButton applyStatsBtn = createFunctionButton("报名统计", new Color(40, 167, 69), "查看报名数据统计");
        JButton exportAppliesBtn = createFunctionButton("导出报名", new Color(255, 193, 7), "导出报名数据到Excel");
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

    // 签到管理选项卡
    private JPanel createSignInPanel() {
        JPanel signInPanel = new JPanel(new BorderLayout(10, 10));
        signInPanel.setBackground(Color.WHITE);
        signInPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("签到管理", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 120, 215));

        JPanel contentPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 签到管理功能按钮
        JButton signInManageBtn = createFunctionButton("签到管理", new Color(0, 123, 255), "管理活动签到记录");
        JButton signInStatsBtn = createFunctionButton("签到统计", new Color(40, 167, 69), "查看签到数据统计");
        JButton exportSignInBtn = createFunctionButton("导出签到", new Color(255, 193, 7), "导出签到数据到Excel");
        JButton qrSignInBtn = createFunctionButton("二维码签到", new Color(111, 66, 193), "生成活动签到二维码");

signInManageBtn.addActionListener(e -> showSignInManageDialog());
        signInStatsBtn.addActionListener(e -> showSignInStatistics());
        exportSignInBtn.addActionListener(e -> exportSignInData());
        qrSignInBtn.addActionListener(e -> showQRCodeDialog());

        contentPanel.add(signInManageBtn);
        contentPanel.add(signInStatsBtn);
        contentPanel.add(exportSignInBtn);
        contentPanel.add(qrSignInBtn);

        
        signInPanel.add(titleLabel, BorderLayout.NORTH);
        signInPanel.add(contentPanel, BorderLayout.CENTER);

        return signInPanel;
    }

    // 显示待审核活动
    private void showPendingActivities() {
// 直接打开待审核活动管理界面
        new PendingActivitiesFrame(clubUser).setVisible(true);
    }


    // 回顾管理选项卡
    private JPanel createReviewPanel() {
        JPanel reviewPanel = new JPanel(new BorderLayout(10, 10));
        reviewPanel.setBackground(Color.WHITE);
        reviewPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("回顾管理", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 120, 215));

        JPanel contentPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
// 回顾管理功能按钮
        JButton uploadReviewBtn = createFunctionButton("上传回顾", new Color(40, 167, 69), "上传活动回顾");
        JButton myReviewsBtn = createFunctionButton("我的回顾", new Color(0, 123, 255), "查看我上传的回顾");
        JButton reviewManageBtn = createFunctionButton("回顾管理", new Color(255, 193, 7), "管理活动回顾内容");
        JButton reviewStatsBtn = createFunctionButton("回顾统计", new Color(111, 66, 193), "查看回顾数据统计");

        uploadReviewBtn.addActionListener(e -> new ActivityReviewUploadFrame(clubUser).setVisible(true));
        myReviewsBtn.addActionListener(e -> showMyReviews());
        reviewManageBtn.addActionListener(e -> showReviewManageDialog());
        reviewStatsBtn.addActionListener(e -> showReviewStatistics());

        contentPanel.add(uploadReviewBtn);
        contentPanel.add(myReviewsBtn);
        contentPanel.add(reviewManageBtn);
        contentPanel.add(reviewStatsBtn);

        reviewPanel.add(titleLabel, BorderLayout.NORTH);
        reviewPanel.add(contentPanel, BorderLayout.CENTER);

        return reviewPanel;
    }

    // 显示回顾统计
    private void showReviewStatistics() {
        // 获取统计信息
        Map<String, Integer> stats = reviewService.getClubReviewStats(clubUser.getUserid());
        
        // 创建统计对话框
        JDialog statsDialog = new JDialog(this, "社团回顾统计", true);
        statsDialog.setSize(400, 300);
        statsDialog.setLocationRelativeTo(this);
        statsDialog.setLayout(new BorderLayout(10, 10));
        
        // 标题面板
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel titleLabel = new JLabel("社团回顾统计信息");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        titlePanel.add(titleLabel);
        
        // 统计信息面板
        JPanel statsPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        statsPanel.setBackground(Color.WHITE);
        
        // 添加统计信息
        addStatRow(statsPanel, "总回顾数:", stats.get("total_reviews"));
        addStatRow(statsPanel, "已发布回顾:", stats.get("published_reviews"));
        addStatRow(statsPanel, "待审核回顾:", stats.get("pending_reviews"));
        addStatRow(statsPanel, "已驳回回顾:", stats.get("rejected_reviews"));
        
        // 操作按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton closeBtn = createStyledButton("关闭", new Color(108, 117, 125), 80, 35);
        closeBtn.addActionListener(e -> statsDialog.dispose());
        buttonPanel.add(closeBtn);
        
        // 添加到对话框
        statsDialog.add(titlePanel, BorderLayout.NORTH);
        statsDialog.add(statsPanel, BorderLayout.CENTER);
        statsDialog.add(buttonPanel, BorderLayout.SOUTH);
        
        statsDialog.setVisible(true);
    }

    // 添加统计行
    private void addStatRow(JPanel panel, String label, int value) {
        JLabel nameLabel = new JLabel(label);
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        
        JLabel valueLabel = new JLabel(String.valueOf(value));
        valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        valueLabel.setForeground(Color.BLUE);
        
        panel.add(nameLabel);
        panel.add(valueLabel);
    }



    // 底部状态栏
    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(new Color(240, 245, 250));
        statusPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)));

        statusLabel = new JLabel("就绪 | 社团工作台 | 最后更新: " +
                new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()));
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statusLabel.setForeground(Color.GRAY);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        statusPanel.add(statusLabel, BorderLayout.WEST);

        return statusPanel;
    }

    // 创建样式化按钮
    private JButton createStyledButton(String text, Color color, int width, int height) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 10));  // 将字体大小从12改为10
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

    // 创建功能按钮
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

    // 加载统计信息
    private void loadStatistics() {
        try {
            // 从Service获取真实数据
            int myActivities = activityService.getMyActivitiesCount(clubUser.getUserid());
            int pendingApplies = applyService.getPendingAppliesCount(clubUser.getUserid());
            int signedCount = signInService.getSignedCountByClub(clubUser.getUserid());
            int myReviews = reviewService.getMyReviewsCount(clubUser.getUserid());
            
            // 更新统计标签
            myActivitiesLabel.setText(String.format("%,d", myActivities));
            pendingAppliesLabel.setText(String.format("%,d", pendingApplies));
            signedCountLabel.setText(String.format("%,d", signedCount));
            myReviewsLabel.setText(String.format("%,d", myReviews));
            
            // 更新状态栏显示最后更新时间
            updateStatusBar();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "加载统计数据失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // 更新状态栏显示最后更新时间
    private void updateStatusBar() {
        String currentTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        statusLabel.setText("就绪 | 最后更新: " + currentTime);
    }

    // 显示报名审核对话框
    private void showApplyReviewDialog() {
        String activityIdStr = JOptionPane.showInputDialog(this,
                "请输入要审核的活动ID：", "报名审核", JOptionPane.QUESTION_MESSAGE);

        if (activityIdStr != null && !activityIdStr.trim().isEmpty()) {
            try {
                int activityId = Integer.parseInt(activityIdStr.trim());
                // 验证社团是否有权限审核该活动
                if (hasActivityPermission(activityId)) {
                    new ApplyReviewFrame(activityId, clubUser).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "您没有权限审核该活动的报名！", "权限不足", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "活动ID必须是数字！", "输入错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // 验证社团是否有权限管理该活动
    private boolean hasActivityPermission(int activityId) {
        // 验证社团是否有权限管理该活动
        // 实际项目中应该查询数据库验证
        Activity activity = activityService.getActivityById(activityId);
        return activity != null && activity.getPublisherId() == clubUser.getUserid();
    }

    // 显示签到管理对话框
    private void showSignInManageDialog() {
        String activityIdStr = JOptionPane.showInputDialog(this,
                "请输入要管理的活动ID：", "签到管理", JOptionPane.QUESTION_MESSAGE);

        if (activityIdStr != null && !activityIdStr.trim().isEmpty()) {
            try {
                int activityId = Integer.parseInt(activityIdStr.trim());
                if (hasActivityPermission(activityId)) {
                    new SignInManageFrame(activityId, clubUser).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "您没有权限管理该活动的签到！", "权限不足", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "活动ID必须是数字！", "输入错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // 显示回顾管理对话框
    private void showReviewManageDialog() {
        String activityIdStr = JOptionPane.showInputDialog(this,
                "请输入要管理的活动ID：", "回顾管理", JOptionPane.QUESTION_MESSAGE);

        if (activityIdStr != null && !activityIdStr.trim().isEmpty()) {
            try {
                int activityId = Integer.parseInt(activityIdStr.trim());
                if (hasActivityPermission(activityId)) {
                    new ActivityReviewListFrame(activityId, clubUser).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "您没有权限管理该活动的回顾！", "权限不足", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "活动ID必须是数字！", "输入错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    // 显示我的回顾
    private void showMyReviews() {
        // 获取当前社团发布的所有活动的回顾
        List<ActivityReview> reviews = reviewService.getReviewsByClubPublisher(clubUser.getUserid());
        
        if (reviews.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "当前没有您社团发布活动的回顾记录！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // 创建我的回顾对话框
        JDialog myReviewsDialog = new JDialog(this, "我的回顾 - " + clubUser.getClubname(), true);
        myReviewsDialog.setSize(800, 600);
        myReviewsDialog.setLocationRelativeTo(this);
        myReviewsDialog.setLayout(new BorderLayout(10, 10));
        
        // 标题面板
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel titleLabel = new JLabel("我的回顾 - 共 " + reviews.size() + " 条记录");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        titlePanel.add(titleLabel);
        
        // 表格面板
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        
        // 创建表格模型
        String[] columnNames = {"回顾ID", "活动名称", "回顾标题", "发布者", "状态", "发布时间"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        
        // 填充数据
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        for (ActivityReview review : reviews) {
            tableModel.addRow(new Object[]{
                review.getReviewId(),
                review.getActivityName(),
                review.getTitle(),
                review.getUsername(),
                review.getStatus(),
                dateFormat.format(review.getCreateTime())
            });
        }
        
        JTable reviewTable = new JTable(tableModel);
        reviewTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        reviewTable.setRowHeight(25);
        reviewTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        reviewTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        reviewTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        reviewTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        reviewTable.getColumnModel().getColumn(4).setPreferredWidth(60);
        reviewTable.getColumnModel().getColumn(5).setPreferredWidth(120);
        
        // 添加双击查看详情事件
        reviewTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = reviewTable.getSelectedRow();
                    if (row >= 0) {
                        int reviewId = (int) reviewTable.getValueAt(row, 0);
                        showReviewDetail(reviewId);
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(reviewTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        // 操作面板
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton viewDetailBtn = createStyledButton("查看详情", new Color(0, 123, 255), 100, 35);
        JButton closeBtn = createStyledButton("关闭", new Color(108, 117, 125), 80, 35);
        
        actionPanel.add(viewDetailBtn);
        actionPanel.add(closeBtn);
        
        // 按钮事件处理
        viewDetailBtn.addActionListener(e -> {
            int row = reviewTable.getSelectedRow();
            if (row >= 0) {
                int reviewId = (int) reviewTable.getValueAt(row, 0);
                showReviewDetail(reviewId);
            } else {
                JOptionPane.showMessageDialog(myReviewsDialog, 
                    "请先选择一条回顾记录！", "提示", JOptionPane.WARNING_MESSAGE);
            }
        });
        
        closeBtn.addActionListener(e -> myReviewsDialog.dispose());
        
        // 添加到对话框
        myReviewsDialog.add(titlePanel, BorderLayout.NORTH);
        myReviewsDialog.add(tablePanel, BorderLayout.CENTER);
        myReviewsDialog.add(actionPanel, BorderLayout.SOUTH);
        
        myReviewsDialog.setVisible(true);
    }
    
    // 显示回顾详情
    private void showReviewDetail(int reviewId) {
        ActivityReview review = reviewService.getReviewById(reviewId);
        if (review != null) {
            // 创建详情对话框
            JDialog detailDialog = new JDialog(this, "回顾详情", true);
            detailDialog.setSize(600, 500);
            detailDialog.setLocationRelativeTo(this);
            detailDialog.setLayout(new BorderLayout(10, 10));
            
            // 标题面板
            JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
            JLabel titleLabel = new JLabel("回顾详情");
            titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
            titlePanel.add(titleLabel);
            
            // 内容面板
            JPanel contentPanel = new JPanel(new GridLayout(0, 2, 10, 10));
            contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            
            // 添加详细信息
            addDetailField(contentPanel, "回顾ID:", String.valueOf(review.getReviewId()));
            addDetailField(contentPanel, "活动名称:", review.getActivityName());
            addDetailField(contentPanel, "回顾标题:", review.getTitle());
            addDetailField(contentPanel, "发布者:", review.getUsername());
            addDetailField(contentPanel, "社团:", review.getClubname());
            addDetailField(contentPanel, "状态:", review.getStatus());
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            addDetailField(contentPanel, "发布时间:", dateFormat.format(review.getCreateTime()));
            
            // 回顾内容
            JPanel contentFieldPanel = new JPanel(new BorderLayout());
            JLabel contentLabel = new JLabel("回顾内容:");
            contentLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
            JTextArea contentArea = new JTextArea(review.getContent());
            contentArea.setEditable(false);
            contentArea.setLineWrap(true);
            contentArea.setWrapStyleWord(true);
            contentArea.setBackground(new Color(240, 240, 240));
            JScrollPane contentScroll = new JScrollPane(contentArea);
            contentScroll.setPreferredSize(new Dimension(400, 100));
            
            contentFieldPanel.add(contentLabel, BorderLayout.NORTH);
            contentFieldPanel.add(contentScroll, BorderLayout.CENTER);
            contentPanel.add(contentFieldPanel);
            
            // 操作面板
            JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            
            JButton closeBtn = createStyledButton("关闭", new Color(108, 117, 125), 80, 35);
            actionPanel.add(closeBtn);
            
            closeBtn.addActionListener(e -> detailDialog.dispose());
            
            // 添加到对话框
            detailDialog.add(titlePanel, BorderLayout.NORTH);
            detailDialog.add(contentPanel, BorderLayout.CENTER);
            detailDialog.add(actionPanel, BorderLayout.SOUTH);
            detailDialog.setVisible(true);
        }
    }
    
    // 添加详情字段辅助方法
    private void addDetailField(JPanel panel, String label, String value) {
        JLabel nameLabel = new JLabel(label);
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        JLabel valueLabel = new JLabel(value != null ? value : "");
        valueLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        
        panel.add(nameLabel);
        panel.add(valueLabel);
    }

    // 显示活动统计
    private void showActivityStatistics() {
        // 创建并显示社团活动统计界面
        new ClubActivityStatsFrame(clubUser).setVisible(true);
    }

    // 显示报名统计
    private void showApplyStatistics() {
        // 创建并显示社团报名统计界面
        new ClubApplyStatsFrame(clubUser).setVisible(true);
    }

    

    // 显示批量审核对话框
    private void showBatchAuditDialog() {
        // 获取当前社团的所有待审核报名
        List<Apply> pendingApplies = applyService.getPendingAppliesByClub(clubUser.getUserid());
        
        if (pendingApplies.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "当前没有待审核的报名记录！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // 创建批量审核对话框
        JDialog batchDialog = new JDialog(this, "批量审核报名", true);
        batchDialog.setSize(600, 500);
        batchDialog.setLocationRelativeTo(this);
        batchDialog.setLayout(new BorderLayout(10, 10));
        
        // 标题面板
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel titleLabel = new JLabel("批量审核报名记录 (" + pendingApplies.size() + " 条待审核)");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        titlePanel.add(titleLabel);
        
        // 表格面板
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        
        // 创建表格模型
        String[] columnNames = {"选择", "报名ID", "活动名称", "学生姓名", "报名时间", "状态"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 0) return Boolean.class;
                return String.class;
            }
            
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0; // 只有选择列可编辑
            }
        };
        
        // 填充数据
        for (Apply apply : pendingApplies) {
            tableModel.addRow(new Object[]{
                false, // 选择框
                apply.getApplyId(),
                apply.getActivityName(),
                apply.getStudentName(),
                new SimpleDateFormat("yyyy-MM-dd HH:mm").format(apply.getApplyTime()),
                apply.getAuditStatus()
            });
        }
        
        JTable applyTable = new JTable(tableModel);
        applyTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        applyTable.setRowHeight(25);
        applyTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        applyTable.getColumnModel().getColumn(1).setPreferredWidth(60);
        applyTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        applyTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        applyTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        applyTable.getColumnModel().getColumn(5).setPreferredWidth(60);
        
        JScrollPane scrollPane = new JScrollPane(applyTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        // 操作面板
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 全选/取消全选 - 使用成员变量
        selectAllCheckBox = new JCheckBox("全选");
        selectAllCheckBox.addActionListener(e -> {
            boolean selectAll = selectAllCheckBox.isSelected();
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                tableModel.setValueAt(selectAll, i, 0);
            }
        });
        
        // 审核意见
        JLabel opinionLabel = new JLabel("审核意见:");
        JTextArea opinionTextArea = new JTextArea(3, 30);
        opinionTextArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        opinionTextArea.setLineWrap(true);
        opinionTextArea.setWrapStyleWord(true);
        JScrollPane opinionScrollPane = new JScrollPane(opinionTextArea);
        
        // 审核操作按钮
        JButton approveBtn = createStyledButton("批量通过", new Color(40, 167, 69), 100, 35);
        JButton rejectBtn = createStyledButton("批量驳回", new Color(220, 53, 69), 100, 35);
        JButton cancelBtn = createStyledButton("取消", new Color(108, 117, 125), 80, 35);
        
        actionPanel.add(selectAllCheckBox);
        actionPanel.add(opinionLabel);
        actionPanel.add(opinionScrollPane);
        actionPanel.add(approveBtn);
        actionPanel.add(rejectBtn);
        actionPanel.add(cancelBtn);
        
        // 按钮事件处理
        approveBtn.addActionListener(e -> performBatchAudit(applyTable, "通过", opinionTextArea.getText().trim(), batchDialog));
        rejectBtn.addActionListener(e -> performBatchAudit(applyTable, "驳回", opinionTextArea.getText().trim(), batchDialog));
        cancelBtn.addActionListener(e -> batchDialog.dispose());
        
        // 添加到对话框
        batchDialog.add(titlePanel, BorderLayout.NORTH);
        batchDialog.add(tablePanel, BorderLayout.CENTER);
        batchDialog.add(actionPanel, BorderLayout.SOUTH);
        
        batchDialog.setVisible(true);
    }
    
    // 执行批量审核
    private void performBatchAudit(JTable applyTable, String status, String opinion, JDialog parentDialog) {
        // 获取选中的报名ID
        DefaultTableModel model = (DefaultTableModel) applyTable.getModel();
List<Integer> selectedIds = new ArrayList<>();
        
        for (int i = 0; i < model.getRowCount(); i++) {
            Boolean selected = (Boolean) model.getValueAt(i, 0);
            if (selected != null && selected) {
                Object idObj = model.getValueAt(i, 1);
                if (idObj instanceof Integer) {
                    selectedIds.add((Integer) idObj);
                }
            }
        }
        
        if (selectedIds.isEmpty()) {
            JOptionPane.showMessageDialog(parentDialog, 
                "请至少选择一条报名记录进行审核！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 转换为数组
        int[] applyIds = new int[selectedIds.size()];
        for (int i = 0; i < selectedIds.size(); i++) {
            applyIds[i] = selectedIds.get(i);
        }
        
        // 确认对话框
        String action = "通过".equals(status) ? "通过" : "驳回";
        final String finalOpinion = opinion.isEmpty() ? "批量" + action + "审核" : opinion;
        
        int confirm = JOptionPane.showConfirmDialog(parentDialog,
            "确定要" + action + "选中的" + applyIds.length + "条报名记录吗？\n\n" +
            "审核意见: " + (finalOpinion.length() > 50 ? finalOpinion.substring(0, 50) + "..." : finalOpinion),
            "确认批量审核", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // 显示进度对话框
            JDialog progressDialog = new JDialog(parentDialog, "批量审核中...", true);
            progressDialog.setSize(400, 150);
            progressDialog.setLocationRelativeTo(parentDialog);
            progressDialog.setLayout(new BorderLayout());
            
            JLabel progressLabel = new JLabel("正在处理 " + applyIds.length + " 条报名记录...", JLabel.CENTER);
            progressLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            
            JProgressBar progressBar = new JProgressBar(0, applyIds.length);
            progressBar.setValue(0);
            progressBar.setStringPainted(true);
            
            JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
            contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            contentPanel.add(progressLabel, BorderLayout.NORTH);
            contentPanel.add(progressBar, BorderLayout.CENTER);
            
            progressDialog.add(contentPanel);
            progressDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
            
            // 在新线程中执行批量审核
            new Thread(() -> {
                ClubMainFrame finalThis = this;
                JDialog finalProgressDialog = progressDialog;
                JDialog finalParentDialog = parentDialog;
                
                try {
                    ApplyService finalApplyService = applyService;
                    int[] finalApplyIds = applyIds;
                    String finalStatus = status;
                    
                    SwingUtilities.invokeLater(() -> finalProgressDialog.setVisible(true));
                    
                    // 执行批量审核
                    boolean success = finalApplyService.batchAuditApplies(finalApplyIds, finalStatus, finalOpinion, clubUser.getUserid());
                    
                    SwingUtilities.invokeLater(() -> {
                        finalProgressDialog.dispose();
                        finalParentDialog.dispose();
                        
                        if (success) {
                            JOptionPane.showMessageDialog(finalThis,
                                "批量审核成功！\n成功处理 " + finalApplyIds.length + " 条报名记录。",
                                "批量审核成功", JOptionPane.INFORMATION_MESSAGE);
                            
                            // 刷新统计信息
                            loadStatistics();
                        } else {
                            JOptionPane.showMessageDialog(finalThis,
                                "批量审核失败，请检查网络连接或联系管理员！", 
                                "批量审核失败", JOptionPane.ERROR_MESSAGE);
                        }
                    });
                    
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        finalProgressDialog.dispose();
                        JOptionPane.showMessageDialog(finalThis,
                            "批量审核过程中发生错误：" + ex.getMessage(),
                            "审核错误", JOptionPane.ERROR_MESSAGE);
                    });
                }
            }).start();
        }
    }

    // 显示二维码对话框。帮我修改

    private void showQRCodeDialog() {
        JOptionPane.showMessageDialog(this, "二维码签到功能待实现", "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    // 导出报名数据
    private void exportAppliesData() {
        // 创建导出选项对话框
        String[] options = {"导出CSV数据", "导出统计报表", "取消"};
        int choice = JOptionPane.showOptionDialog(this,
                "请选择导出类型：",
                "导出选项",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == 0) {
exportCSVData();
        } else if (choice == 1) {
            exportStatisticsReport();
        }
    }

    private void exportCSVData() {
        JFileChooser fileChooser = new JFileChooser();
fileChooser.setDialogTitle("导出社团报名数据");
        fileChooser.setSelectedFile(new java.io.File("社团报名数据_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".csv"));

        // 设置文件过滤器
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(java.io.File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".csv");
            }

            @Override
            public String getDescription() {
                return "CSV文件 (*.csv)";
            }
        });

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            java.io.File fileToSave = fileChooser.getSelectedFile();
            // 确保文件扩展名正确
            if (!fileToSave.getName().toLowerCase().endsWith(".csv")) {
                fileToSave = new java.io.File(fileToSave.getAbsolutePath() + ".csv");
            }

            // 检查文件是否已存在
            if (fileToSave.exists()) {
                int overwrite = JOptionPane.showConfirmDialog(this,
                        "文件已存在，是否覆盖？",
                        "确认覆盖",
                        JOptionPane.YES_NO_OPTION);
                if (overwrite != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            try {
                boolean success = applyService.exportClubAppliesToCSV(fileToSave.getAbsolutePath(), clubUser.getUserid());
if (success) {
                    JOptionPane.showMessageDialog(this,
                            "报名数据导出成功！\n文件位置：" + fileToSave.getAbsolutePath(),
                            "导出成功",
JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "报名数据导出失败，请重试。",
                            "导出失败",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "导出失败：" + e.getMessage(),
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void exportStatisticsReport() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出社团报名统计报表");
        fileChooser.setSelectedFile(new java.io.File("社团报名统计报表_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".txt"));

        // 设置文件过滤器
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(java.io.File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".txt");
            }

            @Override
            public String getDescription() {
                return "文本文件 (*.txt)";
            }
        });

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            java.io.File fileToSave = fileChooser.getSelectedFile();
            // 确保文件扩展名正确
            if (!fileToSave.getName().toLowerCase().endsWith(".txt")) {
                fileToSave = new java.io.File(fileToSave.getAbsolutePath() + ".txt");
            }

            // 检查文件是否已存在
            if (fileToSave.exists()) {
                int overwrite = JOptionPane.showConfirmDialog(this,
                        "文件已存在，是否覆盖？",
                        "确认覆盖",
                        JOptionPane.YES_NO_OPTION);
                if (overwrite != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            try {
// 获取统计数据和热门活动数据
                Map<String, Object> stats = applyService.getClubApplyStatistics(clubUser.getUserid());
                List<Map<String, Object>> popularActivities = applyService.getClubPopularActivities(clubUser.getUserid(), 10);
                List<Map<String, Object>> applyTrend = applyService.getClubApplyTrend(clubUser.getUserid(), 30);

                // 创建报表内容
                java.io.PrintWriter writer = new java.io.PrintWriter(fileToSave, "UTF-8");
                writer.println("=== 社团报名统计报表 ===");
                writer.println("生成时间：" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                writer.println("社团名称：" + clubUser.getClubname());
                writer.println("生成用户：" + clubUser.getUsername());
                writer.println();

                writer.println("=== 统计概览 ===");
                writer.println("总报名数：" + String.format("%,d", (int) stats.get("total")));
                writer.println("今日新增：" + String.format("%,d", (int) stats.get("today")));
                writer.println("待审核：" + String.format("%,d", (int) stats.get("pending")));
                writer.println("已通过：" + String.format("%,d", (int) stats.get("approved")));
                writer.println("已驳回：" + String.format("%,d", (int) stats.get("rejected")));
                writer.println("平均通过率：" + String.format("%.1f%%", (double) stats.get("approvalRate")));
                writer.println();

                writer.println("=== 热门活动（前10名）===");
                if (popularActivities.isEmpty()) {
                    writer.println("暂无热门活动数据");
                } else {
                    for (int i = 0; i < popularActivities.size(); i++) {
                        Map<String, Object> activity = popularActivities.get(i);
                        writer.println(String.format("%d. %s - %d人报名",
                                i + 1,
                                activity.get("activityName"),
                                activity.get("applyCount")));
                    }
                }
                writer.println();

                writer.println("=== 最近30天报名趋势 ===");
                if (applyTrend.isEmpty()) {
                    writer.println("暂无趋势数据");
                } else {
                    for (Map<String, Object> trend : applyTrend) {
                        writer.println(String.format("%s: %d人报名",
                                trend.get("apply_date"),
                                trend.get("count")));
                    }
                }
                writer.println();

                writer.println("=== 报表说明 ===");
writer.println("1. 本报表由校园活动报名系统自动生成");
                writer.println("2. 数据统计截止到报表生成时间");
                writer.println("3. 如需详细数据，请导出CSV格式文件");

                writer.close();

                JOptionPane.showMessageDialog(this,
                        "统计报表导出成功！\n文件位置：" + fileToSave.getAbsolutePath(),
                        "导出成功",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "导出失败：" + e.getMessage(),
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }


    // 导出签到数据
    private void exportSignInData() {
        // 创建导出选项对话框
        String[] options = {"导出CSV数据", "导出统计报表", "取消"};
        int choice = JOptionPane.showOptionDialog(this,
                "请选择导出类型：",
                "导出选项",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);

        if (choice == 0) {
            exportSignInCSVData();
        } else if (choice == 1) {
            exportSignInStatisticsReport();
        }
    }

    private void exportSignInCSVData() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出社团签到数据");
        fileChooser.setSelectedFile(new java.io.File("社团签到数据_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".csv"));

        // 设置文件过滤器
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(java.io.File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".csv");
            }

            @Override
            public String getDescription() {
                return "CSV文件 (*.csv)";
            }
        });

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            java.io.File fileToSave = fileChooser.getSelectedFile();
            // 确保文件扩展名正确
            if (!fileToSave.getName().toLowerCase().endsWith(".csv")) {
                fileToSave = new java.io.File(fileToSave.getAbsolutePath() + ".csv");
            }

            // 检查文件是否已存在
            if (fileToSave.exists()) {
                int overwrite = JOptionPane.showConfirmDialog(this,
                        "文件已存在，是否覆盖？",
                        "确认覆盖",
                        JOptionPane.YES_NO_OPTION);
                if (overwrite != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            try {
                boolean success = signInService.exportClubSignInToCSV(fileToSave.getAbsolutePath(), clubUser.getUserid());
                if (success) {
JOptionPane.showMessageDialog(this,
"签到数据导出成功！\n文件位置：" + fileToSave.getAbsolutePath(),
                            "导出成功",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
"签到数据导出失败，请重试。",
                            "导出失败",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "导出失败：" + e.getMessage(),
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void exportSignInStatisticsReport() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出社团签到统计报表");
        fileChooser.setSelectedFile(new java.io.File("社团签到统计报表_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".txt"));

        // 设置文件过滤器
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(java.io.File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".txt");
            }

            @Override
            public String getDescription() {
                return "文本文件 (*.txt)";
            }
        });

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
java.io.File fileToSave = fileChooser.getSelectedFile();
            // 确保文件扩展名正确
            if (!fileToSave.getName().toLowerCase().endsWith(".txt")) {
                fileToSave = new java.io.File(fileToSave.getAbsolutePath() + ".txt");
            }

            // 检查文件是否已存在
            if (fileToSave.exists()) {
                int overwrite = JOptionPane.showConfirmDialog(this,
                        "文件已存在，是否覆盖？",
                        "确认覆盖",
                        JOptionPane.YES_NO_OPTION);
                if (overwrite != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            try {
                // 获取统计数据用于导出报表
                int totalActivities = activityService.getActivityCountByClub(clubUser.getUserid());
                int totalApplies = applyService.getApplyCountByClub(clubUser.getUserid());
                int totalSignIns = signInService.getSignedCountByClub(clubUser.getUserid());
                int todaySignIns = signInService.getTodaySignedCountByClub(clubUser.getUserid());
                double signInRate = totalApplies > 0 ? (double) totalSignIns / totalApplies * 100 : 0;
                Map<String, Integer> methodStats = signInService.getSignInMethodStatsByClub(clubUser.getUserid());
                List<Map<String, Object>> popularActivities = signInService.getClubPopularActivities(clubUser.getUserid(), 10);
                List<Map<String, Object>> signInTrend = signInService.getClubSignInTrend(clubUser.getUserid(), 30);

                // 创建PrintWriter对象，使用默认编码
                PrintWriter writer = new PrintWriter(new FileWriter(fileToSave));

                // 写入基本统计信息
                writer.println("=== 社团签到统计报表 ===");
                writer.println("生成时间: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                writer.println("社团: " + clubUser.getUsername());
                writer.println();

                writer.println("=== 基本统计 ===");
                writer.println("社团活动总数: " + totalActivities);
                writer.println("总报名人数: " + totalApplies);
                writer.println("总签到次数: " + totalSignIns);
                writer.println("今日签到: " + todaySignIns);
                writer.println(String.format("签到率: %.1f%%", signInRate));
                writer.println();

                writer.println("=== 签到方式统计 ===");
                if (methodStats.isEmpty()) {
                    writer.println("暂无签到方式数据");
                } else {
                    for (Map.Entry<String, Integer> entry : methodStats.entrySet()) {
                        writer.println(entry.getKey() + ": " + entry.getValue() + "人");
                    }
                }
                writer.println();
                writer.println("=== 热门活动（前10名）===");
                if (popularActivities.isEmpty()) {
                    writer.println("暂无热门活动数据");
                } else {
                    for (int i = 0; i < popularActivities.size(); i++) {
                        Map<String, Object> activity = popularActivities.get(i);
                        writer.println(String.format("%d. %s - %d人签到",
                                i + 1,
                                activity.get("activityName"),
                                activity.get("signInCount")));
                    }
                }
                writer.println();

                writer.println("=== 最近30天签到趋势 ===");
                if (signInTrend.isEmpty()) {
                    writer.println("暂无趋势数据");
                } else {
                    for (Map<String, Object> trend : signInTrend) {
                        writer.println(String.format("%s: %d人签到",
                                trend.get("sign_in_date"),
                                trend.get("count")));
                    }
                }
                writer.println();

                writer.println("=== 报表说明 ===");
                writer.println("1. 本报表由校园活动报名系统自动生成");
                writer.println("2. 数据统计截止到报表生成时间");
                writer.println("3. 如需详细数据，请导出CSV格式文件");

                writer.close();

                JOptionPane.showMessageDialog(this,
                        "统计报表导出成功！\n文件位置：" + fileToSave.getAbsolutePath(),
                        "导出成功",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "导出失败：" + e.getMessage(),
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    // 显示签到统计
    private void showSignInStatistics() {
        // 创建签到统计对话框
        JDialog statsDialog = new JDialog(this, "社团签到统计", true);
        statsDialog.setSize(600, 500);
        statsDialog.setLocationRelativeTo(this);
        statsDialog.setLayout(new BorderLayout(10, 10));
        
        // 标题面板
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel titleLabel = new JLabel("社团签到统计概览");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titlePanel.add(titleLabel);
        
        // 内容面板
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 统计信息面板
        JPanel statsPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("基本统计"));
        
        // 获取统计数据
        int totalActivities = activityService.getActivityCountByClub(clubUser.getUserid());
        int totalApplies = applyService.getApplyCountByClub(clubUser.getUserid());
        int totalSignIns = signInService.getSignedCountByClub(clubUser.getUserid());
        int todaySignIns = signInService.getTodaySignedCountByClub(clubUser.getUserid());
        double signInRate = totalApplies > 0 ? (double) totalSignIns / totalApplies * 100 : 0;
        
        // 创建统计标签
        JLabel activitiesLabel = createStatLabel("社团活动总数: " + totalActivities);
        JLabel appliesLabel = createStatLabel("总报名人数: " + totalApplies);
        JLabel signInsLabel = createStatLabel("总签到次数: " + totalSignIns);
        JLabel todayLabel = createStatLabel("今日签到: " + todaySignIns);
        JLabel rateLabel = createStatLabel(String.format("签到率: %.1f%%", signInRate));
        
        statsPanel.add(activitiesLabel);
        statsPanel.add(appliesLabel);
        statsPanel.add(signInsLabel);
        statsPanel.add(todayLabel);
        statsPanel.add(rateLabel);
        
        // 移除签到方式统计面板，直接使用基本统计面板
        
        // 操作面板
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton refreshBtn = createStyledButton("刷新数据", new Color(0, 123, 255), 100, 35);
        JButton closeBtn = createStyledButton("关闭", new Color(108, 117, 125), 80, 35);
        
        refreshBtn.addActionListener(e -> refreshStatistics(statsDialog));
        closeBtn.addActionListener(e -> statsDialog.dispose());
        
        actionPanel.add(refreshBtn);
        actionPanel.add(closeBtn);
        
        // 布局组合 - 移除签到方式统计面板
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(statsPanel, BorderLayout.CENTER);
        
        contentPanel.add(topPanel, BorderLayout.CENTER);
        contentPanel.add(actionPanel, BorderLayout.SOUTH);
        
        // 添加到对话框
        statsDialog.add(titlePanel, BorderLayout.NORTH);
        statsDialog.add(contentPanel, BorderLayout.CENTER);
        
        statsDialog.setVisible(true);
    }
    
    // 创建统计标签的辅助方法
    private JLabel createStatLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        return label;
    }
    
    // 刷新统计数据
    private void refreshStatistics(JDialog parentDialog) {
        // 这里可以重新加载数据并更新界面
        // 为了简化，我们直接重新显示对话框
        parentDialog.dispose();
        showSignInStatistics();
    }

    // 退出登录
    private void logout() {
        int result = JOptionPane.showConfirmDialog(this,
                "确定要退出登录吗？", "确认退出",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    // 显示待审核活动对话框
    private void showPendingActivitiesDialog(List<Activity> activities) {
        JDialog dialog = new JDialog(this, "待审核活动", true);
        dialog.setSize(600, 400);  // 增加对话框尺寸以容纳更好的布局
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        // 创建表格模型
        String[] columns = {"活动ID", "活动名称", "活动时间", "地点", "状态"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        table.setRowHeight(25);

        // 填充数据
        for (Activity activity : activities) {
            Object[] row = {
                    activity.getActivityId(),
                    activity.getActivityName(),
                    activity.getActivityTime(),
                    activity.getLocation(),
                    activity.getStatus()
            };
            tableModel.addRow(row);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        dialog.add(scrollPane, BorderLayout.CENTER);

        // 操作面板 - 优化布局为更合理的GridBagLayout
        JPanel actionPanel = new JPanel(new GridBagLayout());
        actionPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 全选/取消全选 - 使用成员变量
        selectAllCheckBox = new JCheckBox("全选");
        selectAllCheckBox.setFont(new Font("微软雅黑", Font.BOLD, 12));
        selectAllCheckBox.addActionListener(e -> {
            boolean selectAll = selectAllCheckBox.isSelected();
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                tableModel.setValueAt(selectAll, i, 0);
            }
        });
        
        // 审核意见
        JLabel opinionLabel = new JLabel("审核意见:");
        opinionLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        JTextArea opinionTextArea = new JTextArea(3, 35);
        opinionTextArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        opinionTextArea.setLineWrap(true);
        opinionTextArea.setWrapStyleWord(true);
        JScrollPane opinionScrollPane = new JScrollPane(opinionTextArea);
        
        // 审核操作按钮 - 优化按钮样式和大小
        JButton approveBtn = createStyledButton("通过", new Color(40, 167, 69), 120, 40);  // 改为"通过"
        JButton rejectBtn = createStyledButton("驳回", new Color(220, 53, 69), 120, 40);   // 改为"驳回"
        JButton cancelBtn = createStyledButton("关闭", new Color(108, 117, 125), 100, 40);  // 改为"关闭"
        
        // 第一行：全选复选框
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.gridwidth = 1;
        actionPanel.add(selectAllCheckBox, gbc);
        
        // 第二行：审核意见标签和文本框
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.gridwidth = 1;
        actionPanel.add(opinionLabel, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        gbc.gridwidth = 3;
        actionPanel.add(opinionScrollPane, gbc);
        
        // 第三行：按钮区域 - 使用面板包装按钮以获得更好的对齐
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        buttonPanel.add(approveBtn);
        buttonPanel.add(rejectBtn);
        buttonPanel.add(cancelBtn);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        actionPanel.add(buttonPanel, gbc);
        
        // 按钮事件处理
        approveBtn.addActionListener(e -> performBatchAudit(table, "通过", opinionTextArea.getText().trim(), dialog));
        rejectBtn.addActionListener(e -> performBatchAudit(table, "驳回", opinionTextArea.getText().trim(), dialog));
        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.add(actionPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

}