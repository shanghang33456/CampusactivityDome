package view;
// 活动详情对话框
import entity.Activity;
import entity.User;
import entity.ActivityReview;
import service.ActivityService;
import service.ApplyService;
import service.SignInService;
import service.ActivityReviewService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.io.File;
import java.util.List;

public class ActivityDetailDialog extends JDialog {
    private Activity activity;
    private User currentUser;
    private ActivityService activityService;
    private ApplyService applyService;
    private SignInService signInService;
    private ActivityReviewService reviewService;
    private JLabel imageLabel;
    
    public ActivityDetailDialog(Activity activity, User currentUser) {
        this.activity = activity;
        this.currentUser = currentUser;
        this.activityService = new ActivityService();
        this.applyService = new ApplyService();
        this.signInService = new SignInService();
        this.reviewService = new ActivityReviewService();
        
        initUI();
        setupDialog();
    }
    
    private void initUI() {
        setTitle("活动详情 - " + activity.getActivityName());
        setSize(600, 500);
        setLocationRelativeTo(null);
        setModal(true);
        
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("微软雅黑", Font.BOLD, 12));
        
        // 基本信息选项卡
        JPanel basicInfoPanel = createBasicInfoPanel();
        tabbedPane.addTab("基本信息", basicInfoPanel);
        
        // 报名情况选项卡
        JPanel applyPanel = createApplyInfoPanel();
        tabbedPane.addTab("报名情况", applyPanel);
        
        // 签到情况选项卡
        JPanel signInPanel = createSignInInfoPanel();
        tabbedPane.addTab("签到情况", signInPanel);
        
        // 活动回顾选项卡（只有已结束的活动才显示）
        if ("已结束".equals(activity.getStatus())) {
            JPanel reviewPanel = createReviewInfoPanel();
            tabbedPane.addTab("活动回顾", reviewPanel);
        }
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeBtn = new JButton("关闭");
        closeBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        buttonPanel.add(closeBtn);
        
        setLayout(new BorderLayout());
        add(tabbedPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void setupDialog() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
    
    private JPanel createBasicInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 添加图片显示（如果有图片）
        if (activity.getImageName() != null && !activity.getImageName().isEmpty()) {
            try {
                // 构建正确的图片路径
                String imagePath = "images/activity/" + activity.getImageName();
                File imageFile = new File(imagePath);
                
                if (imageFile.exists()) {
                    ImageIcon originalIcon = new ImageIcon(imageFile.getAbsolutePath());
                    Image scaledImage = originalIcon.getImage().getScaledInstance(300, 200, Image.SCALE_SMOOTH);
                    JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
                    imageLabel.setHorizontalAlignment(JLabel.CENTER);
                    imageLabel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
                    
                    gbc.gridx = 0;
                    gbc.gridy = 0;
                    gbc.gridwidth = 2;
                    gbc.fill = GridBagConstraints.CENTER;
                    panel.add(imageLabel, gbc);
                    
                    gbc.gridwidth = 1;
                    gbc.fill = GridBagConstraints.HORIZONTAL;
                    gbc.gridy++;
                } else {
                    // 图片文件不存在
                    JLabel errorLabel = new JLabel("图片文件不存在: " + imagePath);
                    errorLabel.setHorizontalAlignment(JLabel.CENTER);
                    errorLabel.setForeground(Color.RED);
                    errorLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
                    
                    gbc.gridx = 0;
                    gbc.gridy = 0;
                    gbc.gridwidth = 2;
                    gbc.fill = GridBagConstraints.CENTER;
                    panel.add(errorLabel, gbc);
                    
                    gbc.gridwidth = 1;
                    gbc.fill = GridBagConstraints.HORIZONTAL;
                    gbc.gridy++;
                }
            } catch (Exception e) {
                JLabel errorLabel = new JLabel("图片加载失败: " + e.getMessage());
                errorLabel.setHorizontalAlignment(JLabel.CENTER);
                errorLabel.setForeground(Color.RED);
                errorLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
                
                gbc.gridx = 0;
                gbc.gridy = 0;
                gbc.gridwidth = 2;
                gbc.fill = GridBagConstraints.CENTER;
                panel.add(errorLabel, gbc);
                
                gbc.gridwidth = 1;
                gbc.fill = GridBagConstraints.HORIZONTAL;
                gbc.gridy++;
            }
        }
        
        // 添加基本信息
        addInfoRow(panel, gbc, "活动ID:", String.valueOf(activity.getActivityId()));
        addInfoRow(panel, gbc, "活动名称:", activity.getActivityName());
        addInfoRow(panel, gbc, "发布者:", activity.getPublisherName() != null ? activity.getPublisherName() : "未知");
        addInfoRow(panel, gbc, "活动时间:", new SimpleDateFormat("yyyy-MM-dd HH:mm").format(activity.getActivityTime()));
        addInfoRow(panel, gbc, "活动地点:", activity.getLocation());
        addInfoRow(panel, gbc, "活动状态:", activity.getStatus());
        addInfoRow(panel, gbc, "报名截止:", new SimpleDateFormat("yyyy-MM-dd HH:mm").format(activity.getDeadline()));
        addInfoRow(panel, gbc, "人数上限:", String.valueOf(activity.getMaxParticipants()));
        addInfoRow(panel, gbc, "报名范围:", activity.getScope());
        addInfoRow(panel, gbc, "创建时间:", new SimpleDateFormat("yyyy-MM-dd HH:mm").format(activity.getCreateTime()));
        
        return panel;
    }
    
