package view;

import entity.Activity;
import entity.User;
import service.ActivityService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.List;

public class PendingActivitiesFrame extends JFrame {
    private User clubUser;
    private ActivityService activityService;
    private DefaultTableModel tableModel;
    private JTable activityTable;
    private JLabel statusLabel;

    public PendingActivitiesFrame(User clubUser) {
        this.clubUser = clubUser;
        this.activityService = new ActivityService();
        initializeUI();
        loadPendingActivities();
    }

    private void initializeUI() {
        setTitle("待审核活动管理 - " + clubUser.getClubname());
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

        // 搜索面板
        JPanel searchPanel = createSearchPanel();
        mainPanel.add(searchPanel, BorderLayout.CENTER);

        // 底部按钮面板
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(240, 245, 250));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // 标题
        JLabel titleLabel = new JLabel("待审核活动管理", JLabel.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 120, 215));

        // 状态信息
        statusLabel = new JLabel("正在加载数据...", JLabel.RIGHT);
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statusLabel.setForeground(Color.GRAY);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(statusLabel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 搜索栏
        JPanel searchBarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchBarPanel.setBackground(Color.WHITE);

        JLabel searchLabel = new JLabel("搜索活动名称:");
        searchLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        JTextField searchField = new JTextField(20);
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        JButton searchBtn = createStyledButton("搜索", new Color(0, 123, 255), 80, 30);
        JButton refreshBtn = createStyledButton("刷新", new Color(108, 117, 125), 80, 30);

        searchBarPanel.add(searchLabel);
        searchBarPanel.add(searchField);
        searchBarPanel.add(searchBtn);
        searchBarPanel.add(refreshBtn);

        // 活动表格
        String[] columns = {"活动ID", "活动名称", "活动时间", "地点", "报名截止", "最大人数", "状态", "创建时间"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 表格不可编辑
            }
        };

        activityTable = new JTable(tableModel);
        activityTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        activityTable.setRowHeight(30);
        activityTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        activityTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 设置列宽
        activityTable.getColumnModel().getColumn(0).setPreferredWidth(60);  // ID
        activityTable.getColumnModel().getColumn(1).setPreferredWidth(200); // 名称
        activityTable.getColumnModel().getColumn(2).setPreferredWidth(150); // 时间
        activityTable.getColumnModel().getColumn(3).setPreferredWidth(120); // 地点
        activityTable.getColumnModel().getColumn(4).setPreferredWidth(120); // 截止
        activityTable.getColumnModel().getColumn(5).setPreferredWidth(80);  // 人数
        activityTable.getColumnModel().getColumn(6).setPreferredWidth(80);  // 状态
        activityTable.getColumnModel().getColumn(7).setPreferredWidth(150); // 创建时间

        JScrollPane scrollPane = new JScrollPane(activityTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("待审核活动列表"));

        searchPanel.add(searchBarPanel, BorderLayout.NORTH);
        searchPanel.add(scrollPane, BorderLayout.CENTER);

        // 事件处理
        searchBtn.addActionListener(e -> searchActivities(searchField.getText().trim()));
        refreshBtn.addActionListener(e -> loadPendingActivities());
        searchField.addActionListener(e -> searchActivities(searchField.getText().trim()));

        return searchPanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(240, 245, 250));

        JButton viewDetailBtn = createStyledButton("查看详情", new Color(0, 123, 255), 120, 35);
        JButton editBtn = createStyledButton("编辑活动", new Color(255, 193, 7), 120, 35);
        JButton deleteBtn = createStyledButton("删除活动", new Color(220, 53, 69), 120, 35);
        JButton closeBtn = createStyledButton("关闭", new Color(108, 117, 125), 100, 35);

        buttonPanel.add(viewDetailBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(closeBtn);

        // 事件处理
        viewDetailBtn.addActionListener(e -> viewActivityDetail());
        editBtn.addActionListener(e -> editActivity());
        deleteBtn.addActionListener(e -> deleteActivity());
        closeBtn.addActionListener(e -> dispose());

        return buttonPanel;
    }

    private void loadPendingActivities() {
        try {
            List<Activity> activities = activityService.getClubPendingActivities(clubUser.getUserid());
            updateTable(activities);
            statusLabel.setText("共找到 " + activities.size() + " 个待审核活动");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "加载待审核活动失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            statusLabel.setText("加载失败");
            e.printStackTrace();
        }
    }

    private void searchActivities(String keyword) {
        try {
            List<Activity> activities = activityService.searchActivities(keyword, "待审核", null);
            updateTable(activities);
            statusLabel.setText("搜索到 " + activities.size() + " 个待审核活动");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "搜索活动失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTable(List<Activity> activities) {
        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        for (Activity activity : activities) {
            Object[] row = {
                    activity.getActivityId(),
                    activity.getActivityName(),
                    activity.getActivityTime() != null ? sdf.format(activity.getActivityTime()) : "",
                    activity.getLocation(),
                    activity.getDeadline() != null ? sdf.format(activity.getDeadline()) : "",
                    activity.getMaxParticipants(),
                    activity.getStatus(),
                    activity.getCreateTime() != null ? sdf.format(activity.getCreateTime()) : ""
            };
            tableModel.addRow(row);
        }
    }

    private void viewActivityDetail() {
        int selectedRow = activityTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要查看的活动！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int activityId = (int) tableModel.getValueAt(selectedRow, 0);
        String activityName = (String) tableModel.getValueAt(selectedRow, 1);

        Activity activity = activityService.getActivityById(activityId);
        if (activity != null) {
            // 修复：传递正确的参数 (activity, clubUser) 而不是 (this, activity)
            new ActivityDetailDialog(activity, clubUser).setVisible(true);
        }
    }

    private void editActivity() {
        int selectedRow = activityTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要编辑的活动！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int activityId = (int) tableModel.getValueAt(selectedRow, 0);
        String activityName = (String) tableModel.getValueAt(selectedRow, 1);

        // 检查活动状态
        String status = (String) tableModel.getValueAt(selectedRow, 6);
        if (!"待审核".equals(status)) {
            JOptionPane.showMessageDialog(this,
                    "只有待审核状态的活动才能编辑！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Activity activity = activityService.getActivityById(activityId);
        if (activity != null) {
            // 打开活动编辑界面
            JOptionPane.showMessageDialog(this,
                    "编辑功能将在后续版本中实现", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void deleteActivity() {
        int selectedRow = activityTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要删除的活动！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int activityId = (int) tableModel.getValueAt(selectedRow, 0);
        String activityName = (String) tableModel.getValueAt(selectedRow, 1);

        int result = JOptionPane.showConfirmDialog(this,
                "确定要删除活动 \"" + activityName + "\" 吗？此操作不可恢复！",
                "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                if (activityService.deleteActivity(activityId)) {
                    JOptionPane.showMessageDialog(this, "活动删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    loadPendingActivities();
                } else {
                    JOptionPane.showMessageDialog(this, "活动删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "删除活动失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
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
}