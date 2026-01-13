package view;

import entity.*;
import service.ActivityService;
import service.ApplyService;
import service.SignInService;
import service.ActivityReviewService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class StudentMainFrame extends JFrame {
    private User currentUser;
    private ActivityService activityService = new ActivityService();
    private ApplyService applyService = new ApplyService();
    private SignInService signInService = new SignInService();
    private ActivityReviewService reviewService = new ActivityReviewService();

    // 统计信息标签
    private JLabel totalActivitiesLabel;
    private JLabel myAppliesLabel;
    private JLabel signedActivitiesLabel;
    private JLabel myReviewsLabel;

    // 表格模型
    private DefaultTableModel activityTableModel;
    private DefaultTableModel applyTableModel;
    private DefaultTableModel signInTableModel;
    private DefaultTableModel reviewTableModel;

    public StudentMainFrame(User user) {
        this.currentUser = user;
        initializeUI();
        loadStatistics();
    }

    private void initializeUI() {
        setTitle("学生主界面 - " + currentUser.getUsername());
        setSize(1000, 700);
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

        // 创建各个功能选项卡
        createDashboardTab(tabbedPane);
        createActivityBrowseTab(tabbedPane);
        createMyAppliesTab(tabbedPane);
        createMyParticipationTab(tabbedPane);
        createPersonalCenterTab(tabbedPane);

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

        // 左侧标题和用户信息
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(240, 245, 250));

        JLabel titleLabel = new JLabel("学生工作台 - 校园活动报名系统", JLabel.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 120, 215));
        titlePanel.add(titleLabel);

        JLabel welcomeLabel = new JLabel("欢迎您，" + currentUser.getUsername() + "！");
        welcomeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        welcomeLabel.setForeground(Color.DARK_GRAY);
        titlePanel.add(welcomeLabel);

        // 右侧用户信息和操作
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        userPanel.setBackground(new Color(240, 245, 250));

        JLabel userInfoLabel = new JLabel("学生账号 | 登录时间: " +
                new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new java.util.Date()));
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

    private void createDashboardTab(JTabbedPane tabbedPane) {
        JPanel dashboardPanel = new JPanel(new BorderLayout(10, 10));
        dashboardPanel.setBackground(Color.WHITE);
        dashboardPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 统计卡片面板
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        statsPanel.setBackground(Color.WHITE);

        // 创建统计卡片
        statsPanel.add(createStatCard("可报名活动", "0", new Color(0, 123, 255), totalActivitiesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("我的报名", "0", new Color(40, 167, 69), myAppliesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("已参与活动", "0", new Color(255, 193, 7), signedActivitiesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("我的回顾", "0", new Color(111, 66, 193), myReviewsLabel = new JLabel("0")));

        dashboardPanel.add(statsPanel, BorderLayout.CENTER);

        // 快速操作面板
        JPanel quickPanel = createQuickActionsPanel();
        dashboardPanel.add(quickPanel, BorderLayout.SOUTH);

        tabbedPane.addTab("工作台", dashboardPanel);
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

    private JPanel createQuickActionsPanel() {
        JPanel quickPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        quickPanel.setBackground(Color.WHITE);
        quickPanel.setBorder(BorderFactory.createTitledBorder("快速操作"));
        quickPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton browseActivitiesBtn = createStyledButton("浏览活动", new Color(0, 123, 255), 120, 35);
        JButton myAppliesBtn = createStyledButton("我的报名", new Color(40, 167, 69), 120, 35);
        JButton signInBtn = createStyledButton("活动签到", new Color(255, 193, 7), 120, 35);
        JButton myReviewsBtn = createStyledButton("我的回顾", new Color(111, 66, 193), 120, 35);
        JButton refreshBtn = createStyledButton("刷新统计", new Color(108, 117, 125), 120, 35);

        browseActivitiesBtn.addActionListener(e -> showActivityBrowse());
        myAppliesBtn.addActionListener(e -> showMyApplies());
        signInBtn.addActionListener(e -> showSignInDialog());
        myReviewsBtn.addActionListener(e -> showMyReviews());
        refreshBtn.addActionListener(e -> loadStatistics());

        quickPanel.add(browseActivitiesBtn);
        quickPanel.add(myAppliesBtn);
        quickPanel.add(signInBtn);
        quickPanel.add(myReviewsBtn);
        quickPanel.add(refreshBtn);

        return quickPanel;
    }
    private void createActivityBrowseTab(JTabbedPane tabbedPane) {
        JPanel activityPanel = new JPanel(new BorderLayout(10, 10));
        activityPanel.setBackground(Color.WHITE);
        activityPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 搜索和过滤面板
        JPanel filterPanel = createActivityFilterPanel();
        activityPanel.add(filterPanel, BorderLayout.NORTH);

        // 活动列表表格
JPanel tablePanel = createActivityTablePanel();
        activityPanel.add(tablePanel, BorderLayout.CENTER);

        tabbedPane.addTab("活动浏览", activityPanel);
    }

    private JPanel createActivityFilterPanel() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createTitledBorder("活动搜索"));

        // 搜索框
        JLabel searchLabel = new JLabel("活动名称:");
        searchLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        filterPanel.add(searchLabel);

        JTextField searchField = new JTextField(15);
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        filterPanel.add(searchField);

        // 活动状态过滤
        JLabel statusLabel = new JLabel("活动状态:");
        statusLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        filterPanel.add(statusLabel);

        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"全部", "报名中", "进行中", "已结束"});
        statusCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        filterPanel.add(statusCombo);

        // 活动类型过滤
        JLabel typeLabel = new JLabel("活动类型:");
        typeLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        filterPanel.add(typeLabel);

        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"全部", "学术讲座", "文体活动", "志愿服务", "社会实践"});
        typeCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        filterPanel.add(typeCombo);

        // 操作按钮
        JButton searchBtn = createStyledButton("搜索", new Color(0, 123, 255), 80, 25);
        JButton resetBtn = createStyledButton("重置", new Color(108, 117, 125), 80, 25);
        JButton refreshBtn = createStyledButton("刷新", new Color(40, 167, 69), 80, 25);

        searchBtn.addActionListener(e -> searchActivities(searchField.getText(),
                (String) statusCombo.getSelectedItem(), (String) typeCombo.getSelectedItem()));
        resetBtn.addActionListener(e -> resetActivitySearch(searchField, statusCombo, typeCombo));
        refreshBtn.addActionListener(e -> loadActivities());

        filterPanel.add(searchBtn);
        filterPanel.add(resetBtn);
        filterPanel.add(refreshBtn);

        return filterPanel;
    }

    private JPanel createActivityTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);

        // 创建表格模型
        String[] columns = {"活动ID", "活动名称", "活动时间", "地点", "类型", "状态", "报名人数", "操作"};
        activityTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7; // 仅操作列可编辑
            }
        };

        JTable activityTable = new JTable(activityTableModel);
        activityTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        activityTable.setRowHeight(35);
        activityTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 设置列宽
        activityTable.getColumnModel().getColumn(0).setPreferredWidth(60);  // ID
        activityTable.getColumnModel().getColumn(1).setPreferredWidth(200); // 名称
        activityTable.getColumnModel().getColumn(2).setPreferredWidth(150); // 时间
        activityTable.getColumnModel().getColumn(3).setPreferredWidth(120); // 地点
        activityTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // 类型
        activityTable.getColumnModel().getColumn(5).setPreferredWidth(80);  // 状态
        activityTable.getColumnModel().getColumn(6).setPreferredWidth(80);  // 报名人数
        activityTable.getColumnModel().getColumn(7).setPreferredWidth(120); // 操作

        // 状态列渲染器
        activityTable.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());

        // 操作列渲染器
        activityTable.getColumnModel().getColumn(7).setCellRenderer(new ButtonRenderer());
        activityTable.getColumnModel().getColumn(7).setCellEditor(new ButtonEditor(new JCheckBox(), "activity"));

        JScrollPane scrollPane = new JScrollPane(activityTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("活动列表"));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    private void createMyAppliesTab(JTabbedPane tabbedPane) {
        JPanel applyPanel = new JPanel(new BorderLayout(10, 10));
        applyPanel.setBackground(Color.WHITE);
        applyPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 搜索和过滤面板
        JPanel filterPanel = createApplyFilterPanel();
        applyPanel.add(filterPanel, BorderLayout.NORTH);

        // 报名列表表格
        JPanel tablePanel = createApplyTablePanel();
        applyPanel.add(tablePanel, BorderLayout.CENTER);

        tabbedPane.addTab("我的报名", applyPanel);
    }

    private JPanel createApplyFilterPanel() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createTitledBorder("报名筛选"));

        // 审核状态过滤
        JLabel statusLabel = new JLabel("审核状态:");
        statusLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        filterPanel.add(statusLabel);

        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"全部", "待审核", "通过", "驳回"});
        statusCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        filterPanel.add(statusCombo);

        // 操作按钮
        JButton searchBtn = createStyledButton("筛选", new Color(0, 123, 255), 80, 25);
        JButton resetBtn = createStyledButton("重置", new Color(108, 117, 125), 80, 25);
