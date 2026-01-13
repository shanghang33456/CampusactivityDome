package view;

import entity.User;
import service.ActivityService;
import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * 现代化活动统计界面
 * 采用卡片式设计，包含图标和渐变效果
 */
public class SimpleStatsFrame extends JFrame {
    private User currentUser;
    private ActivityService activityService = new ActivityService();

    // 使用Map来存储卡片引用，便于更新
    private Map<String, JLabel> statCards = new HashMap<>();

    public SimpleStatsFrame(User user) {
        this.currentUser = user;
        initializeUI();
        loadStatistics();
    }

    private void initializeUI() {
        setTitle("活动统计 - " + currentUser.getUsername());
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        // 主面板 - 使用渐变背景
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(248, 250, 252),
                    0, getHeight(), new Color(241, 245, 249)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // 标题面板
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("活动统计概览", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 28));
        titleLabel.setForeground(new Color(30, 41, 59));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JLabel subtitleLabel = new JLabel("实时监控校园活动数据动态", JLabel.CENTER);
        subtitleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 116, 139));
        
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(subtitleLabel, BorderLayout.CENTER);

        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // 统计卡片面板
        JPanel statsPanel = createModernStatsPanel();
        mainPanel.add(statsPanel, BorderLayout.CENTER);

        // 底部按钮面板
        JPanel buttonPanel = createModernButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createModernStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(3, 2, 12, 12)); // 进一步减小间距
        statsPanel.setOpaque(false);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0)); // 优化内边距

        // 总活动数卡片
        JPanel totalCard = createModernStatCard("📋", "总活动数", "0", 
            new Color(59, 130, 246), new Color(37, 99, 235));
        statsPanel.add(totalCard);

        // 今日新增卡片
        JPanel todayCard = createModernStatCard("🆕", "今日新增", "0", 
            new Color(16, 185, 129), new Color(5, 150, 105));
        statsPanel.add(todayCard);

        // 待审核卡片
        JPanel pendingCard = createModernStatCard("⏳", "待审核", "0", 
            new Color(245, 158, 11), new Color(217, 119, 6));
        statsPanel.add(pendingCard);

        // 报名中卡片
        JPanel approvedCard = createModernStatCard("✅", "报名中", "0", 
            new Color(14, 165, 233), new Color(2, 132, 199));
        statsPanel.add(approvedCard);

        // 已结束卡片
        JPanel finishedCard = createModernStatCard("🏁", "已结束", "0", 
            new Color(100, 116, 139), new Color(71, 85, 105));
        statsPanel.add(finishedCard);

        // 刷新按钮卡片
        JPanel refreshCard = createModernRefreshCard();
        statsPanel.add(refreshCard);

        return statsPanel;
    }

    private JPanel createModernStatCard(String icon, String title, String value, Color primaryColor, Color darkColor) {
        JPanel card = new JPanel(new BorderLayout(0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // 渐变背景
                GradientPaint gradient = new GradientPaint(
                    0, 0, Color.WHITE,
                    0, getHeight(), new Color(248, 250, 252)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                
                // 边框 - 使用更细的线条
                g2d.setColor(new Color(229, 231, 235));
                g2d.setStroke(new BasicStroke(0.8f)); // 边框粗细
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);
                
                // 顶部彩色条
                g2d.setColor(primaryColor);
                g2d.fillRoundRect(0, 2, getWidth() - 4, 2, 12, 12); // 更细的彩色条
            }
        };
        card.setPreferredSize(new Dimension(180, 100)); // 卡片尺寸
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 20, 20)); // 增大顶部内边距

        // 图标和标题面板 - 简化布局
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 8, 0)); // 增大顶部内边距，向下移动图标和标题
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14)); // 图标字体
        iconLabel.setForeground(primaryColor);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 12)); // 标题字体
        titleLabel.setForeground(new Color(55, 65, 81));
        
        headerPanel.add(iconLabel);
        headerPanel.add(titleLabel);

        // 数值面板 - 调整间距
        JPanel valuePanel = new JPanel(new BorderLayout());
        valuePanel.setOpaque(false);
        valuePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0)); // 减小顶部间距，让数字更靠近图标
        
        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 20)); // 数字字体
        valueLabel.setForeground(primaryColor);
        
        valuePanel.add(valueLabel, BorderLayout.CENTER);

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(valuePanel, BorderLayout.CENTER);

        // 添加悬停效果
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });

        // 将数值标签存储到Map中，便于后续更新
        statCards.put(title, valueLabel);

        return card;
    }

    private JPanel createModernRefreshCard() {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(249, 250, 251),
                    0, getHeight(), new Color(243, 244, 246)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                
                // 边框 - 使用更细的线条
                g2d.setColor(new Color(229, 231, 235));
                g2d.setStroke(new BasicStroke(0.8f)); // 边框粗细
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12); // 向内偏移
            }
        };
        card.setPreferredSize(new Dimension(180, 100)); // 统一卡片尺寸
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); // 内边距

        JButton refreshBtn = new JButton("刷新数据");
        refreshBtn.setFont(new Font("微软雅黑", Font.BOLD, 14)); // 按钮字体
        refreshBtn.setBackground(new Color(59, 130, 246));
        refreshBtn.setForeground(Color.BLACK);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0)); // 调整按钮内边距
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // 按钮悬停效果
        refreshBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                refreshBtn.setBackground(new Color(37, 99, 235));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                refreshBtn.setBackground(new Color(59, 130, 246));
            }
        });

        refreshBtn.addActionListener(e -> loadStatistics());

        card.add(refreshBtn, BorderLayout.CENTER);

        return card;
    }

    private JPanel createModernButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton closeBtn = new JButton("关闭");
        closeBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        closeBtn.setBackground(new Color(100, 116, 139));
        closeBtn.setForeground(Color.black);
        closeBtn.setFocusPainted(false);
        closeBtn.setPreferredSize(new Dimension(120, 40));
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> dispose());

        buttonPanel.add(closeBtn);

        return buttonPanel;
    }

    private void loadStatistics() {
        try {
            Map<String, Object> stats = activityService.getSimpleActivityStats();

            // 更新统计卡片数据 - 使用Map直接更新
            updateStatCard("总活动数", formatNumber(stats.get("totalActivities")));
            updateStatCard("今日新增", formatNumber(stats.get("todayActivities")));
            updateStatCard("待审核", formatNumber(stats.get("pendingActivities")));
            updateStatCard("报名中", formatNumber(stats.get("approvedActivities")));
            updateStatCard("已结束", formatNumber(stats.get("finishedActivities")));

            // 显示成功提示
            JOptionPane.showMessageDialog(this, "✅ 数据已成功更新！", "刷新成功", 
                JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "❌ 数据加载失败：" + e.getMessage(),
                    "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String formatNumber(Object number) {
        if (number == null) return "0";
        try {
            int value = Integer.parseInt(number.toString());
            return String.format("%,d", value);
        } catch (NumberFormatException e) {
            return number.toString();
        }
    }

    private void updateStatCard(String title, String value) {
        JLabel valueLabel = statCards.get(title);
        if (valueLabel != null) {
            valueLabel.setText(value);
        }
    }
}