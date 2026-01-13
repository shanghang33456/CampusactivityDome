package view;

import entity.User;
import service.ApplyService;
import service.ActivityService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class ClubApplyStatsFrame extends JFrame {
    private User clubUser;
    private ApplyService applyService = new ApplyService();
    private ActivityService activityService = new ActivityService();

    // 统计标签
    private JLabel totalAppliesLabel;
    private JLabel todayAppliesLabel;
    private JLabel pendingAppliesLabel;
    private JLabel approvedAppliesLabel;
    private JLabel rejectedAppliesLabel;
    private JLabel approvalRateLabel;

    public ClubApplyStatsFrame(User clubUser) {
        this.clubUser = clubUser;
        initializeUI();
        loadStatistics();
    }

    private void initializeUI() {
        setTitle("社团报名统计 - " + clubUser.getClubname());
        setSize(900, 600);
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

        // 中心内容面板
        JPanel contentPanel = createContentPanel();
        mainPanel.add(contentPanel, BorderLayout.CENTER);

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
        JLabel titleLabel = new JLabel("社团报名统计分析", JLabel.LEFT);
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

    private JPanel createContentPanel() {
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 统计卡片面板
        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        statsPanel.setBackground(Color.WHITE);

        // 创建统计卡片
        statsPanel.add(createStatCard("总报名数", "0", new Color(0, 123, 255), totalAppliesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("今日新增", "0", new Color(40, 167, 69), todayAppliesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("待审核", "0", new Color(255, 193, 7), pendingAppliesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("已通过", "0", new Color(40, 167, 69), approvedAppliesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("已驳回", "0", new Color(220, 53, 69), rejectedAppliesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("通过率", "0%", new Color(111, 66, 193), approvalRateLabel = new JLabel("0%")));

        contentPanel.add(statsPanel, BorderLayout.NORTH);

        // 热门活动面板
        JPanel popularPanel = createPopularActivitiesPanel();
        contentPanel.add(popularPanel, BorderLayout.CENTER);

        return contentPanel;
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
        scrollPane.setPreferredSize(new Dimension(0, 150));

        // 加载热门活动数据
        List<Map<String, Object>> popularActivities = applyService.getClubPopularActivities(clubUser.getUserid(), 5);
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

    private JPanel createActionPanel() {
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        actionPanel.setBackground(new Color(240, 245, 250));

        JButton refreshBtn = createStyledButton("刷新数据", new Color(0, 123, 255), 120, 35);
        JButton exportBtn = createStyledButton("导出数据", new Color(40, 167, 69), 120, 35);
        JButton closeBtn = createStyledButton("关闭", new Color(108, 117, 125), 100, 35);

        actionPanel.add(refreshBtn);
        actionPanel.add(exportBtn);
        actionPanel.add(closeBtn);

        // 事件处理
        refreshBtn.addActionListener(e -> loadStatistics());
        exportBtn.addActionListener(e -> exportData());
        closeBtn.addActionListener(e -> dispose());

        return actionPanel;
    }

    private void loadStatistics() {
        try {
            Map<String, Object> stats = applyService.getClubApplyStatistics(clubUser.getUserid());

            // 更新统计标签
            totalAppliesLabel.setText(String.format("%,d", (int) stats.get("total")));
            todayAppliesLabel.setText(String.format("%,d", (int) stats.get("today")));
            pendingAppliesLabel.setText(String.format("%,d", (int) stats.get("pending")));
            approvedAppliesLabel.setText(String.format("%,d", (int) stats.get("approved")));
            rejectedAppliesLabel.setText(String.format("%,d", (int) stats.get("rejected")));
            approvalRateLabel.setText(String.format("%.1f%%", (double) stats.get("approvalRate")));

            // 更新热门活动数据
            updatePopularActivities();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "加载统计数据失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void updatePopularActivities() {
        // 这里实现更新热门活动数据的逻辑
        // 暂时留空，后续可以根据需要实现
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

    private void exportData() {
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
        fileChooser.setDialogTitle("导出报名数据");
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
        fileChooser.setDialogTitle("导出统计报表");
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




}