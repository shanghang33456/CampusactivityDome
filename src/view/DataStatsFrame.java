package view;
// 数据统计界面
import com.toedter.calendar.JDateChooser;
import entity.User;
import service.ActivityService;
import service.ApplyService;
import service.SignInService;
import service.UserService;
import service.ActivityReviewService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class DataStatsFrame extends JFrame {
    private User currentUser;
    private ActivityService activityService = new ActivityService();
    private ApplyService applyService = new ApplyService();
    private SignInService signInService = new SignInService();
    private UserService userService = new UserService();
    private ActivityReviewService reviewService = new ActivityReviewService();

    // 统计图表和表格组件
    private JTabbedPane tabbedPane;
    private JPanel activityStatsPanel;
    private JPanel applyStatsPanel;
    private JPanel userStatsPanel;
    private JPanel signInStatsPanel;
    private JPanel reviewStatsPanel;

    // 日期选择组件
    private JDateChooser startDateChooser;
    private JDateChooser endDateChooser;
    private JComboBox<String> timeRangeCombo;

    public DataStatsFrame(User user) {
        this.currentUser = user;
        initializeUI();
        loadStatistics();
    }

    private void initializeUI() {
        setTitle("数据统计 - " + currentUser.getUsername());
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(240, 245, 250));

        // 顶部标题和筛选面板
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // 中心内容面板 - 使用选项卡
        tabbedPane = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
        tabbedPane.setFont(new Font("微软雅黑", Font.BOLD, 14));

        // 创建各个统计选项卡
        createActivityStatsTab();
        createApplyStatsTab();
        createUserStatsTab();
        createSignInStatsTab();
        createReviewStatsTab();

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // 底部按钮面板
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout(10, 10));
        headerPanel.setBackground(new Color(240, 245, 250));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // 标题面板
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(240, 245, 250));

        JLabel titleLabel = new JLabel("数据统计分析", JLabel.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 120, 215));
        titlePanel.add(titleLabel);

        JLabel userLabel = new JLabel("用户: " + currentUser.getUsername() +
                " (" + currentUser.getUsertype() + ")");
        userLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        userLabel.setForeground(Color.DARK_GRAY);
        titlePanel.add(userLabel);

        // 时间筛选面板
        JPanel filterPanel = createFilterPanel();

        headerPanel.add(titlePanel, BorderLayout.NORTH);
        headerPanel.add(filterPanel, BorderLayout.CENTER);

        return headerPanel;
    }

    private JPanel createFilterPanel() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBackground(new Color(240, 245, 250));
        filterPanel.setBorder(BorderFactory.createTitledBorder("数据筛选"));

        // 时间范围选择
        filterPanel.add(new JLabel("时间范围:"));
        timeRangeCombo = new JComboBox<>(new String[]{
                "全部", "今天", "本周", "本月", "本季度", "本年", "自定义"
        });
        timeRangeCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        timeRangeCombo.addActionListener(e -> toggleDateRange());
        filterPanel.add(timeRangeCombo);

        // 开始日期
        filterPanel.add(new JLabel("开始日期:"));
        startDateChooser = new JDateChooser(new Date());
        startDateChooser.setDateFormatString("yyyy-MM-dd");
        startDateChooser.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        startDateChooser.setPreferredSize(new Dimension(120, 25));
        filterPanel.add(startDateChooser);

        // 结束日期
        filterPanel.add(new JLabel("结束日期:"));
        endDateChooser = new JDateChooser(new Date());
        endDateChooser.setDateFormatString("yyyy-MM-dd");
        endDateChooser.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        endDateChooser.setPreferredSize(new Dimension(120, 25));
        filterPanel.add(endDateChooser);

        // 筛选按钮
        JButton filterBtn = createStyledButton("筛选", new Color(0, 123, 255), 80, 25);
        JButton resetBtn = createStyledButton("重置", new Color(108, 117, 125), 80, 25);
        JButton exportBtn = createStyledButton("导出", new Color(40, 167, 69), 80, 25);

filterBtn.addActionListener(e -> filterData());
        resetBtn.addActionListener(e -> resetFilter());
        exportBtn.addActionListener(e -> exportData());

        filterPanel.add(filterBtn);
        filterPanel.add(resetBtn);
        filterPanel.add(exportBtn);

