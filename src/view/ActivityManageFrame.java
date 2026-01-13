package view;
// 活动管理主界面
import entity.Activity;
import entity.User;
import service.ActivityService;
import service.ApplyService; // 添加ApplyService导入
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ActivityManageFrame extends JFrame {
    private User admin;
    private ActivityService activityService = new ActivityService();
    private ApplyService applyService = new ApplyService(); // 添加ApplyService实例
    private DefaultTableModel tableModel;
    private JTable activityTable;
    private JComboBox<String> statusFilterCombo;
    private JTextField searchField;

    public ActivityManageFrame(User admin) {
        this.admin = admin;
        initializeUI();
        loadActivities();
    }

    private void initializeUI() {
        setTitle("活动管理 - 管理员: " + admin.getUsername());
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(240, 245, 250));

        // 标题面板
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setBackground(new Color(240, 245, 250));
        JLabel titleLabel = new JLabel("活动管理系统", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 120, 215));
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // 搜索和过滤面板
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBackground(new Color(240, 245, 250));
        filterPanel.setBorder(BorderFactory.createTitledBorder("搜索和过滤"));

        // 搜索框
filterPanel.add(new JLabel("活动名称:"));
        searchField = new JTextField(15);
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        filterPanel.add(searchField);

        // 状态过滤
        filterPanel.add(new JLabel("状态筛选:"));
        statusFilterCombo = new JComboBox<>(new String[]{"全部", "未开始", "报名中", "已结束", "待审核"});
        statusFilterCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        filterPanel.add(statusFilterCombo);

        // 搜索按钮
        JButton searchBtn = createStyledButton("搜索", new Color(0, 123, 255), 80, 25);
        JButton resetBtn = createStyledButton("重置", new Color(108, 117, 125), 80, 25);
        JButton refreshBtn = createStyledButton("刷新", new Color(40, 167, 69), 80, 25);

        filterPanel.add(searchBtn);
        filterPanel.add(resetBtn);
        filterPanel.add(refreshBtn);

        mainPanel.add(filterPanel, BorderLayout.NORTH);

        // 表格面板
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(new Color(240, 245, 250));

        // 创建表格模型
        String[] columns = {"活动ID", "活动名称", "发布者", "活动时间", "地点", "状态", "报名人数", "操作"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7; // 仅操作列可编辑
            }
        };

        activityTable = new JTable(tableModel);
        activityTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        activityTable.setRowHeight(40); // 增加行高从30到40像素
        activityTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
// 设置列宽
        activityTable.getColumnModel().getColumn(0).setPreferredWidth(60);  // ID
        activityTable.getColumnModel().getColumn(1).setPreferredWidth(200); // 名称
        activityTable.getColumnModel().getColumn(2).setPreferredWidth(100); // 发布者
        activityTable.getColumnModel().getColumn(3).setPreferredWidth(150); // 时间
        activityTable.getColumnModel().getColumn(4).setPreferredWidth(150); // 地点
        activityTable.getColumnModel().getColumn(5).setPreferredWidth(80);  // 状态
        activityTable.getColumnModel().getColumn(6).setPreferredWidth(80);  // 人数
        activityTable.getColumnModel().getColumn(7).setPreferredWidth(120); // 减小操作列宽度到120像素

        // 操作列渲染器
        activityTable.getColumnModel().getColumn(7).setCellRenderer(new ButtonRenderer());
        activityTable.getColumnModel().getColumn(7).setCellEditor(new ButtonEditor(new JCheckBox(), admin.getUserid()));

        JScrollPane scrollPane = new JScrollPane(activityTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("活动列表"));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(tablePanel, BorderLayout.CENTER);
// 底部按钮面板
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomPanel.setBackground(new Color(240, 245, 250));

        JButton addBtn = createStyledButton("新增活动", new Color(40, 167, 69), 120, 35);
JButton exportBtn = createStyledButton("导出Excel", new Color(255, 193, 7), 120, 35);
        JButton statsBtn = createStyledButton("数据统计", new Color(111, 66, 193), 120, 35);
        JButton batchAuditBtn = createStyledButton("批量审核", new Color(255, 140, 0), 120, 35);
        JButton closeBtn = createStyledButton("关闭", new Color(220, 53, 69), 120, 35);

        bottomPanel.add(addBtn);
        bottomPanel.add(exportBtn);
        bottomPanel.add(statsBtn);
        bottomPanel.add(batchAuditBtn);
        bottomPanel.add(closeBtn);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

// 事件处理
        searchBtn.addActionListener(e -> searchActivities());
        resetBtn.addActionListener(e -> resetSearch());
        refreshBtn.addActionListener(e -> loadActivities());
        closeBtn.addActionListener(e -> dispose());