    private void addInfoRow(JPanel panel, GridBagConstraints gbc, String label, String value) {
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("微软雅黑", Font.BOLD, 12));
        labelComp.setForeground(Color.DARK_GRAY);
        
        JLabel valueComp = new JLabel(value != null ? value : "无");
        valueComp.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        
        gbc.gridx = 0;
        gbc.weightx = 0.3;
        panel.add(labelComp, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(valueComp, gbc);
        
        gbc.gridy++;
    }
    
    private JPanel createApplyInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 统计信息
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        
        // 获取报名统计信息
        int totalApplies = applyService.getActivityApplyCount(activity.getActivityId());
        int approvedApplies = applyService.getApprovedApplyCount(activity.getActivityId());
        int pendingApplies = applyService.getApplyCountByStatus("待审核");
        
        statsPanel.add(createMiniCard("总报名数", String.valueOf(totalApplies), new Color(0, 123, 255)));
        statsPanel.add(createMiniCard("已通过", String.valueOf(approvedApplies), new Color(40, 167, 69)));
        statsPanel.add(createMiniCard("待审核", String.valueOf(pendingApplies), new Color(255, 193, 7)));
        
        // 报名列表
        String[] columns = {"学号", "姓名", "报名时间", "状态"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        table.setRowHeight(25);
        
        // 加载报名数据
        loadApplyData(tableModel);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("报名列表"));
        
