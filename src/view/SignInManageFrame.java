package view;
// 签到管理主界面
import entity.SignIn;
import entity.User;
import entity.Activity;
import service.SignInService;
import service.ActivityService;
import service.UserService;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.io.File;

public class SignInManageFrame extends JFrame {
    private int activityId;
    private User currentUser;
    private Activity currentActivity;
    private SignInService signInService = new SignInService();
    private ActivityService activityService = new ActivityService();
    private UserService userService = new UserService();

    // 界面组件
    private DefaultTableModel tableModel;
    private JTable signInTable;
    private JLabel activityInfoLabel;
    private JLabel statsLabel;
    private JComboBox<String> statusFilterCombo;
    private JTextField searchField;
    private JButton qrCodeBtn;
    private JButton refreshBtn;
    private JButton manualSignInBtn;

    public SignInManageFrame(int activityId, User currentUser) {
        this.activityId = activityId;
        this.currentUser = currentUser;
        
        // 验证活动是否存在
        if (!validateActivityExists()) {
            JOptionPane.showMessageDialog(null, 
                "活动ID " + activityId + " 不存在或已被删除！", 
                "活动不存在", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        initializeUI();
        loadSignInData();
    }

    /**
     * 验证活动是否存在
     */
    private boolean validateActivityExists() {
        try {
            currentActivity = activityService.getActivityById(activityId);
            return currentActivity != null;
        } catch (Exception e) {
            return false;
        }
    }

    private void initializeUI() {
        setTitle("签到管理 - 活动ID: " + activityId);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(240, 245, 250));

        // 顶部信息面板
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // 搜索和统计面板
        JPanel filterPanel = createFilterPanel();
        mainPanel.add(filterPanel, BorderLayout.CENTER);

        // 底部按钮面板
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(240, 245, 250));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // 左侧活动信息
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.setBackground(new Color(240, 245, 250));

        activityInfoLabel = new JLabel("正在加载活动信息...");
        activityInfoLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
activityInfoLabel.setForeground(new Color(0, 120, 215));
        infoPanel.add(activityInfoLabel);

        statsLabel = new JLabel("统计信息加载中...");
        statsLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statsLabel.setForeground(Color.GRAY);
        statsLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        infoPanel.add(statsLabel);

        // 右侧操作按钮
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(new Color(240, 245, 250));

        JButton refreshBtn = createStyledButton("刷新", new Color(40, 167, 69), 80, 30);
        JButton closeBtn = createStyledButton("关闭", new Color(108, 117, 125), 80, 30);

        refreshBtn.addActionListener(e -> refreshData());
        closeBtn.addActionListener(e -> dispose());

        actionPanel.add(refreshBtn);
        actionPanel.add(closeBtn);

        headerPanel.add(infoPanel, BorderLayout.WEST);
        headerPanel.add(actionPanel, BorderLayout.EAST);

return headerPanel;
    }

    private JPanel createFilterPanel() {
        JPanel filterPanel = new JPanel(new BorderLayout(10, 10));
        filterPanel.setBackground(new Color(240, 245, 250));

        // 工具栏
        JPanel toolbarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        toolbarPanel.setBackground(new Color(240, 245, 250));
        toolbarPanel.setBorder(BorderFactory.createTitledBorder("搜索和过滤"));

        // 搜索框
        toolbarPanel.add(new JLabel("搜索:"));
        searchField = new JTextField(15);
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        toolbarPanel.add(searchField);

        // 状态过滤
toolbarPanel.add(new JLabel("签到状态:"));
        statusFilterCombo = new JComboBox<>(new String[]{"全部", "已签到", "未签到"});
statusFilterCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        toolbarPanel.add(statusFilterCombo);

        // 操作按钮
        JButton searchBtn = createStyledButton("搜索", new Color(0, 123, 255), 80, 25);
        JButton resetBtn = createStyledButton("重置", new Color(108, 117, 125), 80, 25);
        JButton manualSignInBtn = createStyledButton("手动签到", new Color(40, 167, 69), 100, 25);
        qrCodeBtn = createStyledButton("生成二维码", new Color(255, 193, 7), 120, 25);

        searchBtn.addActionListener(e -> searchSignIns());
        resetBtn.addActionListener(e -> resetSearch());
        manualSignInBtn.addActionListener(e -> showManualSignInDialog());
qrCodeBtn.addActionListener(e -> showQRCodeDialog());

        toolbarPanel.add(searchBtn);
        toolbarPanel.add(resetBtn);
        toolbarPanel.add(manualSignInBtn);
        toolbarPanel.add(qrCodeBtn);
filterPanel.add(toolbarPanel, BorderLayout.NORTH);

        // 表格面板
        JPanel tablePanel = createTablePanel();
        filterPanel.add(tablePanel, BorderLayout.CENTER);

        return filterPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
tablePanel.setBackground(new Color(240, 245, 250));

        // 创建表格模型
        String[] columns = {"选择", "签到ID", "学号", "姓名", "签到时间", "签到状态", "签到方式", "操作"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) {
                    return Boolean.class; // 选择列显示复选框
}
                return String.class;
            }