addBtn.addActionListener(e -> new ActivityPublishFrame(admin).setVisible(true));
        exportBtn.addActionListener(e -> exportToExcel());
        statsBtn.addActionListener(e -> showStatistics());
        batchAuditBtn.addActionListener(e -> showBatchAuditDialog());
        statusFilterCombo.addActionListener(e -> loadActivities());
    }

    private void loadActivities() {
        tableModel.setRowCount(0);
        String statusFilter = (String) statusFilterCombo.getSelectedItem();
String status = "全部".equals(statusFilter) ? null : statusFilter;

        // 修复：使用正确的方法名和参数
        List<Activity> activities;
if (status == null) {
            activities = activityService.getAllActivities();
        } else {
            activities = activityService.searchActivities("", status, null);
        }
        
        for (Activity activity : activities) {
            Object[] row = {
                    activity.getActivityId(),
                    activity.getActivityName(),
                    activity.getPublisherName(),
                    activity.getActivityTime(),
activity.getLocation(),
                    activity.getStatus(),
                    getApplyCount(activity.getActivityId()),
                    "操作"
            };
            tableModel.addRow(row);
        }
    }

    private void searchActivities() {
        String keyword = searchField.getText().trim();
        String statusFilter = (String) statusFilterCombo.getSelectedItem();
        String status = "全部".equals(statusFilter) ? null : statusFilter;

        tableModel.setRowCount(0);
        // 修复：添加缺失的type参数（设为null）
        List<Activity> activities = activityService.searchActivities(keyword, status, null);
        for (Activity activity : activities) {
            Object[] row = {
                    activity.getActivityId(),
                    activity.getActivityName(),
                    activity.getPublisherName(),
                    activity.getActivityTime(),
                    activity.getLocation(),
                    activity.getStatus(),
                    getApplyCount(activity.getActivityId()),
                    "操作"
            };
            tableModel.addRow(row);
}
    }

    private void resetSearch() {
        searchField.setText("");
        statusFilterCombo.setSelectedIndex(0);
        loadActivities();
    }

    private int getApplyCount(int activityId) {
        // 修复：调用ApplyService获取活动的报名人数
        return applyService.getActivityApplyCount(activityId);
    }

    private void exportToExcel() {
        JOptionPane.showMessageDialog(this, "导出Excel功能待实现", "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showStatistics() {
        JOptionPane.showMessageDialog(this, "数据统计功能待实现", "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showBatchAuditDialog() {
        // 获取所有待审核的活动
        List<Activity> pendingActivities = activityService.searchActivities("", "待审核", null);
        
        if (pendingActivities.isEmpty()) {
            JOptionPane.showMessageDialog(this, "当前没有待审核的活动！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // 创建批量审核对话框
        JDialog batchAuditDialog = new JDialog(this, "批量审核活动", true);
        batchAuditDialog.setSize(600, 400);
        batchAuditDialog.setLocationRelativeTo(this);
        batchAuditDialog.setLayout(new BorderLayout(10, 10));
        
        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 创建表格显示待审核活动
        String[] columns = {"选择", "活动ID", "活动名称", "发布者", "活动时间"};
        DefaultTableModel auditTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? Boolean.class : Object.class;
            }
        };
        
        JTable auditTable = new JTable(auditTableModel);
        auditTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        auditTable.setRowHeight(30);
        auditTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        
        // 填充数据
        for (Activity activity : pendingActivities) {
            auditTableModel.addRow(new Object[]{
                false, // 复选框
                activity.getActivityId(),
                activity.getActivityName(),
                activity.getPublisherName(),
                activity.getActivityTime()
            });
        }
        
        JScrollPane scrollPane = new JScrollPane(auditTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("待审核活动列表 (共" + pendingActivities.size() + "个)"));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // 操作面板
        JPanel operationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        
        JButton selectAllBtn = new JButton("全选");
        JButton approveAllBtn = createStyledButton("批量通过", new Color(40, 167, 69), 100, 30);
        JButton rejectAllBtn = createStyledButton("批量驳回", new Color(220, 53, 69), 100, 30);
        JButton cancelBtn = createStyledButton("取消", new Color(108, 117, 125), 80, 30);
        
        operationPanel.add(selectAllBtn);
        operationPanel.add(approveAllBtn);
        operationPanel.add(rejectAllBtn);
operationPanel.add(cancelBtn);
        
        mainPanel.add(operationPanel, BorderLayout.SOUTH);
        batchAuditDialog.add(mainPanel);
        
        // 事件处理
        selectAllBtn.addActionListener(e -> {
            for (int i = 0; i < auditTableModel.getRowCount(); i++) {
                auditTableModel.setValueAt(true, i, 0);
            }
        });
        
        approveAllBtn.addActionListener(e -> {
            processBatchAudit(auditTableModel, "报名中", null);
            batchAuditDialog.dispose();
            loadActivities();
        });
        
        rejectAllBtn.addActionListener(e -> {
            String reason = JOptionPane.showInputDialog(batchAuditDialog, "请输入驳回原因：", "批量驳回原因", JOptionPane.QUESTION_MESSAGE);
            if (reason != null && !reason.trim().isEmpty()) {
                processBatchAudit(auditTableModel, "已驳回", reason.trim());
                batchAuditDialog.dispose();
                loadActivities();
            }
        });
        
        cancelBtn.addActionListener(e -> batchAuditDialog.dispose());
        
batchAuditDialog.setVisible(true);
    }
    
    private void processBatchAudit(DefaultTableModel auditTableModel, String status, String reason) {
        int successCount = 0;
        int totalCount = 0;
        
        for (int i = 0; i < auditTableModel.getRowCount(); i++) {
            Boolean selected = (Boolean) auditTableModel.getValueAt(i, 0);
            if (selected != null && selected) {
                totalCount++;
                int activityId = (int) auditTableModel.getValueAt(i, 1);
                
                if (activityService.auditActivity(activityId, status, reason, admin.getUserid())) {
                    successCount++;
                }
            }
        }
        
        if (totalCount > 0) {
            JOptionPane.showMessageDialog(this, 
                String.format("批量审核完成！\n成功：%d个，失败：%d个", successCount, totalCount - successCount),
                "批量审核结果", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "请至少选择一个活动进行审核！", "提示", JOptionPane.WARNING_MESSAGE);
        }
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

    // 操作列按钮渲染器
    class ButtonRenderer extends JPanel implements TableCellRenderer {
        private JPanel buttonPanel;
        private JScrollPane scrollPane;

        public ButtonRenderer() {
            setLayout(new BorderLayout());
            setOpaque(true);

            // 创建垂直排列的按钮面板
            buttonPanel = new JPanel();
            buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
            buttonPanel.setOpaque(true);

            // 创建六个按钮
            JButton viewBtn = createSmallButton("查看", new Color(0, 123, 255));
            JButton editBtn = createSmallButton("编辑", new Color(255, 193, 7));
            JButton deleteBtn = createSmallButton("删除", new Color(220, 53, 69));
            JButton auditBtn = createSmallButton("审核", new Color(40, 167, 69));
            JButton endBtn = createSmallButton("结束活动", new Color(255, 140, 0)); // 新增：结束活动按钮
            JButton restartBtn = createSmallButton("重新开始", new Color(111, 66, 193)); // 新增：重新开始按钮
            JButton auditRecordBtn = createSmallButton("审核记录", new Color(108, 117, 125));

            // 添加按钮到面板
            buttonPanel.add(viewBtn);
            buttonPanel.add(Box.createVerticalStrut(3));
            buttonPanel.add(editBtn);
            buttonPanel.add(Box.createVerticalStrut(3));
            buttonPanel.add(deleteBtn);
            buttonPanel.add(Box.createVerticalStrut(3));
            buttonPanel.add(auditBtn);
            buttonPanel.add(Box.createVerticalStrut(3));
            buttonPanel.add(endBtn);
            buttonPanel.add(Box.createVerticalStrut(3));
            buttonPanel.add(restartBtn);
            buttonPanel.add(Box.createVerticalStrut(3));
            buttonPanel.add(auditRecordBtn);

            // 创建滚动面板
            scrollPane = new JScrollPane(buttonPanel);
            scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            scrollPane.getVerticalScrollBar().setUnitIncrement(10); // 设置滚动速度

            // 添加鼠标滚轮监听器
            scrollPane.addMouseWheelListener(e -> {
                JScrollBar verticalBar = scrollPane.getVerticalScrollBar();
                if (verticalBar.isVisible()) {
                    int notches = e.getWheelRotation();
                    verticalBar.setValue(verticalBar.getValue() + (notches * verticalBar.getUnitIncrement()));
                }
            });

            add(scrollPane, BorderLayout.CENTER);
        }
@Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
if (isSelected) {
                setBackground(table.getSelectionBackground());
                buttonPanel.setBackground(table.getSelectionBackground());
            } else {
                setBackground(table.getBackground());
                buttonPanel.setBackground(table.getBackground());
            }
            return this;
        }

        private JButton createSmallButton(String text, Color color) {
            JButton button = new JButton(text);
            button.setFont(new Font("微软雅黑", Font.PLAIN, 11));
            button.setBackground(color);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setPreferredSize(new Dimension(80, 25));
            button.setMaximumSize(new Dimension(80, 25)); // 限制按钮最大尺寸
            button.setAlignmentX(Component.CENTER_ALIGNMENT); // 居中对齐
            return button;
        }
    }

    // 操作列按钮编辑器
    class ButtonEditor extends DefaultCellEditor {
        private JPanel mainPanel;
        private JPanel buttonPanel;
        private JScrollPane scrollPane;
        private int currentRow;
        private int auditorId;

        public ButtonEditor(JCheckBox checkBox, int auditorId) {
            super(checkBox);
            this.auditorId = auditorId;
            mainPanel = new JPanel(new BorderLayout());

            // 创建垂直排列的按钮面板
            buttonPanel = new JPanel();
            buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
            buttonPanel.setOpaque(true);

            // 创建六个按钮
            JButton viewBtn = createSmallButton("查看", new Color(0, 123, 255));
            JButton editBtn = createSmallButton("编辑", new Color(255, 193, 7));
            JButton deleteBtn = createSmallButton("删除", new Color(220, 53, 69));
            JButton auditBtn = createSmallButton("审核", new Color(40, 167, 69));
            JButton endBtn = createSmallButton("结束活动", new Color(255, 140, 0)); // 新增：结束活动按钮
            JButton restartBtn = createSmallButton("重新开始", new Color(111, 66, 193)); // 新增：重新开始按钮
            JButton auditRecordBtn = createSmallButton("审核记录", new Color(108, 117, 125));

            // 添加按钮到面板
            buttonPanel.add(viewBtn);
            buttonPanel.add(Box.createVerticalStrut(3));
            buttonPanel.add(editBtn);
            buttonPanel.add(Box.createVerticalStrut(3));
            buttonPanel.add(deleteBtn);
            buttonPanel.add(Box.createVerticalStrut(3));
            buttonPanel.add(auditBtn);
            buttonPanel.add(Box.createVerticalStrut(3));
            buttonPanel.add(endBtn);
            buttonPanel.add(Box.createVerticalStrut(3));
            buttonPanel.add(restartBtn);
            buttonPanel.add(Box.createVerticalStrut(3));
            buttonPanel.add(auditRecordBtn);

            // 创建滚动面板
            scrollPane = new JScrollPane(buttonPanel);
            scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            scrollPane.getVerticalScrollBar().setUnitIncrement(10); // 设置滚动速度

            // 添加鼠标滚轮监听器
            scrollPane.addMouseWheelListener(e -> {
                JScrollBar verticalBar = scrollPane.getVerticalScrollBar();
                if (verticalBar.isVisible()) {
                    int notches = e.getWheelRotation();
                    verticalBar.setValue(verticalBar.getValue() + (notches * verticalBar.getUnitIncrement()));
                }
            });

            mainPanel.add(scrollPane, BorderLayout.CENTER);

            // 添加按钮事件
            viewBtn.addActionListener(e -> viewActivity(currentRow));
            editBtn.addActionListener(e -> editActivity(currentRow));
            deleteBtn.addActionListener(e -> deleteActivity(currentRow));
            auditBtn.addActionListener(e -> auditActivity(currentRow));
            endBtn.addActionListener(e -> endActivity(currentRow)); // 新增：结束活动事件
            restartBtn.addActionListener(e -> restartActivity(currentRow)); // 新增：重新开始事件
            auditRecordBtn.addActionListener(e -> viewAuditRecord(currentRow));
        }

        private void auditActivity(int currentRow) {
            int activityId = (int) tableModel.getValueAt(currentRow, 0);
            // 修复：添加缺失的参数
            activityService.auditActivity(activityId, "已审核", "批量审核通过", auditorId);
            refreshTable();
        }

        private void refreshTable() {

        }

        private void deleteActivity(int currentRow) {
            int activityId = (int) tableModel.getValueAt(currentRow, 0);
            activityService.deleteActivity(activityId);
            refreshTable();
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            currentRow = row;
            if (isSelected) {
                mainPanel.setBackground(table.getSelectionBackground());
                buttonPanel.setBackground(table.getSelectionBackground());
            } else {
                mainPanel.setBackground(table.getBackground());
                buttonPanel.setBackground(table.getBackground());
            }
            return mainPanel;
        }

        @Override
        public Object getCellEditorValue() {
            return "操作";
        }

        private JButton createSmallButton(String text, Color color) {
            JButton button = new JButton(text);
            button.setFont(new Font("微软雅黑", Font.PLAIN, 11));
            button.setBackground(color);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setPreferredSize(new Dimension(80, 25));
            button.setMaximumSize(new Dimension(80, 25)); // 限制按钮最大尺寸
            button.setAlignmentX(Component.CENTER_ALIGNMENT); // 居中对齐
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            return button;
        }
    }

    private void viewActivity(int row) {
        int activityId = (int) tableModel.getValueAt(row, 0);
        Activity activity = activityService.getActivityById(activityId);
        if (activity != null) {
            showActivityDetail(activity);
        }
    }

    private void editActivity(int row) {
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选择要编辑的活动！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int activityId = (int) tableModel.getValueAt(row, 0);
        Activity activity = activityService.getActivityById(activityId);

        if (activity == null) {
            JOptionPane.showMessageDialog(this, "活动不存在！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // 检查活动状态，已结束的活动不能编辑
        if ("已结束".equals(activity.getStatus())) {
            JOptionPane.showMessageDialog(this, "已结束的活动不能编辑！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 创建并显示编辑对话框，传递activityService
        ActivityEditDialog dialog = new ActivityEditDialog(this, activity, activityService);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            loadActivities(); // 刷新表格
            JOptionPane.showMessageDialog(this, "活动编辑成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // 新增：手动结束活动功能
    private void endActivity(int row) {
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选择要结束的活动！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int activityId = (int) tableModel.getValueAt(row, 0);
        String activityName = (String) tableModel.getValueAt(row, 1);
        String currentStatus = (String) tableModel.getValueAt(row, 5);

        // 检查活动是否已经是已结束状态
        if ("已结束".equals(currentStatus)) {
            JOptionPane.showMessageDialog(this, "该活动已经是已结束状态！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 确认结束活动
        int result = JOptionPane.showConfirmDialog(this,
                "确定要手动结束活动 '" + activityName + "' 吗？\n此操作将：\n- 停止接受报名\n- 标记活动为已结束",
                "确认结束活动", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            // 更新活动状态为"已结束"
            if (activityService.updateActivityStatus(activityId, "已结束")) {
                JOptionPane.showMessageDialog(this, "活动已成功结束！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadActivities(); // 刷新表格
            } else {
                JOptionPane.showMessageDialog(this, "结束活动失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // 新增：重新开始活动功能
    private void restartActivity(int row) {
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选择要重新开始的活动！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int activityId = (int) tableModel.getValueAt(row, 0);
        String activityName = (String) tableModel.getValueAt(row, 1);
        String currentStatus = (String) tableModel.getValueAt(row, 5);

        // 检查活动是否不是已结束状态
        if (!"已结束".equals(currentStatus)) {
            JOptionPane.showMessageDialog(this, "该活动不是已结束状态，无需重新开始！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 确认重新开始活动
        int result = JOptionPane.showConfirmDialog(this,
                "确定要将活动 '" + activityName + "' 重新开始吗？\n请选择新的状态：",
                "重新开始活动", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            // 让用户选择新的状态
            Object[] options = {"报名中", "进行中", "取消"};
            int choice = JOptionPane.showOptionDialog(this,
                    "请选择活动的新状态：",
                    "选择活动状态",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null, options, options[0]);

            if (choice == 0 || choice == 1) {
                String newStatus = choice == 0 ? "报名中" : "进行中";
                if (activityService.updateActivityStatus(activityId, newStatus)) {
                    JOptionPane.showMessageDialog(this, 
                        "活动已重新开始，状态设置为：" + newStatus, 
                        "成功", JOptionPane.INFORMATION_MESSAGE);
                    loadActivities(); // 刷新表格
                } else {
                    JOptionPane.showMessageDialog(this, "重新开始活动失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    private void deleteActivity(int row) {
        int activityId = (int) tableModel.getValueAt(row, 0);
        String activityName = (String) tableModel.getValueAt(row, 1);

        int result = JOptionPane.showConfirmDialog(this,
                "确定要删除活动 '" + activityName + "' 吗？此操作不可恢复！",
                "确认删除", JOptionPane.YES_NO_OPTION);

if (result == JOptionPane.YES_OPTION) {
            if (activityService.deleteActivity(activityId)) {
                JOptionPane.showMessageDialog(this, "删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadActivities();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void auditActivity(int row) {
        int activityId = (int) tableModel.getValueAt(row, 0);
        String activityName = (String) tableModel.getValueAt(row, 1);
        String currentStatus = (String) tableModel.getValueAt(row, 5);

        if ("待审核".equals(currentStatus)) {
            Object[] options = {"通过", "驳回", "取消"};
            int choice = JOptionPane.showOptionDialog(this,
                    "请选择审核操作：",
                    "审核活动 - " + activityName,
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null, options, options[0]);

            if (choice == 0) { // 通过
                if (activityService.auditActivity(activityId, "报名中", null, admin.getUserid())) {
                    JOptionPane.showMessageDialog(this, "审核通过！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    loadActivities();
                }
            } else if (choice == 1) { // 驳回
                String reason = JOptionPane.showInputDialog(this, "请输入驳回原因：");
                if (reason != null && !reason.trim().isEmpty()) {
                    if (activityService.auditActivity(activityId, "已驳回", reason, admin.getUserid())) {
                        JOptionPane.showMessageDialog(this, "活动已驳回！", "成功", JOptionPane.INFORMATION_MESSAGE);
                        loadActivities();
                    }
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "该活动无需审核！", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void viewAuditRecord(int row) {
        int activityId = (int) tableModel.getValueAt(row, 0);
        String activityName = (String) tableModel.getValueAt(row, 1);

        // 获取活动审核记录
        Activity activity = activityService.getActivityById(activityId);
        if (activity == null) {
            JOptionPane.showMessageDialog(this, "活动不存在！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 创建审核记录显示对话框
        JTextArea textArea = new JTextArea(10, 40);
        textArea.setEditable(false);
        textArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        StringBuilder sb = new StringBuilder();
        sb.append("活动审核记录\n");
        sb.append("==============\n");
        sb.append("活动名称: ").append(activityName).append("\n");
        sb.append("活动ID: ").append(activityId).append("\n");
        sb.append("当前状态: ").append(activity.getStatus()).append("\n");
        sb.append("\n");

        // 显示审核信息（如果有）
        if (activity.getAuditorId() > 0) {
            sb.append("审核人ID: ").append(activity.getAuditorId()).append("\n");
            if (activity.getAuditTime() != null) {
                sb.append("审核时间: ").append(activity.getAuditTime()).append("\n");
            }
            if (activity.getAuditOpinion() != null && !activity.getAuditOpinion().trim().isEmpty()) {
                sb.append("审核意见: ").append(activity.getAuditOpinion()).append("\n");
            }
        } else {
sb.append("暂无审核记录\n");
        }

textArea.setText(sb.toString());
        textArea.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(textArea);
        JOptionPane.showMessageDialog(this, scrollPane, "审核记录 - " + activityName,
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showActivityDetail(Activity activity) {
        JTextArea textArea = new JTextArea(15, 40);
        textArea.setEditable(false);
        textArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        StringBuilder sb = new StringBuilder();
        sb.append("活动详情\n");
        sb.append("==============\n");
        sb.append("活动ID: ").append(activity.getActivityId()).append("\n");
        sb.append("活动名称: ").append(activity.getActivityName()).append("\n");
        sb.append("发布者: ").append(activity.getPublisherName()).append("\n");
        sb.append("活动时间: ").append(activity.getActivityTime()).append("\n");
        sb.append("活动地点: ").append(activity.getLocation()).append("\n");
        sb.append("活动状态: ").append(activity.getStatus()).append("\n");
sb.append("报名截止: ").append(activity.getDeadline()).append("\n");
        sb.append("人数上限: ").append(activity.getMaxParticipants()).append("\n");
        sb.append("报名范围: ").append(activity.getScope()).append("\n");
        sb.append("活动内容:\n").append(activity.getContent()).append("\n");

textArea.setText(sb.toString());
        textArea.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(textArea);
        JOptionPane.showMessageDialog(this, scrollPane, "活动详情 - " + activity.getActivityName(),
                JOptionPane.INFORMATION_MESSAGE);
    }

}

    // 活动编辑对话框
class ActivityEditDialog extends JDialog {
        private Activity activity;
        private boolean saved = false;
        private ActivityService activityService;
        private Date originalActivityTime; // 添加原始活动时间字段

        private JTextField nameField;
        private JTextArea contentArea;
        private JTextField locationField;
        private JSpinner maxParticipantsSpinner;
        private JComboBox<String> statusCombo;
        private JComboBox<String> scopeCombo;
        private JComboBox<String> typeCombo;
        private JTextField timeField;
        private JTextField deadlineField;

        public ActivityEditDialog(JFrame parent, Activity activity, ActivityService activityService) {
            super(parent, "编辑活动 - " + activity.getActivityName(), true);
            this.activity = activity;
            this.activityService = activityService;
            this.originalActivityTime = activity.getActivityTime(); // 保存原始活动时间
            initializeUI();
            populateFormData();
        }

        private void initializeUI() {
            setSize(600, 500);
            setLocationRelativeTo(getParent());
            setLayout(new BorderLayout(10, 10));

            // 主面板
            JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
            mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            // 表单面板
            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBorder(BorderFactory.createTitledBorder("活动信息"));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = GridBagConstraints.WEST;

            // 活动名称
            gbc.gridx = 0; gbc.gridy = 0;
            gbc.weightx = 0;
            formPanel.add(new JLabel("活动名称*:"), gbc);

            gbc.gridx = 1; gbc.gridy = 0;
            gbc.weightx = 1.0;
            nameField = new JTextField(20);
            nameField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            formPanel.add(nameField, gbc);

            // 活动时间
            gbc.gridx = 0;
            gbc.gridy = 1;
gbc.weightx = 0;
            formPanel.add(new JLabel("活动时间*:"), gbc);

            gbc.gridx = 1;
            gbc.gridy = 1;
gbc.weightx = 1.0;
            timeField = new JTextField(20);
            timeField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            timeField.setToolTipText("格式：yyyy-MM-dd HH:mm");
            formPanel.add(timeField, gbc);

            // 报名截止时间
            gbc.gridx = 0; gbc.gridy = 2;
            gbc.weightx = 0;
            formPanel.add(new JLabel("报名截止*:"), gbc);

            gbc.gridx = 1; gbc.gridy = 2;
            gbc.weightx = 1.0;
            deadlineField = new JTextField(20);
            deadlineField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            deadlineField.setToolTipText("格式：yyyy-MM-dd HH:mm");
            formPanel.add(deadlineField, gbc);

            // 活动地点
            gbc.gridx = 0; gbc.gridy = 3;
            gbc.weightx = 0;
            formPanel.add(new JLabel("活动地点*:"), gbc);

            gbc.gridx = 1; gbc.gridy = 3;
            gbc.weightx = 1.0;
            locationField = new JTextField(20);
            locationField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            formPanel.add(locationField, gbc);

            // 人数上限
            gbc.gridx = 0; gbc.gridy = 4;
            gbc.weightx = 0;
            formPanel.add(new JLabel("人数上限*:"), gbc);

            gbc.gridx = 1; gbc.gridy = 4;
            gbc.weightx = 1.0;
            maxParticipantsSpinner = new JSpinner(new SpinnerNumberModel(50, 1, 1000, 1));
            formPanel.add(maxParticipantsSpinner, gbc);

            // 报名范围
            gbc.gridx = 0; gbc.gridy = 5;
            gbc.weightx = 0;
            formPanel.add(new JLabel("报名范围:"), gbc);

            gbc.gridx = 1; gbc.gridy = 5;
            gbc.weightx = 1.0;
            scopeCombo = new JComboBox<>(new String[]{"全校", "学院", "专业", "班级"});
            formPanel.add(scopeCombo, gbc);

            // 活动类型
            gbc.gridx = 0; gbc.gridy = 6;
            gbc.weightx = 0;
            formPanel.add(new JLabel("活动类型:"), gbc);

            gbc.gridx = 1; gbc.gridy = 6;
            gbc.weightx = 1.0;
            typeCombo = new JComboBox<>(new String[]{"学术讲座", "文体活动", "志愿服务", "社会实践", "其他"});
            formPanel.add(typeCombo, gbc);

            // 活动状态
            gbc.gridx = 0; gbc.gridy = 7;
            gbc.weightx = 0;
            formPanel.add(new JLabel("活动状态:"), gbc);

            gbc.gridx = 1; gbc.gridy = 7;
            gbc.weightx = 1.0;
            statusCombo = new JComboBox<>(new String[]{"未开始", "报名中", "已结束"});
            formPanel.add(statusCombo, gbc);

            // 活动简介
            gbc.gridx = 0; gbc.gridy = 8;
            gbc.weightx = 0;
            formPanel.add(new JLabel("活动简介*:"), gbc);
            gbc.gridx = 1; gbc.gridy = 8;
            gbc.weightx = 1.0;
            gbc.gridheight = 2;
            contentArea = new JTextArea(4, 20);
            contentArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            contentArea.setLineWrap(true);
            contentArea.setWrapStyleWord(true);
            JScrollPane contentScroll = new JScrollPane(contentArea);
            formPanel.add(contentScroll, gbc);

            mainPanel.add(formPanel, BorderLayout.CENTER);

            // 按钮面板
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
            JButton saveBtn = createStyledButton("保存", new Color(40, 167, 69), 100, 35);
            JButton cancelBtn = createStyledButton("取消", new Color(108, 117, 125), 100, 35);

            buttonPanel.add(saveBtn);
            buttonPanel.add(cancelBtn);

            mainPanel.add(buttonPanel, BorderLayout.SOUTH);

            add(mainPanel);

            // 事件处理
            saveBtn.addActionListener(e -> saveActivity());
            cancelBtn.addActionListener(e -> dispose());
        }

        private void populateFormData() {
            // 填充现有数据
            nameField.setText(activity.getActivityName());

            // 格式化日期显示
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            if (activity.getActivityTime() != null) {
                timeField.setText(sdf.format(activity.getActivityTime()));
            }
            if (activity.getDeadline() != null) {
                deadlineField.setText(sdf.format(activity.getDeadline()));
            }

            locationField.setText(activity.getLocation());
            contentArea.setText(activity.getContent());
            maxParticipantsSpinner.setValue(activity.getMaxParticipants());

            // 设置下拉框选中项
            setComboBoxSelectedItem(scopeCombo, activity.getScope());
            setComboBoxSelectedItem(typeCombo, activity.getType());
            setComboBoxSelectedItem(statusCombo, activity.getStatus());
        }

        private void setComboBoxSelectedItem(JComboBox<String> combo, String value) {
            if (value != null) {
                for (int i = 0; i < combo.getItemCount(); i++) {
                    if (combo.getItemAt(i).equals(value)) {
                        combo.setSelectedIndex(i);
                        break;
                    }
                }
            }
        }

        private void saveActivity() {
            // 收集表单数据
            String name = nameField.getText().trim();
            String timeStr = timeField.getText().trim();
            String deadlineStr = deadlineField.getText().trim();
            String location = locationField.getText().trim();
            String content = contentArea.getText().trim();
            int maxParticipants = (Integer) maxParticipantsSpinner.getValue();
            String scope = (String) scopeCombo.getSelectedItem();
            String type = (String) typeCombo.getSelectedItem();
            String status = (String) statusCombo.getSelectedItem();

            // 验证输入
            if (!validateInput(name, timeStr, deadlineStr, location, content)) {
                return;
            }

            // 解析日期
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            Date time = null;
            Date deadline = null;
            try {
                time = sdf.parse(timeStr);
                deadline = sdf.parse(deadlineStr);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "日期格式错误！请使用 yyyy-MM-dd HH:mm 格式", "输入错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 更新活动对象
            activity.setActivityName(name);
            activity.setActivityTime(time);
            activity.setDeadline(deadline);
            activity.setLocation(location);
            activity.setContent(content);
            activity.setMaxParticipants(maxParticipants);
            activity.setScope(scope);
            activity.setType(type);
            activity.setStatus(status);

            // 调用服务更新活动
            if (activityService.updateActivity(activity)) {
                saved = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "活动更新失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }

        private boolean validateInput(String name, String timeStr, String deadlineStr, String location, String content) {
            // 检查必填字段
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请填写活动名称！", "输入错误", JOptionPane.ERROR_MESSAGE);
                nameField.requestFocus();
                return false;
            }

            if (timeStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请填写活动时间！", "输入错误", JOptionPane.ERROR_MESSAGE);
                timeField.requestFocus();
                return false;
            }

            if (deadlineStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请填写报名截止时间！", "输入错误", JOptionPane.ERROR_MESSAGE);
                deadlineField.requestFocus();
                return false;
            }

            if (location.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请填写活动地点！", "输入错误", JOptionPane.ERROR_MESSAGE);
                locationField.requestFocus();
                return false;
            }

            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请填写活动简介！", "输入错误", JOptionPane.ERROR_MESSAGE);
                contentArea.requestFocus();
                return false;
            }

            // 检查日期格式
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            sdf.setLenient(false);
            try {
                Date time = sdf.parse(timeStr);
                Date deadline = sdf.parse(deadlineStr);
                Date now = new Date();

                // 检查时间逻辑
                if (deadline.before(now)) {
                    JOptionPane.showMessageDialog(this, "报名截止时间不能早于当前时间！", "时间错误", JOptionPane.ERROR_MESSAGE);
                    return false;
                }

                // 修复：报名截止时间必须早于活动开始时间
                if (deadline.after(time) || deadline.equals(time)) {
                    JOptionPane.showMessageDialog(this, "报名截止时间必须早于活动开始时间！", "时间错误", JOptionPane.ERROR_MESSAGE);
                    return false;
                }

                // 修复：对于编辑操作，只有当新的活动时间早于当前时间且原始活动时间晚于当前时间时才报错
                // 这样可以允许编辑已经开始的活动的其他信息
                if (time.before(now) && (originalActivityTime == null || originalActivityTime.after(now))) {
                    JOptionPane.showMessageDialog(this, "活动时间不能早于当前时间！", "时间错误", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "日期格式错误！请使用 yyyy-MM-dd HH:mm 格式", "输入错误", JOptionPane.ERROR_MESSAGE);
                return false;
            }

            // 检查活动名称长度
            if (name.length() > 100) {
                JOptionPane.showMessageDialog(this, "活动名称不能超过100个字符！", "输入错误", JOptionPane.ERROR_MESSAGE);
                nameField.requestFocus();
                return false;
            }

            return true;
        }

        public boolean isSaved() {
            return saved;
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
            return button;
        }
    }