package view;
// 报名统计主界面
import entity.User;
import service.ApplyService;
import service.ActivityService;
import service.UserService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class ApplyStatsFrame extends JFrame {
    private User admin;
    private ApplyService applyService = new ApplyService();
    private ActivityService activityService = new ActivityService();
    private UserService userService = new UserService();

    // 统计标签
    private JLabel totalAppliesLabel;
    private JLabel todayAppliesLabel;
    private JLabel pendingAppliesLabel;
    private JLabel approvedAppliesLabel;
    private JLabel rejectedAppliesLabel;
    private JLabel avgApplyRateLabel;
    private JLabel topActivityLabel;

    public ApplyStatsFrame(User admin) {
        this.admin = admin;
        initializeUI();
        loadStatistics();
    }

    private void initializeUI() {
        setTitle("报名统计 - " + admin.getUsername());
        setSize(900, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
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

        // 概览选项卡
        JPanel overviewPanel = createOverviewPanel();
        tabbedPane.addTab("概览统计", overviewPanel);

        // 详细统计选项卡
        JPanel detailedPanel = createDetailedPanel();
        tabbedPane.addTab("详细统计", detailedPanel);

        // 趋势分析选项卡
        JPanel trendPanel = createTrendPanel();
        tabbedPane.addTab("趋势分析", trendPanel);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // 底部操作面板
        JPanel actionPanel = createActionPanel();
        mainPanel.add(actionPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(240, 245, 250));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // 标题
        JLabel titleLabel = new JLabel("报名统计分析", JLabel.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 120, 215));

        // 更新时间
        JLabel updateLabel = new JLabel("最后更新: " +
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        updateLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        updateLabel.setForeground(Color.GRAY);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(updateLabel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createOverviewPanel() {
        JPanel overviewPanel = new JPanel(new BorderLayout(10, 10));
        overviewPanel.setBackground(Color.WHITE);
        overviewPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 统计卡片面板
        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        statsPanel.setBackground(Color.WHITE);

        // 创建统计卡片
        statsPanel.add(createStatCard("总报名数", "0", new Color(0, 123, 255), totalAppliesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("今日新增", "0", new Color(40, 167, 69), todayAppliesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("待审核", "0", new Color(255, 193, 7), pendingAppliesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("已通过", "0", new Color(40, 167, 69), approvedAppliesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("已驳回", "0", new Color(220, 53, 69), rejectedAppliesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("平均通过率", "0%", new Color(111, 66, 193), avgApplyRateLabel = new JLabel("0%")));

        overviewPanel.add(statsPanel, BorderLayout.CENTER);

        // 热门活动面板
        JPanel popularPanel = createPopularActivitiesPanel();
        overviewPanel.add(popularPanel, BorderLayout.SOUTH);

        return overviewPanel;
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
        valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 28));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createPopularActivitiesPanel() {
        JPanel popularPanel = new JPanel(new BorderLayout());
        popularPanel.setBackground(Color.WHITE);
        popularPanel.setBorder(BorderFactory.createTitledBorder("热门活动（按报名人数）"));

        JTextArea popularTextArea = new JTextArea();
        popularTextArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        popularTextArea.setEditable(false);
        popularTextArea.setBackground(new Color(248, 249, 250));

        JScrollPane scrollPane = new JScrollPane(popularTextArea);
        scrollPane.setPreferredSize(new Dimension(0, 120));

        // 加载热门活动数据
        List<Map<String, Object>> popularActivities = applyService.getPopularActivities(5);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < popularActivities.size(); i++) {
            Map<String, Object> activity = popularActivities.get(i);
            sb.append(String.format("%d. %s - %d人报名\n",
                    i + 1,
                    activity.get("activityName"),
                    activity.get("applyCount")));
        }
        if (sb.length() == 0) {
            sb.append("暂无热门活动数据");
        }
        popularTextArea.setText(sb.toString());

        popularPanel.add(scrollPane, BorderLayout.CENTER);
        return popularPanel;
    }

    private JPanel createDetailedPanel() {
        JPanel detailedPanel = new JPanel(new BorderLayout(10, 10));
        detailedPanel.setBackground(Color.WHITE);
        detailedPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("详细报名统计", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 120, 215));

        // 创建表格显示详细统计
        String[] columnNames = {"统计项目", "数值", "占比"};
        Object[][] data = {
                {"总报名数", "0", "100%"},
                {"待审核", "0", "0%"},
                {"已通过", "0", "0%"},
                {"已驳回", "0", "0%"},
                {"今日新增", "0", "-"},
                {"本周新增", "0", "-"}
        };

        JTable statsTable = new JTable(data, columnNames);
        statsTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statsTable.setRowHeight(30);
        statsTable.setEnabled(false);

        JScrollPane tableScrollPane = new JScrollPane(statsTable);
        detailedPanel.add(titleLabel, BorderLayout.NORTH);
        detailedPanel.add(tableScrollPane, BorderLayout.CENTER);

        return detailedPanel;
    }

    private JPanel createTrendPanel() {
        JPanel trendPanel = new JPanel(new BorderLayout(10, 10));
        trendPanel.setBackground(Color.WHITE);
        trendPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("报名趋势分析", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 120, 215));

        // 趋势分析内容
        JTextArea trendTextArea = new JTextArea();
        trendTextArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        trendTextArea.setEditable(false);
        trendTextArea.setText("报名趋势分析功能正在开发中...\n\n" +
                "计划功能：\n" +
                "• 近30天报名趋势图表\n" +
                "• 各活动报名对比\n" +
                "• 用户活跃度分析\n" +
                "• 报名高峰期统计");

        JScrollPane scrollPane = new JScrollPane(trendTextArea);
        trendPanel.add(titleLabel, BorderLayout.NORTH);
        trendPanel.add(scrollPane, BorderLayout.CENTER);

        return trendPanel;
    }

    private JPanel createActionPanel() {
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        actionPanel.setBackground(new Color(240, 245, 250));

        JButton refreshBtn = createStyledButton("刷新数据", new Color(0, 123, 255), 120, 35);
        JButton exportBtn = createStyledButton("导出报表", new Color(40, 167, 69), 120, 35);
        JButton closeBtn = createStyledButton("关闭", new Color(108, 117, 125), 120, 35);

        refreshBtn.addActionListener(e -> loadStatistics());
        exportBtn.addActionListener(e -> exportReport());
        closeBtn.addActionListener(e -> dispose());

        actionPanel.add(refreshBtn);
        actionPanel.add(exportBtn);
        actionPanel.add(closeBtn);

        return actionPanel;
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

    private void loadStatistics() {
        try {
            // 获取统计数据
            int totalApplies = applyService.getTotalApplyCount();
            int todayApplies = applyService.getTodayApplyCount();
            int pendingApplies = applyService.getApplyCountByStatus("待审核");
            int approvedApplies = applyService.getApplyCountByStatus("通过");
            int rejectedApplies = applyService.getApplyCountByStatus("驳回");

            // 计算通过率
            double passRate = totalApplies > 0 ? (double) approvedApplies / totalApplies * 100 : 0;

            // 更新界面显示
            totalAppliesLabel.setText(String.format("%,d", totalApplies));
            todayAppliesLabel.setText(String.format("%,d", todayApplies));
            pendingAppliesLabel.setText(String.format("%,d", pendingApplies));
            approvedAppliesLabel.setText(String.format("%,d", approvedApplies));
            rejectedAppliesLabel.setText(String.format("%,d", rejectedApplies));
            avgApplyRateLabel.setText(String.format("%.1f%%", passRate));

            // 更新热门活动
            updatePopularActivities();

            JOptionPane.showMessageDialog(this, "数据刷新成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "数据刷新失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updatePopularActivities() {
        // 这里可以添加更新热门活动面板的逻辑
    }

    private void exportReport() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出报名统计报表");
        fileChooser.setSelectedFile(new java.io.File("报名统计报表_" +
                new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".txt"));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            java.io.File fileToSave = fileChooser.getSelectedFile();
            try {
                // 简单的文本导出
                java.io.PrintWriter writer = new java.io.PrintWriter(fileToSave, "UTF-8");
                writer.println("校园活动报名系统 - 报名统计报表");
                writer.println("生成时间：" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                writer.println("管理员：" + admin.getUsername());
                writer.println();
                writer.println("=== 报名统计概览 ===");
                writer.println("总报名数：" + totalAppliesLabel.getText());
                writer.println("今日新增：" + todayAppliesLabel.getText());
                writer.println("待审核：" + pendingAppliesLabel.getText());
                writer.println("已通过：" + approvedAppliesLabel.getText());
                writer.println("已驳回：" + rejectedAppliesLabel.getText());
                writer.println("平均通过率：" + avgApplyRateLabel.getText());
                writer.close();

                JOptionPane.showMessageDialog(this, "报表导出成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "导出失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }


}