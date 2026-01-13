package view;
// 报名审核界面
import entity.Apply;
import entity.Activity;
import entity.User;
import service.ApplyService;
import service.ActivityService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.ArrayList; // 添加ArrayList导入

public class ApplyReviewFrame extends JFrame {
    private int activityId;
    private User currentUser;
    private ApplyService applyService = new ApplyService();
    private ActivityService activityService = new ActivityService(); // 添加ActivityService
    private DefaultTableModel tableModel;
    private JTable applyTable;
    private JLabel activityInfoLabel;
    private JComboBox<String> statusFilterCombo;
    private JTextField searchField;

    public ApplyReviewFrame(int activityId, User currentUser) {
        this.activityId = activityId;
        this.currentUser = currentUser;
        
        // 验证活动是否存在
        if (!validateActivityExists()) {
            return; // 如果活动不存在，直接返回，不创建界面
        }
        
        initializeUI();
        loadApplies();
    }
    
    // 验证活动是否存在的方法
    private boolean validateActivityExists() {
        Activity activity = activityService.getActivityById(activityId);
        if (activity == null) {
            JOptionPane.showMessageDialog(null, 
                "活动ID " + activityId + " 不存在！\n请检查活动ID是否正确。", 
                "活动不存在", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private void initializeUI() {
        setTitle("报名审核 - 活动ID: " + activityId);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(240, 245, 250));

        // 顶部信息面板
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBackground(new Color(240, 245, 250));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        activityInfoLabel = new JLabel("正在加载活动信息...");
        activityInfoLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        activityInfoLabel.setForeground(new Color(0, 120, 215));
        infoPanel.add(activityInfoLabel, BorderLayout.WEST);

        // 刷新按钮
        JButton refreshBtn = createStyledButton("刷新", new Color(40, 167, 69), 80, 30);
        refreshBtn.addActionListener(e -> loadApplies());
JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(240, 245, 250));
        buttonPanel.add(refreshBtn);

        infoPanel.add(buttonPanel, BorderLayout.EAST);
        mainPanel.add(infoPanel, BorderLayout.NORTH);

        // 搜索和过滤面板
JPanel filterPanel = createFilterPanel();
        mainPanel.add(filterPanel, BorderLayout.NORTH);

        // 表格面板
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(new Color(240, 245, 250));

        // 创建表格模型
        String[] columns = {"选择", "报名ID", "学号", "姓名", "手机", "邮箱", "报名时间", "状态", "审核意见", "操作"};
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
                return column == 0 || column == 8 || column == 9; // 选择、审核意见、操作列可编辑
            }
        };

        applyTable = new JTable(tableModel);
        applyTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        applyTable.setRowHeight(30);
        applyTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
// 设置列宽
        applyTable.getColumnModel().getColumn(0).setPreferredWidth(40);   // 选择
        applyTable.getColumnModel().getColumn(1).setPreferredWidth(60);   // 报名ID
        applyTable.getColumnModel().getColumn(2).setPreferredWidth(80);   // 学号
applyTable.getColumnModel().getColumn(3).setPreferredWidth(80);   // 姓名
        applyTable.getColumnModel().getColumn(4).setPreferredWidth(100);  // 手机
        applyTable.getColumnModel().getColumn(5).setPreferredWidth(120);  // 邮箱
        applyTable.getColumnModel().getColumn(6).setPreferredWidth(120); // 报名时间
        applyTable.getColumnModel().getColumn(7).setPreferredWidth(60);   // 状态
        applyTable.getColumnModel().getColumn(8).setPreferredWidth(120); // 审核意见
        applyTable.getColumnModel().getColumn(9).setPreferredWidth(150);  // 操作

        // 状态列渲染器 - 根据状态显示不同颜色
        applyTable.getColumnModel().getColumn(7).setCellRenderer(new StatusRenderer());

        // 操作列渲染器
        applyTable.getColumnModel().getColumn(9).setCellRenderer(new ButtonRenderer());
        applyTable.getColumnModel().getColumn(9).setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(applyTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("报名列表"));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(tablePanel, BorderLayout.CENTER);

