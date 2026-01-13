package view;

import entity.User;
import service.SignInService;
import service.ActivityService;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class SignInStatsFrame extends JFrame {
    private User admin;
    private SignInService signInService = new SignInService();
    private ActivityService activityService = new ActivityService();

    // 统计标签
    private JLabel totalSignInsLabel;
    private JLabel todaySignInsLabel;
    private JLabel signedInLabel;
    private JLabel notSignedInLabel;
    private JLabel signInRateLabel;
    private JLabel topActivityLabel;

    public SignInStatsFrame(User admin) {
        this.admin = admin;
        initializeUI();
        loadStatistics();
    }

    private void initializeUI() {
        setTitle("签到统计分析 - " + admin.getUsername());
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

        // 概览统计选项卡
        JPanel overviewPanel = createOverviewPanel();
        tabbedPane.addTab("概览统计", overviewPanel);

        // 详细统计选项卡
        JPanel detailedPanel = createDetailedPanel();
        tabbedPane.addTab("详细统计", detailedPanel);

        // 活动分析选项卡
        JPanel activityPanel = createActivityAnalysisPanel();
        tabbedPane.addTab("活动分析", activityPanel);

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
        JLabel titleLabel = new JLabel("签到统计分析", JLabel.LEFT);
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
        statsPanel.add(createStatCard("总签到数", "0", new Color(0, 123, 255), totalSignInsLabel = new JLabel("0")));
        statsPanel.add(createStatCard("今日签到", "0", new Color(40, 167, 69), todaySignInsLabel = new JLabel("0")));
        statsPanel.add(createStatCard("已签到", "0", new Color(40, 167, 69), signedInLabel = new JLabel("0")));
        statsPanel.add(createStatCard("未签到", "0", new Color(220, 53, 69), notSignedInLabel = new JLabel("0")));
        statsPanel.add(createStatCard("签到率", "0%", new Color(111, 66, 193), signInRateLabel = new JLabel("0%")));
        statsPanel.add(createStatCard("最活跃活动", "无", new Color(255, 193, 7), topActivityLabel = new JLabel("无")));

        overviewPanel.add(statsPanel, BorderLayout.CENTER);

        // 签到方式分布面板
        JPanel methodPanel = createSignInMethodPanel();
        overviewPanel.add(methodPanel, BorderLayout.SOUTH);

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

    private JPanel createSignInMethodPanel() {
        JPanel methodPanel = new JPanel(new BorderLayout());
        methodPanel.setBackground(Color.WHITE);
        methodPanel.setBorder(BorderFactory.createTitledBorder("签到方式分布"));

        JTextArea methodTextArea = new JTextArea();
        methodTextArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        methodTextArea.setEditable(false);
        methodTextArea.setBackground(new Color(248, 249, 250));

        JScrollPane scrollPane = new JScrollPane(methodTextArea);
        scrollPane.setPreferredSize(new Dimension(0, 100));

        // 加载签到方式数据
        Map<String, Integer> methodStats = signInService.getSignInMethodStats();
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : methodStats.entrySet()) {
            sb.append(String.format("%s: %d次\n", entry.getKey(), entry.getValue()));
        }
        if (sb.length() == 0) {
            sb.append("暂无签到方式数据");
        }
        methodTextArea.setText(sb.toString());

        methodPanel.add(scrollPane, BorderLayout.CENTER);
        return methodPanel;
    }

    private JPanel createDetailedPanel() {
        JPanel detailedPanel = new JPanel(new BorderLayout(10, 10));
        detailedPanel.setBackground(Color.WHITE);
        detailedPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("详细签到统计", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 120, 215));

        // 创建表格显示详细统计
        String[] columnNames = {"统计项目", "数值", "占比"};
        Object[][] data = {
                {"总签到数", "0", "100%"},
                {"手动签到", "0", "0%"},
                {"二维码签到", "0", "0%"},
                {"刷卡签到", "0", "0%"},
                {"提前签到", "0", "0%"},
                {"准时签到", "0", "0%"},
                {"迟到签到", "0", "0%"}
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

    private JPanel createActivityAnalysisPanel() {
        JPanel activityPanel = new JPanel(new BorderLayout(10, 10));
        activityPanel.setBackground(Color.WHITE);
        activityPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("活动签到分析", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 120, 215));

        // 活动分析内容
        JTextArea activityTextArea = new JTextArea();
        activityTextArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        activityTextArea.setEditable(false);
        activityTextArea.setText("活动签到分析功能正在开发中...\n\n" +
                "计划功能：\n" +
                "• 各活动签到率对比\n" +
                "• 签到时间分布分析\n" +
                "• 用户签到行为分析\n" +
                "• 签到异常检测");

        JScrollPane scrollPane = new JScrollPane(activityTextArea);
        activityPanel.add(titleLabel, BorderLayout.NORTH);
        activityPanel.add(scrollPane, BorderLayout.CENTER);

        return activityPanel;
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
            int totalSignIns = signInService.getTotalSignInCount();
            int todaySignIns = signInService.getTodaySignInCount();
            int signedIn = signInService.getSignedInCount();
            int notSignedIn = signInService.getNotSignedInCount();

            // 计算签到率
            double signInRate = (totalSignIns + notSignedIn) > 0 ?
                    (double) signedIn / (signedIn + notSignedIn) * 100 : 0;

            // 获取签到方式统计
            Map<String, Integer> methodStats = signInService.getSignInMethodStats();

            // 更新界面显示
            totalSignInsLabel.setText(String.format("%,d", totalSignIns));
            todaySignInsLabel.setText(String.format("%,d", todaySignIns));
            signedInLabel.setText(String.format("%,d", signedIn));
            notSignedInLabel.setText(String.format("%,d", notSignedIn));
            signInRateLabel.setText(String.format("%.1f%%", signInRate));

            // 获取最活跃活动
            List<Map<String, Object>> topActivities = signInService.getTopActivitiesBySignIn(1);
            if (!topActivities.isEmpty()) {
                Map<String, Object> topActivity = topActivities.get(0);
                topActivityLabel.setText(topActivity.get("activityName") + " (" + topActivity.get("signInCount") + "人)");
            } else {
                topActivityLabel.setText("无");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载统计数据失败: " + e.getMessage(),
                    "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportReport() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出签到统计报表");
        fileChooser.setFileFilter(new FileNameExtensionFilter("文本文件 (*.txt)", "txt"));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".txt")) {
                fileToSave = new File(fileToSave.getParent(), fileToSave.getName() + ".txt");
            }

            try (FileWriter writer = new FileWriter(fileToSave)) {
                // 写入报表内容
                writer.write("=== 签到统计报表 ===\n");
                writer.write("生成时间: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "\n\n");

                writer.write("概览统计:\n");
                writer.write(String.format("总签到数: %s\n", totalSignInsLabel.getText()));
                writer.write(String.format("今日签到: %s\n", todaySignInsLabel.getText()));
                writer.write(String.format("已签到: %s\n", signedInLabel.getText()));
                writer.write(String.format("未签到: %s\n", notSignedInLabel.getText()));
                writer.write(String.format("签到率: %s\n\n", signInRateLabel.getText()));

                writer.write("签到方式分布:\n");
                Map<String, Integer> methodStats = signInService.getSignInMethodStats();
                for (Map.Entry<String, Integer> entry : methodStats.entrySet()) {
                    writer.write(String.format("%s: %d次\n", entry.getKey(), entry.getValue()));
                }

                JOptionPane.showMessageDialog(this, "报表导出成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "导出失败: " + e.getMessage(),
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}