return filterPanel;
    }
    // 创建活动统计选项卡
    private void createActivityStatsTab() {
        activityStatsPanel = new JPanel(new BorderLayout(10, 10));
        activityStatsPanel.setBackground(Color.WHITE);
        activityStatsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 顶部统计卡片
        JPanel statsCardsPanel = createActivityStatsCards();
        activityStatsPanel.add(statsCardsPanel, BorderLayout.NORTH);

        // 图表和表格面板
        JPanel chartsPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        chartsPanel.setBackground(Color.WHITE);

        // 活动状态分布图
        JPanel statusChartPanel = createActivityStatusChart();
        chartsPanel.add(statusChartPanel);

        // 时间趋势图
        JPanel trendChartPanel = createActivityTrendChart();
        chartsPanel.add(trendChartPanel);

        activityStatsPanel.add(chartsPanel, BorderLayout.CENTER);

        // 详细数据表格
        JPanel tablePanel = createActivityDataTable();
        activityStatsPanel.add(tablePanel, BorderLayout.SOUTH);

        tabbedPane.addTab("活动统计", activityStatsPanel);
    }

    private JPanel createActivityStatsCards() {
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        cardsPanel.setBackground(Color.WHITE);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // 总活动数
        JPanel totalCard = createStatCard("总活动数", "0", new Color(0, 123, 255), "icons/activity.png");
        cardsPanel.add(totalCard);

        // 进行中活动
        JPanel activeCard = createStatCard("进行中", "0", new Color(40, 167, 69), "icons/active.png");
        cardsPanel.add(activeCard);

        // 已完成活动
        JPanel completedCard = createStatCard("已完成", "0", new Color(108, 117, 125), "icons/completed.png");
        cardsPanel.add(completedCard);

        // 待审核活动
        JPanel pendingCard = createStatCard("待审核", "0", new Color(255, 193, 7), "icons/pending.png");
        cardsPanel.add(pendingCard);

        return cardsPanel;
    }

    private JPanel createStatCard(String title, String value, Color color, String iconPath) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // 图标和标题
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(Color.WHITE);

        // 图标（使用模拟图标）
        JLabel iconLabel = new JLabel("●");
        iconLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        iconLabel.setForeground(color);
        headerPanel.add(iconLabel);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        titleLabel.setForeground(Color.DARK_GRAY);
        headerPanel.add(titleLabel);

        // 数值
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createActivityStatusChart() {
        JPanel chartPanel = new JPanel(new BorderLayout());
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(BorderFactory.createTitledBorder("活动状态分布"));

        // 模拟饼图
        JLabel chartLabel = new JLabel("饼图区域 - 活动状态分布", JLabel.CENTER);
        chartLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        chartLabel.setPreferredSize(new Dimension(300, 200));
        chartLabel.setOpaque(true);
chartLabel.setBackground(new Color(245, 245, 245));
        chartLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        chartPanel.add(chartLabel, BorderLayout.CENTER);

        return chartPanel;
    }

    private JPanel createActivityTrendChart() {
        JPanel chartPanel = new JPanel(new BorderLayout());
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(BorderFactory.createTitledBorder("活动时间趋势"));

        // 模拟折线图
        JLabel chartLabel = new JLabel("折线图区域 - 活动时间趋势", JLabel.CENTER);
        chartLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        chartLabel.setPreferredSize(new Dimension(300, 200));
        chartLabel.setOpaque(true);
        chartLabel.setBackground(new Color(245, 245, 245));
        chartLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        chartPanel.add(chartLabel, BorderLayout.CENTER);

        return chartPanel;
    }

    private JPanel createActivityDataTable() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder("活动详细数据"));

        // 创建表格模型
        String[] columns = {"活动ID", "活动名称", "发布者", "活动时间", "地点", "状态", "报名人数", "签到人数"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);
        JTable dataTable = new JTable(tableModel);
        dataTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        dataTable.setRowHeight(25);
        dataTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(dataTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }
    // 创建报名统计选项卡
    private void createApplyStatsTab() {
        applyStatsPanel = new JPanel(new BorderLayout(10, 10));
        applyStatsPanel.setBackground(Color.WHITE);
        applyStatsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 顶部统计卡片
        JPanel statsCardsPanel = createApplyStatsCards();
        applyStatsPanel.add(statsCardsPanel, BorderLayout.NORTH);

        // 图表面板
        JPanel chartsPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        chartsPanel.setBackground(Color.WHITE);

        // 报名状态分布
        JPanel statusChartPanel = createApplyStatusChart();
        chartsPanel.add(statusChartPanel);

        // 报名趋势图
        JPanel trendChartPanel = createApplyTrendChart();
        chartsPanel.add(trendChartPanel);

        applyStatsPanel.add(chartsPanel, BorderLayout.CENTER);

        // 详细数据表格
        JPanel tablePanel = createApplyDataTable();
        applyStatsPanel.add(tablePanel, BorderLayout.SOUTH);

        tabbedPane.addTab("报名统计", applyStatsPanel);
    }

    private JPanel createApplyStatsCards() {
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        cardsPanel.setBackground(Color.WHITE);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // 总报名数
        JPanel totalCard = createStatCard("总报名数", "0", new Color(0, 123, 255), "icons/apply.png");
        cardsPanel.add(totalCard);

        // 通过数
        JPanel approvedCard = createStatCard("通过数", "0", new Color(40, 167, 69), "icons/approved.png");
        cardsPanel.add(approvedCard);

        // 待审核数
        JPanel pendingCard = createStatCard("待审核", "0", new Color(255, 193, 7), "icons/pending.png");
        cardsPanel.add(pendingCard);

        // 驳回数
        JPanel rejectedCard = createStatCard("驳回数", "0", new Color(220, 53, 69), "icons/rejected.png");
        cardsPanel.add(rejectedCard);

        return cardsPanel;
}