        // 底部操作面板
        JPanel actionPanel = createActionPanel();
        mainPanel.add(actionPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // 加载活动信息
        loadActivityInfo();
}

    private JPanel createFilterPanel() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBackground(new Color(240, 245, 250));
        filterPanel.setBorder(BorderFactory.createTitledBorder("搜索和过滤"));

        // 搜索框
        filterPanel.add(new JLabel("搜索:"));
        searchField = new JTextField(15);
searchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        searchField.setToolTipText("可搜索姓名、手机、邮箱、学号");
        filterPanel.add(searchField);

        // 状态过滤
        filterPanel.add(new JLabel("状态:"));
        statusFilterCombo = new JComboBox<>(new String[]{"全部", "待审核", "通过", "驳回"});
        statusFilterCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        filterPanel.add(statusFilterCombo);

        // 快速筛选按钮
        JButton pendingBtn = createSmallButton("待审核", new Color(255, 193, 7), 80, 25);
        JButton approvedBtn = createSmallButton("已通过", new Color(40, 167, 69), 80, 25);
        JButton rejectedBtn = createSmallButton("已驳回", new Color(220, 53, 69), 80, 25);

        pendingBtn.addActionListener(e -> {
            statusFilterCombo.setSelectedItem("待审核");
            searchApplies();
        });
        approvedBtn.addActionListener(e -> {
            statusFilterCombo.setSelectedItem("通过");
            searchApplies();
        });
        rejectedBtn.addActionListener(e -> {
            statusFilterCombo.setSelectedItem("驳回");
            searchApplies();
        });

        filterPanel.add(pendingBtn);
        filterPanel.add(approvedBtn);
        filterPanel.add(rejectedBtn);

        // 搜索按钮
        JButton searchBtn = createStyledButton("搜索", new Color(0, 123, 255), 80, 25);
        JButton resetBtn = createStyledButton("重置", new Color(108, 117, 125), 80, 25);

        searchBtn.addActionListener(e -> searchApplies());
        resetBtn.addActionListener(e -> resetSearch());

        filterPanel.add(searchBtn);
        filterPanel.add(resetBtn);