            @Override
public boolean isCellEditable(int row, int column) {
                return column == 0 || column == 7; // 选择列和操作列可编辑
            }
        };

        signInTable = new JTable(tableModel);
        signInTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        signInTable.setRowHeight(30);
        signInTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 设置列宽
        signInTable.getColumnModel().getColumn(0).setPreferredWidth(40);   // 选择
        signInTable.getColumnModel().getColumn(1).setPreferredWidth(60);   // 签到ID
        signInTable.getColumnModel().getColumn(2).setPreferredWidth(80);   // 学号
        signInTable.getColumnModel().getColumn(3).setPreferredWidth(80);   // 姓名
        signInTable.getColumnModel().getColumn(4).setPreferredWidth(150);  // 签到时间
        signInTable.getColumnModel().getColumn(5).setPreferredWidth(80);   // 状态
        signInTable.getColumnModel().getColumn(6).setPreferredWidth(100); // 方式
        signInTable.getColumnModel().getColumn(7).setPreferredWidth(150);  // 操作

        // 状态列渲染器
        signInTable.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());

        // 操作列渲染器
        signInTable.getColumnModel().getColumn(7).setCellRenderer(new ButtonRenderer());
        signInTable.getColumnModel().getColumn(7).setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(signInTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("签到列表"));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    // 删除第826行的createButtonPanel()方法
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(240, 245, 250));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton selectAllBtn = createStyledButton("全选", new Color(0, 123, 255), 100, 35);
        JButton selectNoneBtn = createStyledButton("全不选", new Color(108, 117, 125), 100, 35);
        JButton batchSignInBtn = createStyledButton("批量签到", new Color(40, 167, 69), 100, 35);
        JButton batchCancelBtn = createStyledButton("批量取消", new Color(220, 53, 69), 100, 35);
        JButton exportBtn = createStyledButton("导出Excel", new Color(255, 193, 7), 100, 35);
        JButton statsBtn = createStyledButton("统计详情", new Color(111, 66, 193), 100, 35);

        selectAllBtn.addActionListener(e -> selectAll());
        selectNoneBtn.addActionListener(e -> selectNone());
        batchSignInBtn.addActionListener(e -> batchSignIn());
        batchCancelBtn.addActionListener(e -> batchCancelSignIn());
        exportBtn.addActionListener(e -> exportToExcel());
        statsBtn.addActionListener(e -> showStatisticsDialog());

        buttonPanel.add(selectAllBtn);
        buttonPanel.add(selectNoneBtn);
        buttonPanel.add(batchSignInBtn);
        buttonPanel.add(batchCancelBtn);
        buttonPanel.add(exportBtn);
        buttonPanel.add(statsBtn);

        return buttonPanel;
    }

    // 删除第828行的createStyledButton方法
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

    // 删除第1015行的loadSignInData()方法
    private void loadSignInData() {
        // 加载活动信息
        loadActivityInfo();

        // 加载签到数据
        tableModel.setRowCount(0);
        List<SignIn> signIns = signInService.getSignInsByActivity(activityId);
    
        if (signIns.isEmpty()) {
            Object[] emptyRow = {false, "", "暂无签到数据", "", "", "", "", ""};
            tableModel.addRow(emptyRow);
            signInTable.setEnabled(false);
        } else {
            signInTable.setEnabled(true);
            for (SignIn signIn : signIns) {
                Object[] row = {
                        false, // 选择框
                        signIn.getSignId(),
                        signIn.getUserId(),
                        signIn.getUsername() != null ? signIn.getUsername() : "用户" + signIn.getUserId(),
                        signIn.getSignTime() != null ? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(signIn.getSignTime()) : "",
                        signIn.getSignStatus() != null ? signIn.getSignStatus() : "未签到",
                        signIn.getSignMethod() != null ? signIn.getSignMethod() : "未签到",
                        "操作" // 操作按钮
                };
                tableModel.addRow(row);
            }
        }

        updateStats();
    }

    private void loadActivityInfo() {
        if (currentActivity == null) {
            activityInfoLabel.setText("活动不存在");
            return;
        }
        
        String activityInfo = String.format("活动: %s | 时间: %s | 地点: %s | 管理员: %s", 
            currentActivity.getActivityName(),
            currentActivity.getActivityTime() != null ? 
                new SimpleDateFormat("yyyy-MM-dd HH:mm").format(currentActivity.getActivityTime()) : "未设置",
            currentActivity.getLocation() != null ? currentActivity.getLocation() : "未设置",
            currentUser.getUsername());
        activityInfoLabel.setText(activityInfo);
        
        // 添加签到时间范围显示
        if (currentActivity.getActivityTime() != null) {
            String timeInfo = getActivityTimeInfo();
            statsLabel.setText(timeInfo);
        }
    }

    private void updateStats() {
        if (currentActivity == null) {
            statsLabel.setText("活动不存在");
            return;
        }
        
        int totalCount = tableModel.getRowCount();
        int signedCount = 0;
        int unsignedCount = 0;
        
        // 按签到方式统计
        int manualCount = 0;
        int qrCodeCount = 0;
        int cardCount = 0;
        
        // 按签到时间统计
        int earlyCount = 0;
        int onTimeCount = 0;
        int lateCount = 0;
        
        Date activityTime = currentActivity.getActivityTime();
        
        for (int i = 0; i < totalCount; i++) {
            String status = (String) tableModel.getValueAt(i, 5);
            String method = (String) tableModel.getValueAt(i, 6);
            String signTimeStr = (String) tableModel.getValueAt(i, 4);
            
            if ("已签到".equals(status)) {
                signedCount++;
                
                // 统计签到方式
                if ("手动签到".equals(method)) {
                    manualCount++;
                } else if ("二维码签到".equals(method)) {
                    qrCodeCount++;
                } else if ("刷卡签到".equals(method)) {
                    cardCount++;
                }
                
                // 统计签到时间（如果活动时间和签到时间都存在）
                if (activityTime != null && signTimeStr != null && !signTimeStr.isEmpty()) {
                    try {
                        Date signTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(signTimeStr);
                        long timeDiff = signTime.getTime() - activityTime.getTime();
                        long minutesDiff = timeDiff / (60 * 1000);
                        
                        if (minutesDiff < -10) { // 提前10分钟以上
                            earlyCount++;
                        } else if (minutesDiff <= 10) { // 前后10分钟内
                            onTimeCount++;
                        } else { // 迟到10分钟以上
                            lateCount++;
                        }
                    } catch (Exception e) {
                        // 时间解析失败，跳过时间统计
                    }
                }
            } else {
                unsignedCount++;
            }
        }

        double signRate = totalCount > 0 ? (signedCount * 100.0) / totalCount : 0;
        statsLabel.setText(String.format("总人数: %d | 已签到: %d | 未签到: %d | 签到率: %.1f%%",
                totalCount, signedCount, unsignedCount, signRate));
    }

  
    private void showStatisticsDialog() {
        if (currentActivity == null) {
            JOptionPane.showMessageDialog(this, "活动不存在！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 创建统计对话框
        JDialog statsDialog = new JDialog(this, "签到统计详情", true);
        statsDialog.setSize(600, 500);
        statsDialog.setLocationRelativeTo(this);
        statsDialog.setLayout(new BorderLayout(10, 10));
        
        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // 活动信息面板
        JPanel activityPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        activityPanel.setBorder(BorderFactory.createTitledBorder("活动信息"));
        activityPanel.add(new JLabel("活动名称: " + currentActivity.getActivityName()));
        activityPanel.add(new JLabel("活动时间: " + 
            (currentActivity.getActivityTime() != null ? 
                new SimpleDateFormat("yyyy-MM-dd HH:mm").format(currentActivity.getActivityTime()) : "未设置")));
        activityPanel.add(new JLabel("活动地点: " + 
            (currentActivity.getLocation() != null ? currentActivity.getLocation() : "未设置")));
        activityPanel.add(new JLabel("活动状态: " + 
            (currentActivity.getStatus() != null ? currentActivity.getStatus() : "未知")));
        
        // 统计信息面板
        JPanel statsPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        statsPanel.setBorder(BorderFactory.createTitledBorder("签到统计"));
        
        // 计算统计数据
        int totalCount = tableModel.getRowCount();
        int signedCount = 0;
        int unsignedCount = 0;
        int manualCount = 0;
        int qrCodeCount = 0;
        int cardCount = 0;
        int earlyCount = 0;
        int onTimeCount = 0;
        int lateCount = 0;
        
        Date activityTime = currentActivity.getActivityTime();
        
        for (int i = 0; i < totalCount; i++) {
            String status = (String) tableModel.getValueAt(i, 5);
            String method = (String) tableModel.getValueAt(i, 6);
            String signTimeStr = (String) tableModel.getValueAt(i, 4);
            
            if ("已签到".equals(status)) {
                signedCount++;
                
                if ("手动签到".equals(method)) {
                    manualCount++;
                } else if ("二维码签到".equals(method)) {
                    qrCodeCount++;
                } else if ("刷卡签到".equals(method)) {
                    cardCount++;
                }
                
                if (activityTime != null && signTimeStr != null && !signTimeStr.isEmpty()) {
                    try {
                        Date signTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(signTimeStr);
                        long timeDiff = signTime.getTime() - activityTime.getTime();
                        long minutesDiff = timeDiff / (60 * 1000);
                        
                        if (minutesDiff < -10) {
                            earlyCount++;
                        } else if (minutesDiff <= 10) {
                            onTimeCount++;
                        } else {
                            lateCount++;
                        }
                    } catch (Exception e) {
                        // 跳过时间统计
                    }
                }
            } else {
                unsignedCount++;
            }
        }
        
        double signRate = totalCount > 0 ? (signedCount * 100.0) / totalCount : 0;
        
        // 添加统计信息
        addStatRow(statsPanel, "总人数", String.valueOf(totalCount));
        addStatRow(statsPanel, "已签到人数", String.valueOf(signedCount));
        addStatRow(statsPanel, "未签到人数", String.valueOf(unsignedCount));
        addStatRow(statsPanel, "签到率", String.format("%.1f%%", signRate));
        addStatRow(statsPanel, "", ""); // 空行分隔
        
        addStatRow(statsPanel, "签到方式统计", "");
        addStatRow(statsPanel, "  手动签到", String.valueOf(manualCount));
        addStatRow(statsPanel, "  二维码签到", String.valueOf(qrCodeCount));
        addStatRow(statsPanel, "  刷卡签到", String.valueOf(cardCount));
        addStatRow(statsPanel, "", ""); // 空行分隔
if (activityTime != null) {
            addStatRow(statsPanel, "签到时间统计", "");
            addStatRow(statsPanel, "  提前签到", String.valueOf(earlyCount));
            addStatRow(statsPanel, "  准时签到", String.valueOf(onTimeCount));
            addStatRow(statsPanel, "  迟到签到", String.valueOf(lateCount));
        }
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton exportStatsBtn = createStyledButton("导出统计", new Color(255, 193, 7), 100, 30);
        JButton closeBtn = createStyledButton("关闭", new Color(108, 117, 125), 100, 30);
        
        exportStatsBtn.addActionListener(e -> exportStatisticsToExcel());
        closeBtn.addActionListener(e -> statsDialog.dispose());
        
        buttonPanel.add(exportStatsBtn);
        buttonPanel.add(closeBtn);
        
        // 组装对话框
        JPanel contentPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        contentPanel.add(activityPanel);
        contentPanel.add(statsPanel);
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        statsDialog.add(mainPanel);
        statsDialog.setVisible(true);
    }
    
    private void addStatRow(JPanel panel, String label, String value) {
        JPanel rowPanel = new JPanel(new BorderLayout());
        JLabel labelComp = new JLabel(label);
        JLabel valueComp = new JLabel(value);
        
        labelComp.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        valueComp.setFont(new Font("微软雅黑", Font.BOLD, 12));
        valueComp.setForeground(new Color(0, 100, 0));
        
        rowPanel.add(labelComp, BorderLayout.WEST);
        rowPanel.add(valueComp, BorderLayout.EAST);
        panel.add(rowPanel);
    }
    
    private void exportStatisticsToExcel() {
        if (currentActivity == null) {
            JOptionPane.showMessageDialog(this, "活动不存在！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出统计报表");
        fileChooser.setSelectedFile(new File("签到统计_" + currentActivity.getActivityName() + "_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".xlsx"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("Excel文件 (*.xlsx)", "xlsx"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getPath();
            if (!filePath.toLowerCase().endsWith(".xlsx")) {
                filePath += ".xlsx";
            }
            
            // 由于缺少Apache POI依赖，暂时使用简单的文本导出
            try {
                StringBuilder sb = new StringBuilder();
                sb.append("活动统计报表\n");
                sb.append("活动名称: ").append(currentActivity.getActivityName()).append("\n");
                sb.append("活动时间: ").append(currentActivity.getActivityTime() != null ? 
                    new SimpleDateFormat("yyyy-MM-dd HH:mm").format(currentActivity.getActivityTime()) : "未设置").append("\n");
                sb.append("活动地点: ").append(currentActivity.getLocation() != null ? 
                    currentActivity.getLocation() : "未设置").append("\n\n");
                
                // 计算统计数据
                int totalCount = tableModel.getRowCount();
                int signedCount = 0;
                int unsignedCount = 0;
                int manualCount = 0;
                int qrCodeCount = 0;
                int cardCount = 0;
                
                for (int i = 0; i < totalCount; i++) {
                    String status = (String) tableModel.getValueAt(i, 5);
                    String method = (String) tableModel.getValueAt(i, 6);
                    
                    if ("已签到".equals(status)) {
                        signedCount++;
                        if ("手动签到".equals(method)) manualCount++;
                        else if ("二维码签到".equals(method)) qrCodeCount++;
                        else if ("刷卡签到".equals(method)) cardCount++;
                    } else {
                        unsignedCount++;
                    }
                }
                
                double signRate = totalCount > 0 ? (signedCount * 100.0) / totalCount : 0;
                
                sb.append("统计项目\t数值\n");
                sb.append("总人数\t").append(totalCount).append("\n");
                sb.append("已签到人数\t").append(signedCount).append("\n");
                sb.append("未签到人数\t").append(unsignedCount).append("\n");
                sb.append("签到率\t").append(String.format("%.1f%%", signRate)).append("\n\n");
                sb.append("签到方式统计\n");
                sb.append("手动签到\t").append(manualCount).append("\n");
                sb.append("二维码签到\t").append(qrCodeCount).append("\n");
                sb.append("刷卡签到\t").append(cardCount).append("\n");
                
                // 写入文本文件
                java.io.FileWriter writer = new java.io.FileWriter(filePath);
                writer.write(sb.toString());
writer.close();
                
                JOptionPane.showMessageDialog(this, "统计报表导出成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "导出失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void refreshData() {
        loadSignInData();
        JOptionPane.showMessageDialog(this, "数据已刷新！", "成功", JOptionPane.INFORMATION_MESSAGE);
    }

  
    private void resetSearch() {
        searchField.setText("");
        statusFilterCombo.setSelectedIndex(0);
        loadSignInData();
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
                    case "已签到":
                        setBackground(new Color(220, 255, 220));
                        setForeground(new Color(0, 100, 0));
                        break;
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
        private JButton signInBtn, cancelBtn, detailBtn;

        public ButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 5, 0));
            setOpaque(true);

            signInBtn = createSmallButton("签到", new Color(40, 167, 69));
            cancelBtn = createSmallButton("取消", new Color(220, 53, 69));
            detailBtn = createSmallButton("详情", new Color(0, 123, 255));

            add(signInBtn);
            add(cancelBtn);
            add(detailBtn);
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
            button.setFont(new Font("微软雅黑", Font.PLAIN, 10));
            button.setBackground(color);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setPreferredSize(new Dimension(45, 20));
            return button;
        }
    }

    // 按钮编辑器
    class ButtonEditor extends javax.swing.AbstractCellEditor implements javax.swing.table.TableCellEditor {
        private JPanel panel;
        private JButton signInBtn, cancelBtn, detailBtn;
        private int currentRow;

        public ButtonEditor(JCheckBox checkBox) {
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));

            signInBtn = createSmallButton("签到", new Color(40, 167, 69));
            cancelBtn = createSmallButton("取消", new Color(220, 53, 69));
            detailBtn = createSmallButton("详情", new Color(0, 123, 255));

            panel.add(signInBtn);
            panel.add(cancelBtn);
panel.add(detailBtn);

            // 添加按钮事件
            signInBtn.addActionListener(e -> {
                fireEditingStopped();
                manualSignIn(currentRow);
            });

            cancelBtn.addActionListener(e -> {
                fireEditingStopped();
                cancelSignIn(currentRow);
            });

            detailBtn.addActionListener(e -> {
                fireEditingStopped();
                showSignInDetail(currentRow);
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
            button.setFont(new Font("微软雅黑", Font.PLAIN, 10));
            button.setBackground(color);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setPreferredSize(new Dimension(45, 20));
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            return button;
        }
    }



    /**
     * 检查当前时间是否在合理的签到时间范围内
     * 允许在活动开始前30分钟到活动结束后2小时内签到
     */
    private boolean isValidSignInTime() {
        if (currentActivity == null || currentActivity.getActivityTime() == null) {
            return true; // 如果没有设置活动时间，允许签到
        }
        
        Date activityTime = currentActivity.getActivityTime();
        Date now = new Date();
        
        // 允许在活动开始前30分钟到活动结束后2小时内签到
        long thirtyMinutes = 30 * 60 * 1000; // 30分钟
        long twoHours = 2 * 60 * 60 * 1000;  // 2小时
        
        long startTime = activityTime.getTime() - thirtyMinutes;
        long endTime = activityTime.getTime() + twoHours;
        
        return now.getTime() >= startTime && now.getTime() <= endTime;
    }

    /**
     * 获取活动时间信息
     */
    private String getActivityTimeInfo() {
        if (currentActivity == null || currentActivity.getActivityTime() == null) {
            return "活动时间：未设置活动时间";
        }
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        String activityTimeStr = sdf.format(currentActivity.getActivityTime());
        return "活动时间：" + activityTimeStr;
    }

    /**
     * 获取当前时间信息
     */
    private String getCurrentTimeInfo() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return "\n当前时间：" + sdf.format(new Date());
    }


    private void searchSignIns() {
        String keyword = searchField.getText().trim();
        String statusFilter = (String) statusFilterCombo.getSelectedItem();
        String status = "全部".equals(statusFilter) ? null : statusFilter;
        
        // 获取活动名称
        String activityName = null;
        try {
            activityName = activityService.getActivityById(activityId).getActivityName();
        } catch (Exception e) {
activityName = null; // 如果获取失败，设为null
        }
    
        tableModel.setRowCount(0);
        List<SignIn> signIns = signInService.searchSignIns(keyword, status, activityName, null);
    
        for (SignIn signIn : signIns) {
            Object[] row = {
                false, // 选择框
                signIn.getSignId(),
                signIn.getUserId(),
                signIn.getUsername() != null ? signIn.getUsername() : "用户" + signIn.getUserId(),
                signIn.getSignTime() != null ? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(signIn.getSignTime()) : "",
                signIn.getSignStatus() != null ? signIn.getSignStatus() : "未签到",
                signIn.getSignMethod() != null ? signIn.getSignMethod() : "未签到",
                "操作" // 操作按钮
            };
            tableModel.addRow(row);
        }
    
        updateStats();
    }


    private void selectAll() {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            tableModel.setValueAt(true, i, 0);
        }
    }

    private void selectNone() {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            tableModel.setValueAt(false, i, 0);
        }
    }

    private int[] getSelectedSignInIds() {
        java.util.List<Integer> selectedIds = new java.util.ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Boolean selected = (Boolean) tableModel.getValueAt(i, 0);
            if (selected != null && selected) {
                int signId = (int) tableModel.getValueAt(i, 1);
                selectedIds.add(signId);
            }
        }

        int[] ids = new int[selectedIds.size()];
        for (int i = 0; i < selectedIds.size(); i++) {
            ids[i] = selectedIds.get(i);
        }
        return ids;
    }
    private void batchSignIn() {
        int[] selectedIds = getSelectedSignInIds();
        if (selectedIds.length == 0) {
            JOptionPane.showMessageDialog(this, "请先选择要签到的记录！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(this,
                "确定要为选中的" + selectedIds.length + "条记录进行批量签到吗？",
                "确认批量签到", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            // 修复：使用正确的getter方法 getUserid() 而不是 getUserId()
            if (signInService.batchSignIn(selectedIds, activityId, "批量签到", currentUser.getUserid())) {
                JOptionPane.showMessageDialog(this, "批量签到成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadSignInData();
            } else {
                JOptionPane.showMessageDialog(this, "批量签到失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void batchCancelSignIn() {
        int[] selectedIds = getSelectedSignInIds();
        if (selectedIds.length == 0) {
            JOptionPane.showMessageDialog(this, "请先选择要取消签到的记录！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(this,
                "确定要取消选中的" + selectedIds.length + "条记录的签到吗？",
                "确认取消签到", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            // 修复：移除多余的参数
            if (signInService.batchCancelSignIn(selectedIds)) {
                JOptionPane.showMessageDialog(this, "批量取消签到成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadSignInData();
            } else {
                JOptionPane.showMessageDialog(this, "批量取消签到失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportToExcel() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出签到数据");
        fileChooser.setSelectedFile(new File("签到数据_" + activityId + "_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss").format(new java.util.Date()) + ".xlsx"));

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getPath();
            if (signInService.exportSignInsToExcel(filePath, activityId)) {
                JOptionPane.showMessageDialog(this, "导出成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "导出失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showManualSignInDialog() {
        JDialog dialog = new JDialog(this, "手动签到", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 输入面板
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("签到信息"));

        JLabel studentIdLabel = new JLabel("学号*:");
        studentIdLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        JTextField studentIdField = new JTextField();

        JLabel nameLabel = new JLabel("姓名:");
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        JTextField nameField = new JTextField();
        nameField.setEditable(false);

        JLabel methodLabel = new JLabel("签到方式:");
        methodLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        JComboBox<String> methodCombo = new JComboBox<>(new String[]{"手动签到", "二维码签到", "刷卡签到"});

        inputPanel.add(studentIdLabel);
        inputPanel.add(studentIdField);
        inputPanel.add(nameLabel);
        inputPanel.add(nameField);
        inputPanel.add(methodLabel);
        inputPanel.add(methodCombo);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton confirmBtn = new JButton("确认签到");
        JButton cancelBtn = new JButton("取消");

        confirmBtn.addActionListener(e -> {
            String studentId = studentIdField.getText().trim();
            String signMethod = (String) methodCombo.getSelectedItem();

            if (studentId.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请输入学号！", "输入错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 检查签到时间是否在合理范围内
            if (!isValidSignInTime()) {
                JOptionPane.showMessageDialog(dialog, 
                    "当前不在活动签到时间范围内！\n" + getActivityTimeInfo(), 
                    "签到时间限制", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 根据学号（用户名）获取用户信息
            User targetUser = userService.getUserByUsername(studentId);
            if (targetUser == null) {
                JOptionPane.showMessageDialog(dialog, "学号不存在！", "输入错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (signInService.manualSignIn(activityId, targetUser.getUserid(), signMethod, currentUser.getUserid())) {
                JOptionPane.showMessageDialog(dialog, "签到成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadSignInData();
            } else {
                JOptionPane.showMessageDialog(dialog, "签到失败！请检查学号是否正确。", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(confirmBtn);
        buttonPanel.add(cancelBtn);

        mainPanel.add(inputPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private void showQRCodeDialog() {
        JDialog dialog = new JDialog(this, "生成签到二维码", true);
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 二维码信息面板
        JPanel infoPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        infoPanel.setBorder(BorderFactory.createTitledBorder("二维码信息"));

        JLabel activityLabel = new JLabel("活动ID: " + activityId);
        JLabel timeLabel = new JLabel("生成时间: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()));
        JLabel validLabel = new JLabel("有效期: 30分钟");

        infoPanel.add(activityLabel);
        infoPanel.add(timeLabel);
        infoPanel.add(validLabel);

        // 二维码显示区域
        JPanel qrPanel = new JPanel(new BorderLayout());
        qrPanel.setBorder(BorderFactory.createTitledBorder("签到二维码"));
        JLabel qrCodeLabel = new JLabel("二维码生成区域", JLabel.CENTER);
        qrCodeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        qrCodeLabel.setPreferredSize(new Dimension(200, 200));
        qrCodeLabel.setOpaque(true);
        qrCodeLabel.setBackground(Color.WHITE);
        qrCodeLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        qrPanel.add(qrCodeLabel, BorderLayout.CENTER);

        // 操作按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton generateBtn = new JButton("生成二维码");
        JButton refreshBtn = new JButton("刷新");
        JButton saveBtn = new JButton("保存图片");
        JButton closeBtn = new JButton("关闭");

        generateBtn.addActionListener(e -> {
            // 生成二维码逻辑
            qrCodeLabel.setText("二维码已生成");
            JOptionPane.showMessageDialog(dialog, "二维码生成成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
        });

        refreshBtn.addActionListener(e -> {
            qrCodeLabel.setText("二维码已刷新");
            timeLabel.setText("生成时间: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()));
        });

        saveBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(dialog, "保存功能待实现", "提示", JOptionPane.INFORMATION_MESSAGE);
        });

        closeBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(generateBtn);
        buttonPanel.add(refreshBtn);
        buttonPanel.add(saveBtn);
        buttonPanel.add(closeBtn);

        mainPanel.add(infoPanel, BorderLayout.NORTH);
        mainPanel.add(qrPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private void manualSignIn(int row) {
        int signId = (int) tableModel.getValueAt(row, 1);
        // 修复：第3列存储的是userId（整数），需要转换为字符串
        String studentId = String.valueOf(tableModel.getValueAt(row, 2));
        String studentName = (String) tableModel.getValueAt(row, 3);
        String currentStatus = (String) tableModel.getValueAt(row, 5);

        // 检查签到时间是否在合理范围内
        if (!isValidSignInTime()) {
            JOptionPane.showMessageDialog(this, 
                "当前不在活动签到时间范围内！\n" + getActivityTimeInfo(), 
                "签到时间限制", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if ("已签到".equals(currentStatus)) {
            JOptionPane.showMessageDialog(this, "该学生已签到！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(this,
                "确定要为学生 '" + studentName + "' (" + studentId + ") 手动签到吗？\n" + getCurrentTimeInfo(),
                "确认手动签到", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            if (signInService.updateSignInStatus(signId, "已签到")) {
                JOptionPane.showMessageDialog(this, "手动签到成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadSignInData();
            } else {
                JOptionPane.showMessageDialog(this, "手动签到失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cancelSignIn(int row) {
        int signId = (int) tableModel.getValueAt(row, 1);
        // 修复：第3列存储的是userId（整数），需要转换为字符串
        String studentId = String.valueOf(tableModel.getValueAt(row, 2));
        String studentName = (String) tableModel.getValueAt(row, 3);
        String currentStatus = (String) tableModel.getValueAt(row, 5);

        if (!"已签到".equals(currentStatus)) {
            JOptionPane.showMessageDialog(this, "该学生尚未签到！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(this,
                "确定要取消学生 '" + studentName + "' (" + studentId + ") 的签到吗？",
                "确认取消签到", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            if (signInService.cancelSignIn(signId)) {
                JOptionPane.showMessageDialog(this, "取消签到成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadSignInData();
            } else {
                JOptionPane.showMessageDialog(this, "取消签到失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    private void showSignInDetail(int row) {
        int signId = (int) tableModel.getValueAt(row, 1);
        SignIn signIn = signInService.getSignInById(signId);

        if (signIn != null) {
            showSignInDetailDialog(signIn);
        }
    }

    private void showSignInDetailDialog(SignIn signIn) {
        JDialog dialog = new JDialog(this, "签到详情", true);
        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(this);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 详细信息面板
        JPanel infoPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        infoPanel.setBorder(BorderFactory.createTitledBorder("签到详情"));

        addDetailRow(infoPanel, "签到ID:", String.valueOf(signIn.getSignId()));
        addDetailRow(infoPanel, "学号:", String.valueOf(signIn.getUserId()));
        addDetailRow(infoPanel, "姓名:", signIn.getUsername() != null ? signIn.getUsername() : "未知");
        addDetailRow(infoPanel, "活动ID:", String.valueOf(signIn.getActivityId()));
        addDetailRow(infoPanel, "签到状态:", signIn.getSignStatus() != null ? signIn.getSignStatus() : "未知");
        addDetailRow(infoPanel, "签到方式:", signIn.getSignMethod() != null ? signIn.getSignMethod() : "未知");
        addDetailRow(infoPanel, "签到时间:", signIn.getSignTime() != null ?
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(signIn.getSignTime()) : "未签到");
        addDetailRow(infoPanel, "签到地点:", signIn.getSignLocation() != null ? signIn.getSignLocation() : "未知");
        addDetailRow(infoPanel, "签到IP:", signIn.getSignIp() != null ? signIn.getSignIp() : "未知");
        addDetailRow(infoPanel, "设备信息:", signIn.getDeviceInfo() != null ? signIn.getDeviceInfo() : "未知");

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeBtn = new JButton("关闭");
        closeBtn.addActionListener(e -> dialog.dispose());
        buttonPanel.add(closeBtn);

        JScrollPane scrollPane = new JScrollPane(infoPanel);
        scrollPane.setPreferredSize(new Dimension(400, 300));

        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private void addDetailRow(JPanel panel, String label, String value) {
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("微软雅黑", Font.BOLD, 12));
        labelComp.setForeground(Color.DARK_GRAY);

        JLabel valueComp = new JLabel(value != null ? value : "无");
        valueComp.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        panel.add(labelComp);
        panel.add(valueComp);
    }


}