package view;
// 活动审核主界面
import entity.Activity;
import entity.User;
import service.ActivityService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.List;

public class ActivityAuditFrame extends JFrame {
    private User admin;
    private ActivityService activityService = new ActivityService();
    private DefaultTableModel tableModel;
    private JTable activityTable;
    private JTextField searchField;

    public ActivityAuditFrame(User admin) {
        this.admin = admin;
        initializeUI();
        loadPendingActivities();
    }

    private void initializeUI() {
        setTitle("活动审核 - 管理员: " + admin.getUsername());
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
        JLabel titleLabel = new JLabel("社团活动审核系统", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 120, 215));
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // 搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.setBackground(new Color(240, 245, 250));
        searchPanel.setBorder(BorderFactory.createTitledBorder("搜索待审核活动"));

        searchPanel.add(new JLabel("活动名称:"));
        searchField = new JTextField(20);
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        searchPanel.add(searchField);

        JButton searchBtn = createStyledButton("搜索", new Color(0, 123, 255), 80, 25);
        JButton refreshBtn = createStyledButton("刷新", new Color(40, 167, 69), 80, 25);

        searchPanel.add(searchBtn);
        searchPanel.add(refreshBtn);

        mainPanel.add(searchPanel, BorderLayout.NORTH);

        // 表格面板
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(new Color(240, 245, 250));