        return filterPanel;
    }

    private JButton createSmallButton(String text, Color color, int width, int height) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 10));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(width, height));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JPanel createActionPanel() {
        // 修改布局为GridBagLayout，提供更好的按钮排列控制
        JPanel actionPanel = new JPanel(new GridBagLayout());
        actionPanel.setBackground(new Color(240, 245, 250));
        actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JButton selectAllBtn = createStyledButton("全选", new Color(0, 123, 255), 100, 35);
        JButton selectNoneBtn = createStyledButton("全不选", new Color(108, 117, 125), 100, 35);
        JButton batchApproveBtn = createStyledButton("批量通过", new Color(40, 167, 69), 100, 35);
        JButton batchRejectBtn = createStyledButton("批量驳回", new Color(220, 53, 69), 100, 35);
        JButton exportBtn = createStyledButton("导出Excel", new Color(255, 193, 7), 100, 35);
        JButton closeBtn = createStyledButton("关闭", new Color(108, 117, 125), 100, 35);

        // 添加事件
        selectAllBtn.addActionListener(e -> selectAll());
        selectNoneBtn.addActionListener(e -> selectNone());
        batchApproveBtn.addActionListener(e -> batchAudit("通过"));
        batchRejectBtn.addActionListener(e -> batchAudit("驳回"));
        exportBtn.addActionListener(e -> exportToExcel());
        closeBtn.addActionListener(e -> dispose());

        // 使用GridBagConstraints来精确控制按钮布局
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10); // 按钮间距
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // 第一行按钮（3个）
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        actionPanel.add(selectAllBtn, gbc);
        
        gbc.gridx = 1;
        actionPanel.add(selectNoneBtn, gbc);
        
        gbc.gridx = 2;
        actionPanel.add(batchApproveBtn, gbc);
        
        // 第二行按钮（3个）
        gbc.gridx = 0;
        gbc.gridy = 1;
        actionPanel.add(batchRejectBtn, gbc);
        
        gbc.gridx = 1;
        actionPanel.add(exportBtn, gbc);
        
        gbc.gridx = 2;
        actionPanel.add(closeBtn, gbc);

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

    private void loadActivityInfo() {
        Activity activity = activityService.getActivityById(activityId);
        if (activity != null) {
            // 获取统计信息
            int totalApplies = applyService.getAppliesByActivity(activityId).size();
            int pendingCount = (int) applyService.getAppliesByActivity(activityId).stream()
                    .filter(apply -> "待审核".equals(apply.getAuditStatus())).count();
            int approvedCount = (int) applyService.getAppliesByActivity(activityId).stream()
                    .filter(apply -> "通过".equals(apply.getAuditStatus())).count();
            int rejectedCount = (int) applyService.getAppliesByActivity(activityId).stream()
                    .filter(apply -> "驳回".equals(apply.getAuditStatus())).count();
            
            String activityInfo = String.format(
                "报名审核 - 活动ID: %d | 活动名称: %s | 审核人: %s | 总计: %d | 待审: %d | 通过: %d | 驳回: %d", 
                activityId, 
                activity.getActivityName() != null ? activity.getActivityName() : "未知活动",
                currentUser.getUsername(),
                totalApplies, pendingCount, approvedCount, rejectedCount
            );
            activityInfoLabel.setText(activityInfo);
        } else {
            activityInfoLabel.setText("活动信息加载失败 - 活动ID: " + activityId);
        }
    }

    private void loadApplies() {
        tableModel.setRowCount(0);
        List<Apply> applies = applyService.getAppliesByActivity(activityId);

if (applies.isEmpty()) {
            Object[] emptyRow = {false, "", "暂无报名", "", "", "", "", "", "", ""};
            tableModel.addRow(emptyRow);
            applyTable.setEnabled(false);
        } else {
            applyTable.setEnabled(true);
            for (Apply apply : applies) {
                Object[] row = {
                        false, // 选择框
                        apply.getApplyId(),
                        apply.getUserId(),
                        apply.getStudentName() != null ? apply.getStudentName() : "用户" + apply.getUserId(),
                        apply.getPhone() != null ? apply.getPhone() : "",
                        apply.getEmail() != null ? apply.getEmail() : "",
                        apply.getApplyTime() != null ? apply.getApplyTime().toString() : "",
                        apply.getAuditStatus() != null ? apply.getAuditStatus() : "待审核",
                        apply.getAuditOpinion() != null ? apply.getAuditOpinion() : "",
                        "操作" // 操作按钮
                };
                tableModel.addRow(row);
}
        }
    }

    private void searchApplies() {
        String keyword = searchField.getText().trim();
        String statusFilter = (String) statusFilterCombo.getSelectedItem();
        String status = "全部".equals(statusFilter) ? null : statusFilter;

        tableModel.setRowCount(0);
        // 修复：使用getAppliesByActivity获取特定活动的报名记录，然后进行本地过滤
        List<Apply> allApplies = applyService.getAppliesByActivity(activityId);
        List<Apply> filteredApplies = filterApplies(allApplies, keyword, status);

        for (Apply apply : filteredApplies) {
            Object[] row = {
                    false,
                    apply.getApplyId(),
                    apply.getUserId(),
                    apply.getStudentName() != null ? apply.getStudentName() : "用户" + apply.getUserId(),
                    apply.getPhone() != null ? apply.getPhone() : "",
                    apply.getEmail() != null ? apply.getEmail() : "",
                    apply.getApplyTime() != null ? apply.getApplyTime().toString() : "",
                    apply.getAuditStatus() != null ? apply.getAuditStatus() : "待审核",
                    apply.getAuditOpinion() != null ? apply.getAuditOpinion() : "",
                    "操作"
            };
            tableModel.addRow(row);
        }
    }

    // 添加本地过滤方法
    private List<Apply> filterApplies(List<Apply> applies, String keyword, String status) {
        List<Apply> result = new ArrayList<>();
        for (Apply apply : applies) {
            // 状态过滤
            if (status != null && !status.equals(apply.getAuditStatus())) {
                continue;
            }
            
            // 关键词过滤（搜索姓名、手机、邮箱）
            if (keyword != null && !keyword.trim().isEmpty()) {
                String searchTerm = keyword.toLowerCase();
                boolean matches = (apply.getStudentName() != null && apply.getStudentName().toLowerCase().contains(searchTerm)) ||
                                 (apply.getPhone() != null && apply.getPhone().contains(searchTerm)) ||
                                 (apply.getEmail() != null && apply.getEmail().toLowerCase().contains(searchTerm)) ||
                                 String.valueOf(apply.getUserId()).contains(searchTerm);
                if (!matches) {
                    continue;
                }
            }
            
            result.add(apply);
        }
        return result;
    }

    private void resetSearch() {
        searchField.setText("");
        statusFilterCombo.setSelectedIndex(0);
        loadApplies();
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

    private void batchAudit(String status) {
        int[] selectedIds = getSelectedApplyIds();
        if (selectedIds.length == 0) {
            JOptionPane.showMessageDialog(this, "请先选择要审核的报名记录！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 验证选中的记录是否都是可审核状态
        if (!validateBatchAudit(selectedIds, status)) {
            JOptionPane.showMessageDialog(this, 
                "选中的记录中包含不可" + ("通过".equals(status) ? "通过" : "驳回") + "的记录！\n请检查记录状态。", 
                "审核验证失败", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String action = "通过".equals(status) ? "通过" : "驳回";
        
        // 创建更友好的审核对话框
        JDialog auditDialog = new JDialog(this, "批量" + action + "审核", true);
        auditDialog.setSize(500, 400);
        auditDialog.setLocationRelativeTo(this);
        auditDialog.setLayout(new BorderLayout(10, 10));

        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 审核信息
        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        infoPanel.setBorder(BorderFactory.createTitledBorder("审核信息"));
        infoPanel.add(new JLabel("选中记录数: " + selectedIds.length));
        infoPanel.add(new JLabel("操作类型: " + action));
        infoPanel.add(new JLabel("审核人: " + currentUser.getUsername()));

        // 审核意见输入
        JPanel opinionPanel = new JPanel(new BorderLayout(5, 5));
        opinionPanel.setBorder(BorderFactory.createTitledBorder("审核意见"));
        JTextArea opinionArea = new JTextArea(6, 40);
        opinionArea.setLineWrap(true);
        opinionArea.setWrapStyleWord(true);
        opinionArea.setToolTipText("请输入审核意见（可选）");
        JScrollPane scrollPane = new JScrollPane(opinionArea);
        opinionPanel.add(scrollPane, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton confirmBtn = new JButton("确认" + action);
        JButton cancelBtn = new JButton("取消");

        confirmBtn.setBackground("通过".equals(status) ? new Color(40, 167, 69) : new Color(220, 53, 69));
        confirmBtn.setForeground(Color.WHITE);
        cancelBtn.setBackground(new Color(108, 117, 125));
        cancelBtn.setForeground(Color.WHITE);

contentPanel.add(infoPanel, BorderLayout.NORTH);
        contentPanel.add(opinionPanel, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        auditDialog.add(contentPanel, BorderLayout.CENTER);

        confirmBtn.addActionListener(e -> {
            String opinion = opinionArea.getText().trim();
            if (opinion.isEmpty()) {
                opinion = "批量" + action + "审核";
            }
            executeBatchAudit(selectedIds, status, opinion, auditDialog);
        });

        cancelBtn.addActionListener(e -> auditDialog.dispose());

        buttonPanel.add(confirmBtn);
        buttonPanel.add(cancelBtn);

        auditDialog.setVisible(true);
    }

    private boolean validateBatchAudit(int[] applyIds, String status) {
        if (applyIds.length == 0) {
            return false;
        }
        
        // 检查是否所有选中的记录都是待审核状态
        List<Apply> applies = applyService.getAppliesByActivity(activityId);
        for (int applyId : applyIds) {
            boolean found = false;
            for (Apply apply : applies) {
                if (apply.getApplyId() == applyId) {
                    found = true;
                    if (!"待审核".equals(apply.getAuditStatus())) {
                        JOptionPane.showMessageDialog(this,
                                "报名ID " + applyId + " 的状态不是'待审核'，无法进行批量审核！",
                                "审核状态错误", JOptionPane.WARNING_MESSAGE);
                    }
                    break;
                }
            }
            if (!found) {
                JOptionPane.showMessageDialog(this,
                        "报名ID " + applyId + " 不存在！",
                        "数据错误", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        }
        
        return true;
    }

    private void executeBatchAudit(int[] selectedIds, String status, String opinion, JDialog parentDialog) {
        // 显示进度对话框
        JDialog progressDialog = new JDialog(parentDialog, "批量审核中...", true);
        progressDialog.setSize(400, 150);
        progressDialog.setLocationRelativeTo(parentDialog);
        progressDialog.setLayout(new BorderLayout());
        
        JLabel progressLabel = new JLabel("正在处理 " + selectedIds.length + " 条报名记录...", JLabel.CENTER);
        progressLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        JProgressBar progressBar = new JProgressBar(0, selectedIds.length);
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
            ApplyReviewFrame finalThis = this;
            JDialog finalProgressDialog = progressDialog;
            JDialog finalParentDialog = parentDialog;
            
            // 修复：将progressBar和progressLabel声明为final变量
            final JProgressBar finalProgressBar = progressBar;
            final JLabel finalProgressLabel = progressLabel;
            
            try {
                ApplyService finalApplyService = applyService;
                int[] finalSelectedIds = selectedIds;
                String finalStatus = status;
                String finalOpinion = opinion;
                
                SwingUtilities.invokeLater(() -> finalProgressDialog.setVisible(true));
                
                // 分步执行批量审核，更新进度条
                int successCount = 0;
                for (int i = 0; i < finalSelectedIds.length; i++) {
                    boolean success = finalApplyService.auditApply(finalSelectedIds[i], finalStatus, finalOpinion, currentUser.getUserid());
                    if (success) {
                        successCount++;
                    }
                    
                    // 修复：创建final的局部变量副本用于lambda表达式
                    final int currentProgress = i + 1;
                    SwingUtilities.invokeLater(() -> {
                        finalProgressBar.setValue(currentProgress);
                        finalProgressLabel.setText("正在处理 " + currentProgress + "/" + finalSelectedIds.length + " 条记录...");
                    });
                    
                    // 短暂暂停，让用户看到进度
                    Thread.sleep(100);
                }
                final int finalSuccessCount = successCount;
                SwingUtilities.invokeLater(() -> {
                    finalProgressDialog.dispose();
                    finalParentDialog.dispose();
                    
                    if (finalSuccessCount == finalSelectedIds.length) {
                        JOptionPane.showMessageDialog(finalThis,
                                "批量审核成功！\n成功处理 " + finalSuccessCount + " 条报名记录。",
                                "批量审核成功", JOptionPane.INFORMATION_MESSAGE);
                        
                        // 刷新表格数据
                        loadApplies();
                    } else {
                        JOptionPane.showMessageDialog(finalThis,
                                "批量审核完成！\n成功处理 " + finalSuccessCount + "/" + finalSelectedIds.length + " 条记录。",
                                "审核结果", JOptionPane.INFORMATION_MESSAGE);
                        loadApplies();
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

    // 删除重复的validateBatchAudit方法定义（第579行）
    // private boolean validateBatchAudit(int[] applyIds, String status) {
    //     if (applyIds.length == 0) {
    //         return false;
    //     }
    //     
    //     // 检查是否所有选中的记录都是待审核状态
    //     List<Apply> applies = applyService.getAppliesByActivity(activityId);
    //     for (int applyId : applyIds) {
    //         boolean found = false;
    //         for (Apply apply : applies) {
    //             if (apply.getApplyId() == applyId) {
    //                 found = true;
    //                 if (!"待审核".equals(apply.getAuditStatus())) {
    //                     JOptionPane.showMessageDialog(this,
    //                             "报名ID " + applyId + " 的状态不是'待审核'，无法进行批量审核！",
    //                             "审核状态错误", JOptionPane.WARNING_MESSAGE);
    //                 }
    //                 break;
    //             }
    //         }
    //         if (!found) {
    //             JOptionPane.showMessageDialog(this,
    //                     "报名ID " + applyId + " 不存在！",
    //                     "数据错误", JOptionPane.WARNING_MESSAGE);
    //             return false;
    //         }
    //     }
    //     
    //     return true;
    // }

    // 改进的选择方法
    private int[] getSelectedApplyIds() {
        java.util.List<Integer> selectedIds = new java.util.ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            try {
                Boolean selected = (Boolean) tableModel.getValueAt(i, 0);
                if (selected != null && selected) {
                    Object idObj = tableModel.getValueAt(i, 1);
                    if (idObj instanceof Integer) {
                        selectedIds.add((Integer) idObj);
                    } else if (idObj instanceof String && !((String) idObj).isEmpty()) {
                        try {
                            selectedIds.add(Integer.parseInt((String) idObj));
                        } catch (NumberFormatException e) {
                            // 跳过无效的ID
                        }
                    }
                }
            } catch (Exception e) {
                // 跳过有问题的行
            }
        }
    
        int[] ids = new int[selectedIds.size()];
        for (int i = 0; i < selectedIds.size(); i++) {
            ids[i] = selectedIds.get(i);
        }
        return ids;
    }

    private void exportToExcel() {
        JOptionPane.showMessageDialog(this, "导出Excel功能待实现", "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    // 状态渲染器 - 根据状态显示不同颜色
    class StatusRenderer extends JLabel implements javax.swing.table.TableCellRenderer {
        public StatusRenderer() {
            setOpaque(true);
            setHorizontalAlignment(CENTER);
            setFont(new Font("微软雅黑", Font.BOLD, 12));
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
                    case "通过":
                        setForeground(new Color(40, 167, 69)); // 绿色
                        break;
                    case "驳回":
                        setForeground(new Color(220, 53, 69)); // 红色
                        break;
                    case "待审核":
                        setForeground(new Color(255, 193, 7)); // 黄色
                        break;
                    default:
                        setForeground(table.getForeground());
                }
            }

            return this;
        }
    }

    // 按钮渲染器
    class ButtonRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        private JButton viewBtn, approveBtn, rejectBtn;

        public ButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 5, 0));
            setOpaque(true);

            viewBtn = createSmallButton("查看", new Color(0, 123, 255));
            approveBtn = createSmallButton("通过", new Color(40, 167, 69));
            // 删除多余的右大括号
            rejectBtn = createSmallButton("驳回", new Color(220, 53, 69));

            add(viewBtn);
            add(approveBtn);
            add(rejectBtn);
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
        private JButton viewBtn, approveBtn, rejectBtn;
        private int currentRow;

        public ButtonEditor(JCheckBox checkBox) {
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));

            viewBtn = createSmallButton("查看", new Color(0, 123, 255));
            approveBtn = createSmallButton("通过", new Color(40, 167, 69));
            rejectBtn = createSmallButton("驳回", new Color(220, 53, 69));

            panel.add(viewBtn);
            panel.add(approveBtn);
            panel.add(rejectBtn);

            // 添加按钮事件
            viewBtn.addActionListener(e -> {
                fireEditingStopped();
                viewApplyDetail(currentRow);
            });

            approveBtn.addActionListener(e -> {
                fireEditingStopped();
                singleAudit(currentRow, "通过");
            });

            rejectBtn.addActionListener(e -> {
                fireEditingStopped();
                singleAudit(currentRow, "驳回");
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

    private void viewApplyDetail(int row) {
        int applyId = (int) tableModel.getValueAt(row, 1);
        Apply apply = applyService.getApplyById(applyId);

        if (apply != null) {
            showApplyDetailDialog(apply);
        }
    }

    private void singleAudit(int row, String status) {
        int applyId = (int) tableModel.getValueAt(row, 1);
        String studentName = (String) tableModel.getValueAt(row, 3);
        String currentStatus = (String) tableModel.getValueAt(row, 7);

        // 检查是否已审核
        if (!"待审核".equals(currentStatus)) {
            JOptionPane.showMessageDialog(this,
                    "该报名已审核，当前状态为：" + currentStatus, "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String action = "通过".equals(status) ? "通过" : "驳回";
        String opinion = JOptionPane.showInputDialog(this,
                "请输入" + action + "意见（可选）:", "审核意见", JOptionPane.PLAIN_MESSAGE);

        if (opinion == null) {
            return; // 用户取消
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要" + action + "学生 '" + studentName + "' 的报名吗？",
                "确认审核", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            // 修复：auditApply方法需要auditorId（int类型），而不是User对象
            if (applyService.auditApply(applyId, status, opinion, currentUser.getUserid())) {
                JOptionPane.showMessageDialog(this, "审核成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadApplies();
            } else {
                JOptionPane.showMessageDialog(this, "审核失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showApplyDetailDialog(Apply apply) {
        JDialog detailDialog = new JDialog(this, "报名详情", true);
        detailDialog.setSize(500, 400);
        detailDialog.setLocationRelativeTo(this);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 基本信息面板
        JPanel infoPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        infoPanel.setBorder(BorderFactory.createTitledBorder("基本信息"));

        infoPanel.add(createDetailLabel("报名ID:"));
        infoPanel.add(createDetailValue(String.valueOf(apply.getApplyId())));

        infoPanel.add(createDetailLabel("学号:"));
        infoPanel.add(createDetailValue(String.valueOf(apply.getUserId())));

        infoPanel.add(createDetailLabel("姓名:"));
        infoPanel.add(createDetailValue(apply.getStudentName() != null ? apply.getStudentName() : "未知"));

        infoPanel.add(createDetailLabel("手机:"));
        infoPanel.add(createDetailValue(apply.getPhone() != null ? apply.getPhone() : "未填写"));

        infoPanel.add(createDetailLabel("邮箱:"));
        infoPanel.add(createDetailValue(apply.getEmail() != null ? apply.getEmail() : "未填写"));

        infoPanel.add(createDetailLabel("报名时间:"));
        infoPanel.add(createDetailValue(apply.getApplyTime() != null ? apply.getApplyTime().toString() : "未知"));

        // 补充信息面板
        JPanel additionalPanel = new JPanel(new BorderLayout());
        additionalPanel.setBorder(BorderFactory.createTitledBorder("补充信息"));

        JTextArea additionalArea = new JTextArea(5, 40);
        additionalArea.setText(apply.getAdditionalInfo() != null ? apply.getAdditionalInfo() : "无");
        additionalArea.setEditable(false);
        additionalArea.setLineWrap(true);
        additionalArea.setWrapStyleWord(true);
        additionalArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(additionalArea);
        additionalPanel.add(scrollPane, BorderLayout.CENTER);

        // 审核信息面板
        JPanel auditPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        auditPanel.setBorder(BorderFactory.createTitledBorder("审核信息"));

        auditPanel.add(createDetailLabel("审核状态:"));
        auditPanel.add(createDetailValue(apply.getAuditStatus() != null ? apply.getAuditStatus() : "待审核"));
        auditPanel.add(createDetailLabel("审核意见:"));
        auditPanel.add(createDetailValue(apply.getAuditOpinion() != null ? apply.getAuditOpinion() : "无"));

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeBtn = new JButton("关闭");
        closeBtn.addActionListener(e -> detailDialog.dispose());
        buttonPanel.add(closeBtn);

        // 布局
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.add(infoPanel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(additionalPanel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(auditPanel);

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        detailDialog.add(mainPanel);
        detailDialog.setVisible(true);
    }

    private JLabel createDetailLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("微软雅黑", Font.BOLD, 12));
        return label;
    }

    private JLabel createDetailValue(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        return label;
    }


}