        panel.add(statsPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createSignInInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 统计信息
        JPanel statsPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        
        // 获取签到统计信息
        int totalSignIns = signInService.getActivitySignInCount(activity.getActivityId());
        int approvedApplies = applyService.getApprovedApplyCount(activity.getActivityId());
        double signInRate = approvedApplies > 0 ? (double) totalSignIns / approvedApplies * 100 : 0;
        
        statsPanel.add(createMiniCard("总签到数", String.valueOf(totalSignIns), new Color(0, 123, 255)));
        statsPanel.add(createMiniCard("签到率", String.format("%.1f%%", signInRate), new Color(40, 167, 69)));
        
        // 签到列表
        String[] columns = {"学号", "姓名", "签到时间"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        table.setRowHeight(25);
        
        // 加载签到数据
        loadSignInData(tableModel);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("签到列表"));
        
        panel.add(statsPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createReviewInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 统计信息
        JPanel statsPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        
        // 获取回顾统计信息
        int totalReviews = reviewService.getActivityReviewCount(activity.getActivityId());
        int publishedReviews = reviewService.getReviewCountByStatus("已发布");
        
        statsPanel.add(createMiniCard("总回顾数", String.valueOf(totalReviews), new Color(111, 66, 193)));
        statsPanel.add(createMiniCard("已发布", String.valueOf(publishedReviews), new Color(40, 167, 69)));
        
        // 回顾列表
        String[] columns = {"标题", "发布者", "发布时间", "操作"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        table.setRowHeight(25);
        
        // 加载回顾数据
        loadReviewData(tableModel);
        
        // 添加表格渲染器，为操作列添加按钮
        table.getColumnModel().getColumn(3).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(3).setCellEditor(new ButtonEditor(table));
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("活动回顾列表"));
        
        panel.add(statsPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void loadReviewData(DefaultTableModel tableModel) {
        // 获取该活动的所有已发布回顾
        List<ActivityReview> reviews = reviewService.getReviewsByActivity(activity.getActivityId());
        
        for (ActivityReview review : reviews) {
            Object[] row = {
                review.getTitle(),
                review.getPublisherName() != null ? review.getPublisherName() : "未知",
                new SimpleDateFormat("yyyy-MM-dd HH:mm").format(review.getCreateTime()),
                "查看详情"
            };
            tableModel.addRow(row);
        }
    }
    
    private void loadApplyData(DefaultTableModel tableModel) {
        // ...
    }
    
    private void loadSignInData(DefaultTableModel tableModel) {
        // ...
    }
    
    private JPanel createMiniCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        titleLabel.setForeground(Color.DARK_GRAY);
        
        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        valueLabel.setForeground(color);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    // 按钮渲染器
    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            setFont(new Font("微软雅黑", Font.PLAIN, 10));
            setBackground(new Color(0, 123, 255));
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setPreferredSize(new Dimension(60, 20));
            return this;
        }
    }
    
    // 按钮编辑器
    class ButtonEditor extends javax.swing.AbstractCellEditor implements javax.swing.table.TableCellEditor {
        private JButton button;
        private int currentRow;
        
        public ButtonEditor(JTable table) {
            button = new JButton("查看详情");
            button.setFont(new Font("微软雅黑", Font.PLAIN, 10));
            button.setBackground(new Color(0, 123, 255));
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setPreferredSize(new Dimension(60, 20));
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            button.addActionListener(e -> {
                fireEditingStopped();
                showReviewDetail(currentRow);
            });
        }
        
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            currentRow = row;
            return button;
        }
        
        @Override
        public Object getCellEditorValue() {
            return "查看详情";
        }
        
        private void showReviewDetail(int row) {
            // 获取该行的回顾数据
            List<ActivityReview> reviews = reviewService.getReviewsByActivity(activity.getActivityId());
            if (row >= 0 && row < reviews.size()) {
                ActivityReview review = reviews.get(row);
                showReviewDetailDialog(review);
            }
        }
    }
    
    private void showReviewDetailDialog(ActivityReview review) {
        JDialog detailDialog = new JDialog(this, "回顾详情 - " + review.getTitle(), true);
        detailDialog.setSize(500, 400);
        detailDialog.setLocationRelativeTo(this);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // 基本信息面板
        JPanel infoPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        infoPanel.setBorder(BorderFactory.createTitledBorder("回顾信息"));
        
        infoPanel.add(new JLabel("标题:"));
        infoPanel.add(new JLabel(review.getTitle()));
        
        infoPanel.add(new JLabel("发布者:"));
        infoPanel.add(new JLabel(review.getPublisherName() != null ? review.getPublisherName() : "未知"));
        
        infoPanel.add(new JLabel("发布时间:"));
        infoPanel.add(new JLabel(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(review.getCreateTime())));
        
        infoPanel.add(new JLabel("状态:"));
        infoPanel.add(new JLabel(review.getStatus()));
        
        // 内容面板
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createTitledBorder("回顾内容"));
        
        JTextArea contentArea = new JTextArea(review.getContent());
        contentArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setEditable(false);
        
        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentPanel.add(contentScroll, BorderLayout.CENTER);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeBtn = new JButton("关闭");
        closeBtn.addActionListener(e -> detailDialog.dispose());
        buttonPanel.add(closeBtn);
        
        mainPanel.add(infoPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        detailDialog.add(mainPanel);
        detailDialog.setVisible(true);
    }
}