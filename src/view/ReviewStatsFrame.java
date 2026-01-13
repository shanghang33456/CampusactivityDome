package view;

import entity.User;
import service.ActivityReviewService;
import javax.swing.*;
import java.awt.*;
import java.util.Map;

/**
 * 回顾统计界面
 * 显示回顾数据的统计信息和图表
 */
public class ReviewStatsFrame extends JFrame {
    private User currentUser;
    private ActivityReviewService reviewService = new ActivityReviewService();

    public ReviewStatsFrame(User user) {
        this.currentUser = user;
        initializeUI();
        loadStatistics();
    }

    private void initializeUI() {
        setTitle("回顾统计 - " + currentUser.getUsername());
        setSize(900, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 标题面板
        JPanel titlePanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("回顾统计概览", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setForeground(new Color(30, 41, 59));
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // 统计卡片面板
        JPanel statsPanel = createStatsPanel();
        JScrollPane scrollPane = new JScrollPane(statsPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel);
    }

    private JPanel createStatsPanel() {
        // 修复：确保statsPanel变量被正确定义
        JPanel statsPanel = new JPanel();
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
        statsPanel.setBackground(Color.WHITE);
        
        // 添加统计组件
        statsPanel.add(createBasicStatsPanel());
        statsPanel.add(Box.createVerticalStrut(15));
        
        // 删除或注释掉评分相关的组件，因为评分功能已移除
        // statsPanel.add(createRatingDistributionPanel());
        // statsPanel.add(Box.createVerticalStrut(15));
        
        statsPanel.add(createPopularReviewsPanel());
        statsPanel.add(Box.createVerticalStrut(15));
        statsPanel.add(createHighQualityReviewsPanel());
        
        return statsPanel;
    }
    
    private JPanel createBasicStatsPanel() {
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        statsPanel.setBackground(Color.WHITE);
        
        // 获取统计数据
        int totalReviews = reviewService.getTotalReviewCount();
        int todayReviews = reviewService.getTodayReviewCount();
        int publishedReviews = reviewService.getReviewCountByStatus("已发布");
        int pendingReviews = reviewService.getReviewCountByStatus("待审核");
        int rejectedReviews = reviewService.getReviewCountByStatus("已驳回");
        
        // 修复：为createStatCard方法添加颜色参数
        statsPanel.add(createStatCard("📊", "总回顾数", String.valueOf(totalReviews), new Color(0, 123, 255)));
        statsPanel.add(createStatCard("📅", "今日新增", String.valueOf(todayReviews), new Color(40, 167, 69)));
        statsPanel.add(createStatCard("✅", "已发布", String.valueOf(publishedReviews), new Color(111, 66, 193)));
        statsPanel.add(createStatCard("⏳", "待审核", String.valueOf(pendingReviews), new Color(255, 193, 7)));
        statsPanel.add(createStatCard("❌", "已驳回", String.valueOf(rejectedReviews), new Color(220, 53, 69)));
        
        return statsPanel;
    }

    private JPanel createStatCard(String icon, String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235)),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        card.setBackground(Color.WHITE);

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        headerPanel.setBackground(Color.WHITE);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        iconLabel.setForeground(color);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        titleLabel.setForeground(new Color(75, 85, 99));

        headerPanel.add(iconLabel);
        headerPanel.add(titleLabel);

        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        valueLabel.setForeground(color);

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    // 移除createRatingDistributionPanel方法
    private JPanel createRatingDistributionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("评分分布"));

        Map<Integer, Integer> distribution = reviewService.getOverallRatingDistribution();
        JPanel distributionPanel = new JPanel(new GridLayout(1, 5, 10, 0));

        for (int i = 1; i <= 5; i++) {
            int count = distribution.getOrDefault(i, 0);
            JPanel ratingPanel = new JPanel(new BorderLayout());
            ratingPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

            JLabel starsLabel = new JLabel("⭐".repeat(i), JLabel.CENTER);
            starsLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));

            JLabel countLabel = new JLabel(String.valueOf(count), JLabel.CENTER);
            countLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));

            ratingPanel.add(starsLabel, BorderLayout.NORTH);
            ratingPanel.add(countLabel, BorderLayout.CENTER);

            distributionPanel.add(ratingPanel);
        }

        panel.add(distributionPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createPopularReviewsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("热门回顾"));

        JTextArea textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        textArea.setText("热门回顾功能正在开发中...");

        JScrollPane scrollPane = new JScrollPane(textArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createHighQualityReviewsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("高质量回顾"));

        JTextArea textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        textArea.setText("高质量回顾功能正在开发中...");

        JScrollPane scrollPane = new JScrollPane(textArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadStatistics() {
        // 统计数据已经在创建面板时加载
    }
}