        // 创建表格模型
        String[] columns = {"活动ID", "活动名称", "发布社团", "活动时间", "地点", "报名截止", "人数上限", "操作"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7; // 仅操作列可编辑
            }
        };

        activityTable = new JTable(tableModel);
        activityTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        activityTable.setRowHeight(40);
        activityTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 设置列宽
        activityTable.getColumnModel().getColumn(0).setPreferredWidth(60);  // ID
        activityTable.getColumnModel().getColumn(1).setPreferredWidth(200); // 名称
        activityTable.getColumnModel().getColumn(2).setPreferredWidth(100); // 社团
        activityTable.getColumnModel().getColumn(3).setPreferredWidth(150); // 时间
        activityTable.getColumnModel().getColumn(4).setPreferredWidth(120); // 地点
        activityTable.getColumnModel().getColumn(5).setPreferredWidth(120); // 截止
        activityTable.getColumnModel().getColumn(6).setPreferredWidth(80);  // 人数
        activityTable.getColumnModel().getColumn(7).setPreferredWidth(150); // 操作

        // 操作列渲染器和编辑器
        activityTable.getColumnModel().getColumn(7).setCellRenderer(new ButtonRenderer());
        activityTable.getColumnModel().getColumn(7).setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(activityTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("待审核活动列表"));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(tablePanel, BorderLayout.CENTER);

        // 底部按钮面板
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomPanel.setBackground(new Color(240, 245, 250));

        JButton batchApproveBtn = createStyledButton("批量通过", new Color(40, 167, 69), 120, 35);
        JButton batchRejectBtn = createStyledButton("批量驳回", new Color(220, 53, 69), 120, 35);
        JButton closeBtn = createStyledButton("关闭", new Color(108, 117, 125), 120, 35);

        bottomPanel.add(batchApproveBtn);
        bottomPanel.add(batchRejectBtn);
        bottomPanel.add(closeBtn);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // 事件处理
        searchBtn.addActionListener(e -> searchActivities());
        refreshBtn.addActionListener(e -> loadPendingActivities());
        closeBtn.addActionListener(e -> dispose());
        batchApproveBtn.addActionListener(e -> batchApproveActivities());
        batchRejectBtn.addActionListener(e -> batchRejectActivities());
    }

    private void loadPendingActivities() {
        tableModel.setRowCount(0);
        List<Activity> activities = activityService.searchActivities("", "待审核", null);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        for (Activity activity : activities) {
            Object[] row = {
                    activity.getActivityId(),
                    activity.getActivityName(),
                    activity.getClubname() != null ? activity.getClubname() : activity.getPublisherName(),
                    activity.getActivityTime() != null ? sdf.format(activity.getActivityTime()) : "",
                    activity.getLocation(),
                    activity.getDeadline() != null ? sdf.format(activity.getDeadline()) : "",
                    activity.getMaxParticipants(),
                    "审核"
            };
            tableModel.addRow(row);
        }
    }

    private void searchActivities() {
        String keyword = searchField.getText().trim();
        tableModel.setRowCount(0);

        List<Activity> activities = activityService.searchActivities(keyword, "待审核", null);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        for (Activity activity : activities) {
            Object[] row = {
                    activity.getActivityId(),
                    activity.getActivityName(),
                    activity.getClubname() != null ? activity.getClubname() : activity.getPublisherName(),
                    activity.getActivityTime() != null ? sdf.format(activity.getActivityTime()) : "",
                    activity.getLocation(),
                    activity.getDeadline() != null ? sdf.format(activity.getDeadline()) : "",
                    activity.getMaxParticipants(),
                    "审核"
            };
            tableModel.addRow(row);
        }
    }

    private void auditActivity(int row) {
        int activityId = (int) tableModel.getValueAt(row, 0);
        String activityName = (String) tableModel.getValueAt(row, 1);

        // 创建审核对话框
        JDialog auditDialog = new JDialog(this, "审核活动 - " + activityName, true);
        auditDialog.setSize(400, 300);
        auditDialog.setLocationRelativeTo(this);
        auditDialog.setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 活动信息显示
        JTextArea infoArea = new JTextArea(8, 30);
        infoArea.setEditable(false);
        infoArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        Activity activity = activityService.getActivityById(activityId);
        if (activity != null) {
            StringBuilder sb = new StringBuilder();
            sb.append("活动名称: ").append(activity.getActivityName()).append("\n");
            sb.append("发布社团: ").append(activity.getClubname() != null ? activity.getClubname() : activity.getPublisherName()).append("\n");
            sb.append("活动时间: ").append(activity.getActivityTime()).append("\n");
            sb.append("活动地点: ").append(activity.getLocation()).append("\n");
            sb.append("活动内容: ").append(activity.getContent()).append("\n");
            infoArea.setText(sb.toString());
        }

        JScrollPane infoScroll = new JScrollPane(infoArea);
        mainPanel.add(infoScroll, BorderLayout.CENTER);

        // 审核选项
        JPanel auditPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JLabel opinionLabel = new JLabel("审核意见:");
        JTextField opinionField = new JTextField(20);

        JButton approveBtn = createStyledButton("通过", new Color(40, 167, 69), 80, 30);
        JButton rejectBtn = createStyledButton("驳回", new Color(220, 53, 69), 80, 30);
        JButton cancelBtn = createStyledButton("取消", new Color(108, 117, 125), 80, 30);

        auditPanel.add(opinionLabel);
        auditPanel.add(opinionField);
        auditPanel.add(approveBtn);
        auditPanel.add(rejectBtn);
        auditPanel.add(cancelBtn);

        mainPanel.add(auditPanel, BorderLayout.SOUTH);

        auditDialog.add(mainPanel);

        // 事件处理
        approveBtn.addActionListener(e -> {
            String opinion = opinionField.getText().trim();
            if (opinion.isEmpty()) {
                opinion = "审核通过";
            }
            if (activityService.auditActivity(activityId, "报名中", opinion, admin.getUserid())) {
                JOptionPane.showMessageDialog(auditDialog, "审核通过成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                auditDialog.dispose();
                loadPendingActivities();
            } else {
                JOptionPane.showMessageDialog(auditDialog, "审核失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        rejectBtn.addActionListener(e -> {
            String opinion = opinionField.getText().trim();
            if (opinion.isEmpty()) {
                opinion = "审核驳回";
            }
            if (activityService.auditActivity(activityId, "已驳回", opinion, admin.getUserid())) {
                JOptionPane.showMessageDialog(auditDialog, "活动已驳回！", "成功", JOptionPane.INFORMATION_MESSAGE);
                auditDialog.dispose();
                loadPendingActivities();
            } else {
                JOptionPane.showMessageDialog(auditDialog, "审核失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> auditDialog.dispose());

        auditDialog.setVisible(true);
    }

    private void batchApproveActivities() {
        int[] selectedRows = activityTable.getSelectedRows();
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(this, "请选择要审核的活动！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String opinion = JOptionPane.showInputDialog(this, "请输入批量审核意见（可选）:");
        if (opinion == null) return; // 用户取消

        if (opinion.trim().isEmpty()) {
            opinion = "批量审核通过";
        }

        int[] activityIds = new int[selectedRows.length];
        for (int i = 0; i < selectedRows.length; i++) {
            activityIds[i] = (int) tableModel.getValueAt(selectedRows[i], 0);
        }

        if (activityService.batchAuditActivities(activityIds, "报名中", opinion, admin.getUserid())) {
            JOptionPane.showMessageDialog(this, "批量审核通过成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            loadPendingActivities();
        } else {
            JOptionPane.showMessageDialog(this, "批量审核失败！", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void batchRejectActivities() {
        int[] selectedRows = activityTable.getSelectedRows();
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(this, "请选择要审核的活动！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String opinion = JOptionPane.showInputDialog(this, "请输入批量驳回原因:");
        if (opinion == null) return; // 用户取消

        if (opinion.trim().isEmpty()) {
            opinion = "批量审核驳回";
        }

        int[] activityIds = new int[selectedRows.length];
        for (int i = 0; i < selectedRows.length; i++) {
            activityIds[i] = (int) tableModel.getValueAt(selectedRows[i], 0);
        }

        if (activityService.batchAuditActivities(activityIds, "已驳回", opinion, admin.getUserid())) {
            JOptionPane.showMessageDialog(this, "批量驳回成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            loadPendingActivities();
        } else {
            JOptionPane.showMessageDialog(this, "批量驳回失败！", "错误", JOptionPane.ERROR_MESSAGE);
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

    // 按钮渲染器
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            return this;
        }
    }

    // 按钮编辑器
    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean isPushed;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    fireEditingStopped();
                }
            });
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            isPushed = true;
            return button;
        }

        public Object getCellEditorValue() {
            if (isPushed) {
                int row = activityTable.getSelectedRow();
                // 添加检查：确保行索引有效且表格不为空
                if (row != -1 && tableModel.getRowCount() > 0) {
                    auditActivity(row);
                } else {
                    // 表格为空时的处理
                    JOptionPane.showMessageDialog(ActivityAuditFrame.this, 
                        "当前没有待审核的活动！", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            }
            isPushed = false;
            return label;
        }

        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }

        protected void fireEditingStopped() {
            super.fireEditingStopped();
        }
    }
}