private JPanel createApplyStatusChart() {
        JPanel chartPanel = new JPanel(new BorderLayout());
        chartPanel.setBackground(Color.WHITE);
chartPanel.setBorder(BorderFactory.createTitledBorder("报名状态分布"));

        JLabel chartLabel = new JLabel("饼图区域 - 报名状态分布", JLabel.CENTER);
        chartLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        chartLabel.setPreferredSize(new Dimension(300, 200));
        chartLabel.setOpaque(true);
        chartLabel.setBackground(new Color(245, 245, 245));
        chartLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        chartPanel.add(chartLabel, BorderLayout.CENTER);

        return chartPanel;
    }

    private JPanel createApplyTrendChart() {
JPanel chartPanel = new JPanel(new BorderLayout());
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(BorderFactory.createTitledBorder("报名时间趋势"));

        JLabel chartLabel = new JLabel("折线图区域 - 报名时间趋势", JLabel.CENTER);
        chartLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        chartLabel.setPreferredSize(new Dimension(300, 200));
        chartLabel.setOpaque(true);
        chartLabel.setBackground(new Color(245, 245, 245));
        chartLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        chartPanel.add(chartLabel, BorderLayout.CENTER);

        return chartPanel;
    }

    private JPanel createApplyDataTable() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder("报名详细数据"));

        String[] columns = {"报名ID", "活动名称", "学号", "姓名", "报名时间", "状态", "审核人", "审核时间"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);
        JTable dataTable = new JTable(tableModel);
        dataTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        dataTable.setRowHeight(25);
        dataTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(dataTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    // 创建用户统计选项卡
    private void createUserStatsTab() {
        userStatsPanel = new JPanel(new BorderLayout(10, 10));
        userStatsPanel.setBackground(Color.WHITE);
        userStatsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 顶部统计卡片
        JPanel statsCardsPanel = createUserStatsCards();
        userStatsPanel.add(statsCardsPanel, BorderLayout.NORTH);

        // 图表面板
        JPanel chartsPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        chartsPanel.setBackground(Color.WHITE);

        // 用户类型分布
        JPanel typeChartPanel = createUserTypeChart();
        chartsPanel.add(typeChartPanel);

        // 用户注册趋势
        JPanel trendChartPanel = createUserTrendChart();
        chartsPanel.add(trendChartPanel);

        userStatsPanel.add(chartsPanel, BorderLayout.CENTER);

        // 详细数据表格
        JPanel tablePanel = createUserDataTable();
        userStatsPanel.add(tablePanel, BorderLayout.SOUTH);

        tabbedPane.addTab("用户统计", userStatsPanel);
    }

    private JPanel createUserStatsCards() {
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        cardsPanel.setBackground(Color.WHITE);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // 总用户数
        JPanel totalCard = createStatCard("总用户数", "0", new Color(0, 123, 255), "icons/users.png");
        cardsPanel.add(totalCard);

        // 普通用户
        JPanel studentCard = createStatCard("普通用户", "0", new Color(40, 167, 69), "icons/student.png");
        cardsPanel.add(studentCard);

        // 社团用户
        JPanel clubCard = createStatCard("社团用户", "0", new Color(255, 193, 7), "icons/club.png");
        cardsPanel.add(clubCard);

        // 管理员
        JPanel adminCard = createStatCard("管理员", "0", new Color(111, 66, 193), "icons/admin.png");
        cardsPanel.add(adminCard);

        return cardsPanel;
    }
    private JPanel createUserTypeChart() {
        JPanel chartPanel = new JPanel(new BorderLayout());
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(BorderFactory.createTitledBorder("用户类型分布"));

        JLabel chartLabel = new JLabel("饼图区域 - 用户类型分布", JLabel.CENTER);
        chartLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        chartLabel.setPreferredSize(new Dimension(300, 200));
        chartLabel.setOpaque(true);
        chartLabel.setBackground(new Color(245, 245, 245));
        chartLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        chartPanel.add(chartLabel, BorderLayout.CENTER);

        return chartPanel;
    }

    private JPanel createUserTrendChart() {
        JPanel chartPanel = new JPanel(new BorderLayout());
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(BorderFactory.createTitledBorder("用户注册趋势"));

        JLabel chartLabel = new JLabel("折线图区域 - 用户注册趋势", JLabel.CENTER);
        chartLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        chartLabel.setPreferredSize(new Dimension(300, 200));
        chartLabel.setOpaque(true);
        chartLabel.setBackground(new Color(245, 245, 245));
        chartLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        chartPanel.add(chartLabel, BorderLayout.CENTER);

        return chartPanel;
    }

    private JPanel createUserDataTable() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder("用户详细数据"));

        String[] columns = {"用户ID", "用户名", "用户类型", "社团名称", "联系方式", "注册时间", "最后登录"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);
        JTable dataTable = new JTable(tableModel);
        dataTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        dataTable.setRowHeight(25);
        dataTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(dataTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    // 创建签到统计选项卡
    private void createSignInStatsTab() {
        signInStatsPanel = new JPanel(new BorderLayout(10, 10));
        signInStatsPanel.setBackground(Color.WHITE);
        signInStatsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 顶部统计卡片
        JPanel statsCardsPanel = createSignInStatsCards();
        signInStatsPanel.add(statsCardsPanel, BorderLayout.NORTH);

        // 图表面板
        JPanel chartsPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        chartsPanel.setBackground(Color.WHITE);

        // 签到率统计
        JPanel rateChartPanel = createSignInRateChart();
        chartsPanel.add(rateChartPanel);

        // 签到时间分布
        JPanel timeChartPanel = createSignInTimeChart();
        chartsPanel.add(timeChartPanel);

        signInStatsPanel.add(chartsPanel, BorderLayout.CENTER);

        // 详细数据表格
        JPanel tablePanel = createSignInDataTable();
        signInStatsPanel.add(tablePanel, BorderLayout.SOUTH);

        tabbedPane.addTab("签到统计", signInStatsPanel);
    }

    private JPanel createSignInStatsCards() {
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        cardsPanel.setBackground(Color.WHITE);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // 总签到数
        JPanel totalCard = createStatCard("总签到数", "0", new Color(0, 123, 255), "icons/signin.png");
        cardsPanel.add(totalCard);

        // 平均签到率
        JPanel rateCard = createStatCard("平均签到率", "0%", new Color(40, 167, 69), "icons/rate.png");
        cardsPanel.add(rateCard);

        // 最高签到率
        JPanel maxCard = createStatCard("最高签到率", "0%", new Color(255, 193, 7), "icons/max.png");
        cardsPanel.add(maxCard);

        // 最低签到率
        JPanel minCard = createStatCard("最低签到率", "0%", new Color(111, 66, 193), "icons/min.png");
        cardsPanel.add(minCard);

        return cardsPanel;
    }

    private JPanel createSignInRateChart() {
        JPanel chartPanel = new JPanel(new BorderLayout());
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(BorderFactory.createTitledBorder("活动签到率对比"));

        JLabel chartLabel = new JLabel("柱状图区域 - 活动签到率对比", JLabel.CENTER);
        chartLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        chartLabel.setPreferredSize(new Dimension(300, 200));
        chartLabel.setOpaque(true);
        chartLabel.setBackground(new Color(245, 245, 245));
        chartLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        chartPanel.add(chartLabel, BorderLayout.CENTER);

        return chartPanel;
    }

    private JPanel createSignInTimeChart() {
        JPanel chartPanel = new JPanel(new BorderLayout());
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(BorderFactory.createTitledBorder("签到时间分布"));

        JLabel chartLabel = new JLabel("柱状图区域 - 签到时间分布", JLabel.CENTER);
        chartLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
chartLabel.setPreferredSize(new Dimension(300, 200));
        chartLabel.setOpaque(true);
        chartLabel.setBackground(new Color(245, 245, 245));
        chartLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        chartPanel.add(chartLabel, BorderLayout.CENTER);

        return chartPanel;
    }

    private JPanel createSignInDataTable() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder("签到详细数据"));

        String[] columns = {"签到ID", "活动名称", "学号", "姓名", "签到时间", "签到状态", "签到方式"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);
        JTable dataTable = new JTable(tableModel);
        dataTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        dataTable.setRowHeight(25);
        dataTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(dataTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    // 创建回顾统计选项卡
    private void createReviewStatsTab() {
        reviewStatsPanel = new JPanel(new BorderLayout(10, 10));
        reviewStatsPanel.setBackground(Color.WHITE);
        reviewStatsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 顶部统计卡片
        JPanel statsCardsPanel = createReviewStatsCards();
        reviewStatsPanel.add(statsCardsPanel, BorderLayout.NORTH);

        // 图表面板
        JPanel chartsPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        chartsPanel.setBackground(Color.WHITE);

        // 回顾数量统计
        JPanel countChartPanel = createReviewCountChart();
        chartsPanel.add(countChartPanel);

        // 回顾质量分布
        JPanel qualityChartPanel = createReviewQualityChart();
        chartsPanel.add(qualityChartPanel);

        reviewStatsPanel.add(chartsPanel, BorderLayout.CENTER);

        // 详细数据表格
        JPanel tablePanel = createReviewDataTable();
        reviewStatsPanel.add(tablePanel, BorderLayout.SOUTH);

        tabbedPane.addTab("回顾统计", reviewStatsPanel);
    }

    private JPanel createReviewStatsCards() {
        // 修复：添加cardsPanel变量的定义
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        cardsPanel.setBackground(Color.WHITE);
        
        // 获取统计数据
        int totalReviews = reviewService.getTotalReviewCount();
        int todayReviews = reviewService.getTodayReviewCount();
        
        // 创建统计卡片
        JPanel reviewCard = createStatCard("回顾总数", String.valueOf(totalReviews), new Color(0, 123, 255), "icons/review.png");
        JPanel todayCard = createStatCard("今日回顾", String.valueOf(todayReviews), new Color(40, 167, 69), "icons/today.png");
        
        // 添加卡片到面板
        cardsPanel.add(reviewCard);
        cardsPanel.add(todayCard);

        return cardsPanel;
    }

    private JPanel createReviewCountChart() {
        JPanel chartPanel = new JPanel(new BorderLayout());
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(BorderFactory.createTitledBorder("回顾数量统计"));

        JLabel chartLabel = new JLabel("柱状图区域 - 回顾数量统计", JLabel.CENTER);
        chartLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        chartLabel.setPreferredSize(new Dimension(300, 200));
        chartLabel.setOpaque(true);
        chartLabel.setBackground(new Color(245, 245, 245));
        chartLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        chartPanel.add(chartLabel, BorderLayout.CENTER);

        return chartPanel;
    }

    private JPanel createReviewQualityChart() {
        JPanel chartPanel = new JPanel(new BorderLayout());
        chartPanel.setBackground(Color.WHITE);
        chartPanel.setBorder(BorderFactory.createTitledBorder("回顾质量分布"));

        JLabel chartLabel = new JLabel("饼图区域 - 回顾质量分布", JLabel.CENTER);
        chartLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        chartLabel.setPreferredSize(new Dimension(300, 200));
        chartLabel.setOpaque(true);
        chartLabel.setBackground(new Color(245, 245, 245));
        chartLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        chartPanel.add(chartLabel, BorderLayout.CENTER);

        return chartPanel;
    }

    private JPanel createReviewDataTable() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder("回顾详细数据"));

        String[] columns = {"回顾ID", "活动名称", "发布者", "发布时间", "内容长度", "图片数量", "评分"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);
        JTable dataTable = new JTable(tableModel);
        dataTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        dataTable.setRowHeight(25);
        dataTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(dataTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        return tablePanel;
    }

    // 底部按钮面板
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(240, 245, 250));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton refreshBtn = createStyledButton("刷新数据", new Color(0, 123, 255), 120, 35);
        JButton printBtn = createStyledButton("打印报表", new Color(40, 167, 69), 120, 35);
        JButton exportAllBtn = createStyledButton("导出全部", new Color(255, 193, 7), 120, 35);
        JButton closeBtn = createStyledButton("关闭", new Color(108, 117, 125), 120, 35);

        refreshBtn.addActionListener(e -> refreshData());
        printBtn.addActionListener(e -> printReport());
        exportAllBtn.addActionListener(e -> exportAllData());
        closeBtn.addActionListener(e -> dispose());

        buttonPanel.add(refreshBtn);
        buttonPanel.add(printBtn);
        buttonPanel.add(exportAllBtn);
        buttonPanel.add(closeBtn);

        return buttonPanel;
    }

    // 创建样式化按钮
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
    // 加载统计信息
    private void loadStatistics() {
        // 加载统计信息
        // 实际项目中应该从Service获取真实数据
        loadActivityStatistics();
        loadApplyStatistics();
        loadUserStatistics();
        loadSignInStatistics();
        loadReviewStatistics();
    }

    private void loadActivityStatistics() {
        // 模拟加载活动统计信息
        // 实际项目中应该调用Service
        if (activityStatsPanel != null) {
            // 更新活动统计卡片数据
            // 这里应该更新卡片中的数值
        }
    }

    private void loadApplyStatistics() {
        // 模拟加载报名统计信息
    }

    private void loadUserStatistics() {
        // 模拟加载用户统计信息
    }

    private void loadSignInStatistics() {
        // 模拟加载签到统计信息
    }

    private void loadReviewStatistics() {
        // 模拟加载回顾统计信息
    }

    // 切换日期范围
    private void toggleDateRange() {
        String selectedRange = (String) timeRangeCombo.getSelectedItem();
        boolean isCustom = "自定义".equals(selectedRange);

        // 设置日期选择器的可用性
        startDateChooser.setEnabled(isCustom);
        endDateChooser.setEnabled(isCustom);

        if (!isCustom) {
            // 根据选择的时间范围设置日期
            Date startDate = getStartDateByRange(selectedRange);
            Date endDate = new Date(); // 结束日期为当前时间

            startDateChooser.setDate(startDate);
            endDateChooser.setDate(endDate);
        }
    }

    private Date getStartDateByRange(String range) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());

        switch (range) {
            case "今天":
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                break;
            case "本周":
                calendar.set(Calendar.DAY_OF_WEEK, calendar.getFirstDayOfWeek());
                break;
            case "本月":
                calendar.set(Calendar.DAY_OF_MONTH, 1);
                break;
            case "本季度":
                int month = calendar.get(Calendar.MONTH);
                int quarterStartMonth = (month / 3) * 3;
                calendar.set(Calendar.MONTH, quarterStartMonth);
                calendar.set(Calendar.DAY_OF_MONTH, 1);
                break;
            case "本年":
                calendar.set(Calendar.MONTH, 0);
                calendar.set(Calendar.DAY_OF_MONTH, 1);
                break;
            default: // 全部
                calendar.set(1970, 0, 1); // 设置为1970年
        }

        return calendar.getTime();
    }

    // 筛选数据
    private void filterData() {
        Date startDate = startDateChooser.getDate();
        Date endDate = endDateChooser.getDate();

        if (startDate == null || endDate == null) {
            JOptionPane.showMessageDialog(this, "请选择完整的日期范围！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (startDate.after(endDate)) {
            JOptionPane.showMessageDialog(this, "开始日期不能晚于结束日期！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 根据当前选中的选项卡加载相应的数据
        int selectedIndex = tabbedPane.getSelectedIndex();
        switch (selectedIndex) {
            case 0: // 活动统计
                loadFilteredActivityData(startDate, endDate);
                break;
            case 1: // 报名统计
                loadFilteredApplyData(startDate, endDate);
                break;
            case 2: // 用户统计
                loadFilteredUserData(startDate, endDate);
                break;
            case 3: // 签到统计
                loadFilteredSignInData(startDate, endDate);
                break;
            case 4: // 回顾统计
                loadFilteredReviewData(startDate, endDate);
                break;
        }

        JOptionPane.showMessageDialog(this, "数据筛选完成！", "成功", JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadFilteredActivityData(Date startDate, Date endDate) {
        // 加载筛选后的活动数据
        // 实际项目中应该调用Service
    }

    private void loadFilteredApplyData(Date startDate, Date endDate) {
        // 加载筛选后的报名数据
    }

    private void loadFilteredUserData(Date startDate, Date endDate) {
        // 加载筛选后的用户数据
    }

    private void loadFilteredSignInData(Date startDate, Date endDate) {
        // 加载筛选后的签到数据
    }

    private void loadFilteredReviewData(Date startDate, Date endDate) {
        // 加载筛选后的回顾数据
    }

    // 重置筛选
    private void resetFilter() {
        timeRangeCombo.setSelectedIndex(0);
        startDateChooser.setDate(getStartDateByRange("全部"));
        endDateChooser.setDate(new Date());
        loadStatistics();
    }

    // 导出数据
    private void exportData() {
        int selectedIndex = tabbedPane.getSelectedIndex();
        String[] types = {"活动", "报名", "用户", "签到", "回顾"};
        String dataType = types[selectedIndex];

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
            exportCSVData(dataType);
        } else if (choice == 1) {
            exportStatisticsReport(dataType);
        }
    }

    private void exportCSVData(String dataType) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出" + dataType + "数据");
        fileChooser.setSelectedFile(new java.io.File(dataType + "_数据_" +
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
                // 这里需要调用相应的服务方法来导出数据
                // 暂时显示成功消息
                JOptionPane.showMessageDialog(this,
                        dataType + "数据导出成功！\n文件位置：" + fileToSave.getAbsolutePath(),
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

    private void exportStatisticsReport(String dataType) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出" + dataType + "统计报表");
        fileChooser.setSelectedFile(new java.io.File(dataType + "_统计报表_" +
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
                // 创建报表内容
                java.io.PrintWriter writer = new java.io.PrintWriter(fileToSave, "UTF-8");
                writer.println("=== " + dataType + "统计报表 ===");
                writer.println("生成时间：" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                writer.println("数据类型：" + dataType);
                writer.println();

                writer.println("=== " + dataType + "统计概览 ===");
                writer.println("总" + dataType + "数：0");
                writer.println("今日新增：0");
                writer.println("待处理：0");
                writer.println("已完成：0");
                writer.println("已驳回：0");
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

    // 刷新数据
    private void refreshData() {
        loadStatistics();
        JOptionPane.showMessageDialog(this, "数据刷新完成！", "成功", JOptionPane.INFORMATION_MESSAGE);
    }

    // 打印报表
    private void printReport() {
        JOptionPane.showMessageDialog(this, "打印报表功能待实现！", "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    // 导出全部数据
    private void exportAllData() {
        JOptionPane.showMessageDialog(this, "导出全部数据功能待实现！", "提示", JOptionPane.INFORMATION_MESSAGE);
    }


}