JButton refreshBtn = createStyledButton("刷新", new Color(40, 167, 69), 80, 25);

        searchBtn.addActionListener(e -> filterApplies((String) statusCombo.getSelectedItem()));
        resetBtn.addActionListener(e -> resetApplyFilter(statusCombo));
        refreshBtn.addActionListener(e -> loadMyApplies());

        filterPanel.add(searchBtn);
        filterPanel.add(resetBtn);
        filterPanel.add(refreshBtn);

        return filterPanel;
    }

    private JPanel createApplyTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);

        // 创建表格模型
        String[] columns = {"报名ID", "活动名称", "活动时间", "报名时间", "审核状态", "审核意见", "操作"};
        applyTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // 仅操作列可编辑
            }
        };

        JTable applyTable = new JTable(applyTableModel);
        applyTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        applyTable.setRowHeight(35);
        applyTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 设置列宽
        applyTable.getColumnModel().getColumn(0).setPreferredWidth(60);  // 报名ID
        applyTable.getColumnModel().getColumn(1).setPreferredWidth(200); // 活动名称
        applyTable.getColumnModel().getColumn(2).setPreferredWidth(150); // 活动时间
        applyTable.getColumnModel().getColumn(3).setPreferredWidth(150); // 报名时间
        applyTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // 审核状态
        applyTable.getColumnModel().getColumn(5).setPreferredWidth(150); // 审核意见
        applyTable.getColumnModel().getColumn(6).setPreferredWidth(100); // 操作

        // 状态列渲染器
        applyTable.getColumnModel().getColumn(4).setCellRenderer(new StatusCellRenderer());
JScrollPane scrollPane = new JScrollPane(applyTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("我的报名列表"));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    private void createMyParticipationTab(JTabbedPane tabbedPane) {
        JPanel participationPanel = new JPanel(new BorderLayout(10, 10));
        participationPanel.setBackground(Color.WHITE);
        participationPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 统计信息面板
        JPanel statsPanel = createParticipationStatsPanel();
        participationPanel.add(statsPanel, BorderLayout.NORTH);

        // 参与活动表格
        JPanel tablePanel = createParticipationTablePanel();
        participationPanel.add(tablePanel, BorderLayout.CENTER);

        tabbedPane.addTab("我的参与", participationPanel);
    }

    private JPanel createParticipationStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(BorderFactory.createTitledBorder("参与统计"));

        JLabel totalLabel = createMiniStatCard("总参与数", "0", new Color(0, 123, 255));
        JLabel signedLabel = createMiniStatCard("已签到", "0", new Color(40, 167, 69));
        JLabel unsignedLabel = createMiniStatCard("未签到", "0", new Color(255, 193, 7));
        JLabel rateLabel = createMiniStatCard("签到率", "0%", new Color(111, 66, 193));

        statsPanel.add(totalLabel);
        statsPanel.add(signedLabel);
        statsPanel.add(unsignedLabel);
        statsPanel.add(rateLabel);

        return statsPanel;
    }

    private JLabel createMiniStatCard(String title, String value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        titleLabel.setForeground(Color.DARK_GRAY);

        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        valueLabel.setForeground(color);

card.add(titleLabel);
        card.add(valueLabel);

        JLabel wrapper = new JLabel() {
            public Component getComponent() {
                return card;
            }
        };

        return wrapper;
    }

    private JPanel createParticipationTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);

        // 创建表格模型
        String[] columns = {"活动名称", "活动时间", "签到时间", "签到状态", "签到方式", "操作"};
        signInTableModel = new DefaultTableModel(columns, 0);

        JTable participationTable = new JTable(signInTableModel);
        participationTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        participationTable.setRowHeight(35);
        participationTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(participationTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("参与活动列表"));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }
    private void createPersonalCenterTab(JTabbedPane tabbedPane) {
        JPanel personalPanel = new JPanel(new BorderLayout(10, 10));
        personalPanel.setBackground(Color.WHITE);
        personalPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 个人信息面板
        JPanel infoPanel = createPersonalInfoPanel();
        personalPanel.add(infoPanel, BorderLayout.NORTH);

        // 我的回顾面板
        JPanel reviewPanel = createMyReviewsPanel();
        personalPanel.add(reviewPanel, BorderLayout.CENTER);

        tabbedPane.addTab("个人中心", personalPanel);
    }

    private JPanel createPersonalInfoPanel() {
        JPanel infoPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createTitledBorder("个人信息"));
        infoPanel.setPreferredSize(new Dimension(0, 150));

        // 显示用户信息
addInfoRow(infoPanel, "学号:", currentUser.getUsername());
        addInfoRow(infoPanel, "姓名:", currentUser.getUsername()); // 假设用户名就是姓名
        addInfoRow(infoPanel, "用户类型:", currentUser.getUsertype());
        addInfoRow(infoPanel, "联系方式:", currentUser.getContact() != null ? currentUser.getContact() : "未设置");
        addInfoRow(infoPanel, "注册时间:", new SimpleDateFormat("yyyy-MM-dd").format(currentUser.getCreateTime()));
        addInfoRow(infoPanel, "最后登录:", new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new java.util.Date()));

        return infoPanel;
    }

    private JPanel createMyReviewsPanel() {
        JPanel reviewPanel = new JPanel(new BorderLayout());
        reviewPanel.setBackground(Color.WHITE);

// 创建表格模型
        String[] reviewColumns = {"ID", "活动名称", "发布时间", "标题", "内容", "状态"};
        reviewTableModel = new DefaultTableModel(reviewColumns, 0);

        JTable reviewTable = new JTable(reviewTableModel);
        reviewTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        reviewTable.setRowHeight(35);
        reviewTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(reviewTable);
scrollPane.setBorder(BorderFactory.createTitledBorder("我的活动回顾"));
        reviewPanel.add(scrollPane, BorderLayout.CENTER);

// 添加回顾按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addReviewBtn = createStyledButton("写回顾", new Color(40, 167, 69), 100, 30);
        addReviewBtn.addActionListener(e -> addReview());
        buttonPanel.add(addReviewBtn);

        reviewPanel.add(buttonPanel, BorderLayout.SOUTH);

        return reviewPanel;
    }

    private void addInfoRow(JPanel panel, String label, String value) {
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("微软雅黑", Font.BOLD, 12));
        labelComp.setForeground(Color.DARK_GRAY);

        JLabel valueComp = new JLabel(value != null ? value : "未设置");
        valueComp.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        panel.add(labelComp);
        panel.add(valueComp);
}

    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(new Color(240, 245, 250));
        statusPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)));

        JLabel statusLabel = new JLabel("就绪 | 学生工作台 | 最后更新: " +
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()));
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

    // 状态单元格渲染器
    class StatusCellRenderer extends JLabel implements javax.swing.table.TableCellRenderer {
        public StatusCellRenderer() {
            setOpaque(true);
            setHorizontalAlignment(CENTER);
            setFont(new Font("微软雅黑", Font.BOLD, 11));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            String status = (value == null) ? "" : value.toString();
            setText(status);

            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            } else {
                setBackground(table.getBackground());

                // 根据状态设置颜色
                switch (status) {
                    case "报名中":
                    case "通过":
                    case "已签到":
                        setBackground(new Color(220, 255, 220));
                        setForeground(new Color(0, 100, 0));
                        break;
                    case "进行中":
                        setBackground(new Color(255, 255, 200));
                        setForeground(new Color(153, 102, 0));
                        break;
                    case "已结束":
                        setBackground(new Color(240, 240, 240));
                        setForeground(Color.DARK_GRAY);
                        break;
                    case "待审核":
                        setBackground(new Color(255, 230, 200));
                        setForeground(new Color(204, 102, 0));
                        break;
                    case "驳回":
                    case "未签到":
                        setBackground(new Color(255, 220, 220));
                        setForeground(new Color(204, 0, 0));
                        break;
                    default:
                        setBackground(table.getBackground());
                        setForeground(table.getForeground());
                }
            }

            return this;
        }
    }

    // 按钮渲染器
    class ButtonRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        private JButton detailBtn, applyBtn, signInBtn, reviewBtn;

        public ButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 5, 0));
            setOpaque(true);

            detailBtn = createSmallButton("详情", new Color(0, 123, 255));
            applyBtn = createSmallButton("报名", new Color(40, 167, 69));
            signInBtn = createSmallButton("签到", new Color(255, 193, 7));
            reviewBtn = createSmallButton("回顾", new Color(111, 66, 193));

            add(detailBtn);
            add(applyBtn);
            add(signInBtn);
            add(reviewBtn);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            if (isSelected) {
                setBackground(table.getSelectionBackground());
            } else {
                setBackground(table.getBackground());
            }
            return this;
        }

        private JButton createSmallButton(String text, Color color) {
            JButton button = new JButton(text);
            button.setFont(new Font("微软雅黑", Font.PLAIN, 9));  // 字体从10改为9像素
            button.setBackground(color);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setPreferredSize(new Dimension(40, 18));  // 按钮尺寸从45x20改为40x18
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            // 添加悬停效果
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
    }

    // 按钮编辑器
    class ButtonEditor extends javax.swing.AbstractCellEditor implements javax.swing.table.TableCellEditor {
        private JPanel panel;
        private JButton detailBtn, applyBtn, signInBtn, reviewBtn, viewReviewBtn;
        private int currentRow;
        private String currentTableType; // 标识是哪个表格

        public ButtonEditor(JCheckBox checkBox, String tableType) {
            this.currentTableType = tableType;
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 3, 0));  // 间距从5改为3
            panel.setOpaque(true);
            panel.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));  // 添加内边距

            detailBtn = createSmallButton("详情", new Color(0, 123, 255));
            applyBtn = createSmallButton("报名", new Color(40, 167, 69));
            signInBtn = createSmallButton("签到", new Color(255, 193, 7));
            reviewBtn = createSmallButton("回顾", new Color(111, 66, 193));
            viewReviewBtn = createSmallButton("查看回顾", new Color(111, 66, 193));

            // 根据表格类型显示不同的按钮
            switch (tableType) {
                case "activity":
                    panel.add(detailBtn);
                    panel.add(applyBtn);
                    // 如果是已结束的活动，添加查看回顾按钮
                    if (isActivityEnded(currentRow)) {
                        panel.add(viewReviewBtn);
                    }
                    break;
                case "apply":
                    panel.add(detailBtn);
                    panel.add(reviewBtn);
                    break;
                case "signIn":
                    panel.add(detailBtn);
                    panel.add(signInBtn);
                    break;
                case "review":
                    panel.add(detailBtn);
                    break;
            }

            // 添加按钮事件
            detailBtn.addActionListener(e -> {
                fireEditingStopped();
                showDetail(currentRow, currentTableType);
            });

            applyBtn.addActionListener(e -> {
                fireEditingStopped();
                applyForActivity(currentRow);
            });

            signInBtn.addActionListener(e -> {
                fireEditingStopped();
                signInForActivity(currentRow);
            });

            reviewBtn.addActionListener(e -> {
                fireEditingStopped();
                writeReview(currentRow);
            });

            viewReviewBtn.addActionListener(e -> {
                fireEditingStopped();
                viewActivityReviews(currentRow);
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            currentRow = row;
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "操作";
        }

        private JButton createSmallButton(String text, Color color) {
            JButton button = new JButton(text);
            button.setFont(new Font("微软雅黑", Font.PLAIN, 9));
            button.setBackground(color);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setPreferredSize(new Dimension(40, 18));
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            // 添加鼠标悬停效果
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

        private boolean isActivityEnded(int row) {
            if (currentTableType.equals("activity")) {
                // 添加边界检查，防止数组越界
                if (row < 0 || row >= activityTableModel.getRowCount()) {
                    return false;
                }
                String status = (String) activityTableModel.getValueAt(row, 5);
                return "已结束".equals(status);
            }
            return false;
        }
    }
private void loadStatistics() {
    try {
        // 加载统计信息
        int totalActivities = activityService.getAvailableActivities().size();
        int myApplies = applyService.getUserApplyCount(currentUser.getUserid());
        int signedActivities = signInService.getUserSignInCount(currentUser.getUserid());
        int myReviews = reviewService.getUserReviewCount(currentUser.getUserid());

        totalActivitiesLabel.setText(String.valueOf(totalActivities));
        myAppliesLabel.setText(String.valueOf(myApplies));
        signedActivitiesLabel.setText(String.valueOf(signedActivities));
        myReviewsLabel.setText(String.valueOf(myReviews));

        // 加载各选项卡数据
        loadActivities();
        loadMyApplies();
        loadMySignIns();
        loadMyReviews();
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, 
            "加载统计数据时发生错误！\n错误信息：" + e.getMessage(), 
            "数据加载错误", JOptionPane.ERROR_MESSAGE);
    }
}

    private void loadActivities() {
        try {
            activityTableModel.setRowCount(0);
            List<Activity> activities = activityService.getAvailableActivities();
        
            for (Activity activity : activities) {
                Object[] row = {
                    activity.getActivityId(),
                    activity.getActivityName(),
                    activity.getActivityTime() != null ? 
                        new SimpleDateFormat("yyyy-MM-dd HH:mm").format(activity.getActivityTime()) : "未知",
                    activity.getLocation(),
                    activity.getType(),
                    activity.getStatus(),
                    activity.getApplyCount(),
                    "操作"
                };
                activityTableModel.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "加载活动数据失败！\n错误信息：" + e.getMessage(), 
                "数据加载错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadMyApplies() {
        applyTableModel.setRowCount(0);
        List<Apply> applies = applyService.getAppliesByUser(currentUser.getUserid());

        for (Apply apply : applies) {
            Activity activity = activityService.getActivityById(apply.getActivityId());
            if (activity != null) {
                Object[] row = {
                        apply.getApplyId(),
                        activity.getActivityName(),
                        new SimpleDateFormat("yyyy-MM-dd HH:mm").format(activity.getActivityTime()),
                        new SimpleDateFormat("yyyy-MM-dd HH:mm").format(apply.getApplyTime()),
                        apply.getAuditStatus(),
                        apply.getAuditOpinion() != null ? apply.getAuditOpinion() : "无",
                        "操作"
                };
                applyTableModel.addRow(row);
            }
        }
    }

    private void loadMySignIns() {
        signInTableModel.setRowCount(0);
        List<SignIn> signIns = signInService.getSignInsByUser(currentUser.getUserid());

        for (SignIn signIn : signIns) {
            Object[] row = {
                    signIn.getActivityId(),
                    signIn.getActivityName(),
                    new SimpleDateFormat("yyyy-MM-dd HH:mm").format(signIn.getActivityTime()),
                    signIn.getLocation(),
                    new SimpleDateFormat("yyyy-MM-dd HH:mm").format(signIn.getSignTime()),
                    signIn.getSignStatus(),
                    signIn.getSignMethod(),
                    "操作"
            };
            signInTableModel.addRow(row);
        }
    }

    private void loadMyReviews() {
        reviewTableModel.setRowCount(0);
        List<ActivityReview> reviews = reviewService.getReviewsByUser(currentUser.getUserid());

        for (ActivityReview review : reviews) {
            Object[] row = {
                    review.getReviewId(),
                    review.getActivityName(),
                    new SimpleDateFormat("yyyy-MM-dd HH:mm").format(review.getCreateTime()),
                    review.getTitle(),
                    review.getContent(),

                    review.getStatus(),
                    "操作"
            };
            reviewTableModel.addRow(row);
        }
    }

    private void showActivityBrowse() {
        // 切换到活动浏览选项卡
        JTabbedPane tabbedPane = (JTabbedPane) ((JPanel) getContentPane().getComponent(0)).getComponent(1);
        tabbedPane.setSelectedIndex(1);
    }

    private void showMyApplies() {
        // 切换到我的报名选项卡
        JTabbedPane tabbedPane = (JTabbedPane) ((JPanel) getContentPane().getComponent(0)).getComponent(1);
        tabbedPane.setSelectedIndex(2);
    }

    private void showMyReviews() {
        // 切换到个人中心选项卡
        JTabbedPane tabbedPane = (JTabbedPane) ((JPanel) getContentPane().getComponent(0)).getComponent(1);
        tabbedPane.setSelectedIndex(4);
    }

    private void showSignInDialog() {
        String activityIdStr = JOptionPane.showInputDialog(this,
                "请输入要签到的活动ID：", "活动签到", JOptionPane.QUESTION_MESSAGE);

        if (activityIdStr != null && !activityIdStr.trim().isEmpty()) {
            try {
                int activityId = Integer.parseInt(activityIdStr.trim());
                new SignInDialog(activityId, currentUser).setVisible(true);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "活动ID必须是数字！", "输入错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void searchActivities(String keyword, String status, String type) {
        activityTableModel.setRowCount(0);
        List<Activity> activities = activityService.searchActivities(keyword, status, type);

        for (Activity activity : activities) {
            Object[] row = {
                    activity.getActivityId(),
                    activity.getActivityName(),
                    new SimpleDateFormat("yyyy-MM-dd HH:mm").format(activity.getActivityTime()),
                    activity.getLocation(),
                    activity.getType(),
                    activity.getStatus(),
                    activity.getApplyCount(),
                    "操作"
            };
            activityTableModel.addRow(row);
        }
    }

    private void resetActivitySearch(JTextField searchField, JComboBox<String> statusCombo, JComboBox<String> typeCombo) {
        searchField.setText("");
        statusCombo.setSelectedIndex(0);
        typeCombo.setSelectedIndex(0);
        loadActivities();
    }

    private void filterApplies(String status) {
        applyTableModel.setRowCount(0);
        List<Apply> applies = applyService.getAppliesByUser(currentUser.getUserid());

        for (Apply apply : applies) {
            // 状态过滤：如果status不是"全部"，则只显示对应状态的报名记录
            if (!"全部".equals(status) && !status.equals(apply.getAuditStatus())) {
                continue;
            }
            
            Activity activity = activityService.getActivityById(apply.getActivityId());
            if (activity != null) {
                Object[] row = {
                        apply.getApplyId(),
                        activity.getActivityName(),
                        new SimpleDateFormat("yyyy-MM-dd HH:mm").format(activity.getActivityTime()),
                        new SimpleDateFormat("yyyy-MM-dd HH:mm").format(apply.getApplyTime()),
                        apply.getAuditStatus(),
                        apply.getAuditOpinion() != null ? apply.getAuditOpinion() : "无",
                        "操作"
                };
                applyTableModel.addRow(row);
            }
        }
    }

    private void resetApplyFilter(JComboBox<String> statusCombo) {
        statusCombo.setSelectedIndex(0);
        loadMyApplies();
    }

    private void showDetail(int row, String tableType) {
        switch (tableType) {
            case "activity":
                showActivityDetail(row);
                break;
            case "apply":
                showApplyDetail(row);
                break;
            case "signIn":
                showSignInDetail(row);
                break;
            case "review":
                showReviewDetail(row);
                break;
        }
    }

    private void showActivityDetail(int row) {
        int activityId = (int) activityTableModel.getValueAt(row, 0);
        Activity activity = activityService.getActivityById(activityId);
        if (activity != null) {
            new ActivityDetailDialog(activity, currentUser).setVisible(true);
        }
    }

    private void showApplyDetail(int row) {
        int applyId = (int) applyTableModel.getValueAt(row, 0);
        Apply apply = applyService.getApplyById(applyId);
        if (apply != null) {
            new ApplyDetailDialog(apply, currentUser).setVisible(true);
        }
    }

    private void showSignInDetail(int row) {
        // 实现签到详情显示
        JOptionPane.showMessageDialog(this, "签到详情功能待实现", "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showReviewDetail(int row) {
        int reviewId = (int) reviewTableModel.getValueAt(row, 0);
        // 实现回顾详情显示
        JOptionPane.showMessageDialog(this, "回顾详情功能待实现", "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    private void applyForActivity(int row) {
        int activityId = (int) activityTableModel.getValueAt(row, 0);
        String activityName = (String) activityTableModel.getValueAt(row, 1);

        // 检查是否已经报过名
        Apply existingApply = applyService.getUserApplyForActivity(currentUser.getUserid(), activityId);
        if (existingApply != null) {
            JOptionPane.showMessageDialog(this,
                    "您已经报名过此活动！当前状态：" + existingApply.getAuditStatus(),
                    "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(this,
                "确定要报名活动 '" + activityName + "' 吗？", "确认报名",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            // 创建Apply对象并设置必要属性
            Apply apply = new Apply();
            apply.setActivityId(activityId);
            apply.setUserId(currentUser.getUserid());
            apply.setStudentId(currentUser.getUsername());
            apply.setStudentName(currentUser.getUsername());
            apply.setPhone(currentUser.getContact());
            apply.setEmail("");
            apply.setAuditStatus("待审核");
            apply.setApplyTime(new Date());
            
            if (applyService.submitApply(apply)) {
                JOptionPane.showMessageDialog(this, "报名成功！请等待审核。", "成功",
                        JOptionPane.INFORMATION_MESSAGE);
                loadStatistics();
            } else {
                JOptionPane.showMessageDialog(this, "报名失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void signInForActivity(int row) {
        int activityId = (int) signInTableModel.getValueAt(row, 0);
        String activityName = (String) signInTableModel.getValueAt(row, 1);

        new SignInDialog(activityId, currentUser).setVisible(true);
    }

    private void writeReview(int row) {
        int applyId = (int) applyTableModel.getValueAt(row, 0);
        Apply apply = applyService.getApplyById(applyId);

        if (apply != null && "通过".equals(apply.getAuditStatus())) {
            new ActivityReviewUploadFrame(currentUser, apply.getActivityId()).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "只有审核通过的活动才能写回顾！", "提示",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void addReview() {
        // 打开活动选择对话框
        List<Activity> participatedActivities = activityService.getUserParticipatedActivities(currentUser.getUserid());
        if (participatedActivities.isEmpty()) {
            JOptionPane.showMessageDialog(this, "您还没有参与过任何活动！", "提示",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        new ActivityReviewUploadFrame(currentUser).setVisible(true);
    }

    private void viewActivityReviews(int row) {
        int activityId = (int) activityTableModel.getValueAt(row, 0);
        Activity activity = activityService.getActivityById(activityId);
        if (activity != null) {
            // 打开活动详情对话框，会自动显示活动回顾选项卡（如果活动已结束）
            ActivityDetailDialog dialog = new ActivityDetailDialog(activity, currentUser);
            dialog.setVisible(true);
            
            // 如果活动已结束，自动切换到活动回顾选项卡
            if ("已结束".equals(activity.getStatus())) {
                // 获取对话框中的选项卡面板并切换到回顾选项卡
                JTabbedPane tabbedPane = (JTabbedPane) dialog.getContentPane().getComponent(0);
                // 活动回顾选项卡是第4个选项卡（索引3）
                if (tabbedPane.getTabCount() > 3) {
                    tabbedPane.setSelectedIndex(3);
                }
            }
        }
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
}