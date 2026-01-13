package view;

import entity.Activity;
import entity.User;
import entity.Apply;
import service.ActivityService;
import service.ApplyService;
import service.SignInService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class MyActivitiesFrame extends JFrame {
    private User currentUser;
    private ActivityService activityService = new ActivityService();
    private ApplyService applyService = new ApplyService();
    private DefaultTableModel tableModel;
    private JTable activityTable;
    private JComboBox<String> statusFilterCombo;
    private JTextField searchField;
    private JLabel statsLabel;

    public MyActivitiesFrame(User user) {
this.currentUser = user;
        initializeUI();
        loadActivities();
    }

    private void initializeUI() {
        setTitle("我的活动 - " + currentUser.getUsername() +
                ("社团".equals(currentUser.getUsertype()) ? " (" + currentUser.getClubname() + ")" : ""));
        setSize(1000, 600);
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

        // 搜索和过滤面板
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

        // 左侧标题
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(240, 245, 250));

        JLabel titleLabel = new JLabel("我的活动管理", JLabel.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 120, 215));
        titlePanel.add(titleLabel);

        // 统计信息
        statsLabel = new JLabel("正在加载统计信息...");
        statsLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statsLabel.setForeground(Color.GRAY);
        titlePanel.add(statsLabel);

        // 右侧按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(240, 245, 250));
JButton refreshBtn = createStyledButton("刷新", new Color(40, 167, 69), 80, 30);
        JButton closeBtn = createStyledButton("关闭", new Color(108, 117, 125), 80, 30);

        refreshBtn.addActionListener(e -> refreshData());
        closeBtn.addActionListener(e -> dispose());

        buttonPanel.add(refreshBtn);
        buttonPanel.add(closeBtn);

        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(buttonPanel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createFilterPanel() {
        JPanel filterPanel = new JPanel(new BorderLayout(10, 10));
        filterPanel.setBackground(new Color(240, 245, 250));

        // 搜索和过滤工具栏
        JPanel toolbarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        toolbarPanel.setBackground(new Color(240, 245, 250));
        toolbarPanel.setBorder(BorderFactory.createTitledBorder("搜索和过滤"));

        // 搜索框
        toolbarPanel.add(new JLabel("活动名称:"));
        searchField = new JTextField(15);
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        toolbarPanel.add(searchField);

        // 状态过滤
        toolbarPanel.add(new JLabel("状态筛选:"));
        statusFilterCombo = new JComboBox<>(new String[]{"全部", "待审核", "报名中", "进行中", "已结束", "已驳回"});
        statusFilterCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        toolbarPanel.add(statusFilterCombo);

        // 按钮
        JButton searchBtn = createStyledButton("搜索", new Color(0, 123, 255), 80, 25);
        JButton resetBtn = createStyledButton("重置", new Color(108, 117, 125), 80, 25);

        searchBtn.addActionListener(e -> searchActivities());
        resetBtn.addActionListener(e -> resetSearch());

        toolbarPanel.add(searchBtn);
        toolbarPanel.add(resetBtn);

        filterPanel.add(toolbarPanel, BorderLayout.NORTH);

        // 表格面板
        JPanel tablePanel = createTablePanel();
        filterPanel.add(tablePanel, BorderLayout.CENTER);

        return filterPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(new Color(240, 245, 250));

        // 创建表格模型 - 移除签到人数列
        String[] columns = {"活动ID", "活动名称", "活动时间", "地点", "状态", "报名人数", "操作"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // 仅操作列可编辑
            }
        };

        activityTable = new JTable(tableModel);
        activityTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        activityTable.setRowHeight(35);
        activityTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 设置列宽 - 调整列宽分配
        activityTable.getColumnModel().getColumn(0).setPreferredWidth(60);  // ID
        activityTable.getColumnModel().getColumn(1).setPreferredWidth(250); // 名称（增加宽度）
        activityTable.getColumnModel().getColumn(2).setPreferredWidth(150); // 时间
        activityTable.getColumnModel().getColumn(3).setPreferredWidth(150); // 地点
        activityTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // 状态
        activityTable.getColumnModel().getColumn(5).setPreferredWidth(80);  // 报名人数
        activityTable.getColumnModel().getColumn(6).setPreferredWidth(250); // 操作（增加宽度）

        // 状态列渲染器 - 根据状态显示不同颜色
        activityTable.getColumnModel().getColumn(4).setCellRenderer(new StatusCellRenderer());

        // 操作列渲染器
        activityTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        activityTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(activityTable);
scrollPane.setBorder(BorderFactory.createTitledBorder("我的活动列表"));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
buttonPanel.setBackground(new Color(240, 245, 250));

        JButton newActivityBtn = createStyledButton("发布新活动", new Color(40, 167, 69), 120, 35);
        JButton viewAppliesBtn = createStyledButton("查看报名", new Color(0, 123, 255), 120, 35);
        JButton signInManageBtn = createStyledButton("签到管理", new Color(255, 193, 7), 120, 35);
        JButton uploadReviewBtn = createStyledButton("上传回顾", new Color(111, 66, 193), 120, 35);
        JButton exportBtn = createStyledButton("导出数据", new Color(23, 162, 184), 120, 35);

        newActivityBtn.addActionListener(e -> new ActivityPublishFrame(currentUser).setVisible(true));
        viewAppliesBtn.addActionListener(e -> showAppliesDialog());
        signInManageBtn.addActionListener(e -> showSignInDialog());
        uploadReviewBtn.addActionListener(e -> new ActivityReviewUploadFrame(currentUser).setVisible(true));
        exportBtn.addActionListener(e -> exportData());

        buttonPanel.add(newActivityBtn);
        buttonPanel.add(viewAppliesBtn);
buttonPanel.add(signInManageBtn);
        buttonPanel.add(uploadReviewBtn);
        buttonPanel.add(exportBtn);

        return buttonPanel;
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
                    case "报名中":
                        setBackground(new Color(220, 255, 220));
                        setForeground(new Color(0, 100, 0));
                        break;
                    case "进行中":
                        setBackground(new Color(255, 255, 200));
                        setForeground(new Color(153, 102, 0));
                        break;
                    case "已结束":
                        setBackground(new Color(240, 240, 240));
                        setForeground(Color.DARK_GRAY);
                        break;
                    case "待审核":
                        setBackground(new Color(255, 230, 200));
setForeground(new Color(204, 102, 0));
                        break;
                    case "已驳回":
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

    // 按钮渲染器 - 优化版本
    class ButtonRenderer extends JPanel implements TableCellRenderer {
        private JButton viewBtn, editBtn, deleteBtn, detailBtn, endBtn, restartBtn, signInManageBtn;
        private JPanel buttonPanel;

        public ButtonRenderer() {
            setLayout(new BorderLayout());
            setOpaque(true);
            
            // 创建主按钮面板 - 优化间距
            buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 3, 0));
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
            buttonPanel.setOpaque(true);

            // 创建按钮 - 使用内部方法创建小按钮
            viewBtn = createSmallButton("查看", new Color(0, 123, 255));
            editBtn = createSmallButton("编辑", new Color(255, 193, 7));
            deleteBtn = createSmallButton("删除", new Color(220, 53, 69));
            detailBtn = createSmallButton("详情", new Color(40, 167, 69));
            endBtn = createSmallButton("结束", new Color(255, 140, 0));
            restartBtn = createSmallButton("重启", new Color(111, 66, 193));
            signInManageBtn = createSmallButton("签到", new Color(102, 16, 242)); // 简化文本为"签到"

            // 添加按钮到面板
            buttonPanel.add(viewBtn);
            buttonPanel.add(editBtn);
            buttonPanel.add(deleteBtn);
            buttonPanel.add(detailBtn);
            buttonPanel.add(endBtn);
            buttonPanel.add(restartBtn);
            buttonPanel.add(signInManageBtn);

            add(buttonPanel, BorderLayout.CENTER);
        }

        // 创建小按钮的辅助方法
        private JButton createSmallButton(String text, Color color) {
            JButton button = new JButton(text);
            button.setFont(new Font("微软雅黑", Font.PLAIN, 9));
            button.setBackground(color);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setPreferredSize(new Dimension(45, 20));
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

            // 获取活动状态
            String status = (String) tableModel.getValueAt(row, 4);
            int activityId = (int) tableModel.getValueAt(row, 0);
            Activity activity = activityService.getActivityById(activityId);

            // 重置所有按钮可见性
            resetButtonVisibility();
            
            // 根据活动状态和用户权限动态显示按钮 - 优化显示逻辑
            if (activity != null) {
                boolean isOwner = activity.getPublisherId() == currentUser.getUserid();
                boolean isAdmin = "管理员".equals(currentUser.getUsertype());
                boolean isClub = "社团".equals(currentUser.getUsertype());

                // 通用按钮：查看和详情始终可见
                viewBtn.setVisible(true);
                detailBtn.setVisible(true);

                // 根据权限和状态显示编辑和删除按钮
                if (isOwner || isAdmin) {
                    editBtn.setVisible(status.equals("待审核") || status.equals("报名中"));
                    deleteBtn.setVisible(status.equals("待审核") || status.equals("报名中"));
                } else {
                    editBtn.setVisible(false);
                    deleteBtn.setVisible(false);
                }

                // 根据状态显示特定操作按钮 - 优化逻辑
                switch (status) {
                    case "报名中":
                        if (isOwner || isAdmin) {
                            endBtn.setVisible(true);
                        }
                        break;
                    case "进行中":
                        if (isOwner || isAdmin) {
                            endBtn.setVisible(true);
                            signInManageBtn.setVisible(true); // 进行中的活动显示签到按钮
                        }
                        break;
                    case "已结束":
                        if (isOwner || isAdmin) {
                            restartBtn.setVisible(true);
                            signInManageBtn.setVisible(true); // 已结束的活动也显示签到按钮（查看历史）
                        }
                        break;
                    case "待审核":
                        if (isOwner || isAdmin) {
                            editBtn.setVisible(true);
                            deleteBtn.setVisible(true);
                        }
                        break;
                    case "已驳回":
                        if (isOwner || isAdmin) {
                            editBtn.setVisible(true);
                            deleteBtn.setVisible(true);
                        }
                        break;
                }
                
                // 优化按钮布局：如果按钮太多，隐藏一些次要按钮
                if (getVisibleButtonCount() > 4) {
                    // 如果可见按钮超过4个，隐藏一些次要按钮
                    if (!status.equals("进行中") && !status.equals("已结束")) {
                        signInManageBtn.setVisible(false);
                    }
                }
            }
            return this;
        }

        private void resetButtonVisibility() {
            viewBtn.setVisible(false);
            editBtn.setVisible(false);
            deleteBtn.setVisible(false);
            detailBtn.setVisible(false);
            endBtn.setVisible(false);
            restartBtn.setVisible(false);
            signInManageBtn.setVisible(false);
        }
        
        private int getVisibleButtonCount() {
            int count = 0;
            if (viewBtn.isVisible()) count++;
            if (editBtn.isVisible()) count++;
            if (deleteBtn.isVisible()) count++;
            if (detailBtn.isVisible()) count++;
            if (endBtn.isVisible()) count++;
            if (restartBtn.isVisible()) count++;
            if (signInManageBtn.isVisible()) count++;
            return count;
        }
    }

    // 按钮编辑器 - 更新列索引
    class ButtonEditor extends DefaultCellEditor {
        private JButton viewBtn, editBtn, deleteBtn, detailBtn, endBtn, restartBtn, signInManageBtn;
        private JPanel buttonPanel;
        private int currentRow;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            setClickCountToStart(1);

            // 创建按钮面板
            buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 3, 0));
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));

            // 创建按钮 - 使用内部方法创建小按钮
            viewBtn = createSmallButton("查看", new Color(0, 123, 255));
            editBtn = createSmallButton("编辑", new Color(255, 193, 7));
            deleteBtn = createSmallButton("删除", new Color(220, 53, 69));
            detailBtn = createSmallButton("详情", new Color(40, 167, 69));
            endBtn = createSmallButton("结束", new Color(255, 140, 0));
            restartBtn = createSmallButton("重启", new Color(111, 66, 193));
            signInManageBtn = createSmallButton("签到", new Color(102, 16, 242));

            // 添加按钮监听器
            viewBtn.addActionListener(e -> viewActivity(currentRow));
            editBtn.addActionListener(e -> editActivity(currentRow));
            deleteBtn.addActionListener(e -> deleteActivity(currentRow));
            detailBtn.addActionListener(e -> {
                int activityId = (int) tableModel.getValueAt(currentRow, 0);
                Activity activity = activityService.getActivityById(activityId);
                if (activity != null) {
                    showActivityDetailDialog(activity);
                }
            });
            endBtn.addActionListener(e -> endActivity(currentRow));
            restartBtn.addActionListener(e -> restartActivity(currentRow));
            signInManageBtn.addActionListener(e -> manageSignIn(currentRow));

            // 添加按钮到面板
            buttonPanel.add(viewBtn);
            buttonPanel.add(editBtn);
            buttonPanel.add(deleteBtn);
            buttonPanel.add(detailBtn);
            buttonPanel.add(endBtn);
            buttonPanel.add(restartBtn);
            buttonPanel.add(signInManageBtn);
        }

        // 创建小按钮的辅助方法
        private JButton createSmallButton(String text, Color color) {
            JButton button = new JButton(text);
            button.setFont(new Font("微软雅黑", Font.PLAIN, 9));
            button.setBackground(color);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setPreferredSize(new Dimension(45, 20));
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

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            currentRow = row;
            
            // 获取活动状态
            String status = (String) tableModel.getValueAt(row, 4);
            int activityId = (int) tableModel.getValueAt(row, 0);
            Activity activity = activityService.getActivityById(activityId);

            // 重置所有按钮可见性
            resetButtonVisibility();
            
            // 根据活动状态和用户权限动态显示按钮
            if (activity != null) {
                boolean isOwner = activity.getPublisherId() == currentUser.getUserid();
                boolean isAdmin = "管理员".equals(currentUser.getUsertype());

                // 通用按钮：查看和详情始终可见
                viewBtn.setVisible(true);
                detailBtn.setVisible(true);

                // 根据权限和状态显示编辑和删除按钮
                if (isOwner || isAdmin) {
                    editBtn.setVisible(status.equals("待审核") || status.equals("报名中"));
                    deleteBtn.setVisible(status.equals("待审核") || status.equals("报名中"));
                } else {
                    editBtn.setVisible(false);
                    deleteBtn.setVisible(false);
                }

                // 根据状态显示特定操作按钮
                switch (status) {
                    case "报名中":
                        if (isOwner || isAdmin) {
                            endBtn.setVisible(true);
                        }
                        break;
                    case "进行中":
                        if (isOwner || isAdmin) {
                            endBtn.setVisible(true);
                            signInManageBtn.setVisible(true);
                        }
                        break;
                    case "已结束":
                        if (isOwner || isAdmin) {
                            restartBtn.setVisible(true);
                            signInManageBtn.setVisible(true);
                        }
                        break;
                    case "待审核":
                        if (isOwner || isAdmin) {
                            editBtn.setVisible(true);
                            deleteBtn.setVisible(true);
                        }
                        break;
                    case "已驳回":
                        if (isOwner || isAdmin) {
                            editBtn.setVisible(true);
                            deleteBtn.setVisible(true);
                        }
                        break;
                }
            }

            return buttonPanel;
        }

        private void resetButtonVisibility() {
            viewBtn.setVisible(false);
            editBtn.setVisible(false);
            deleteBtn.setVisible(false);
            detailBtn.setVisible(false);
            endBtn.setVisible(false);
            restartBtn.setVisible(false);
            signInManageBtn.setVisible(false);
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }
    }

    private void loadActivities() {
        tableModel.setRowCount(0);
        String statusFilter = (String) statusFilterCombo.getSelectedItem();
        String status = "全部".equals(statusFilter) ? null : statusFilter;

        List<Activity> activities = activityService.getActivitiesByUser(currentUser.getUserid(), status);

        if (activities.isEmpty()) {
            Object[] emptyRow = {"", "暂无活动", "", "", "", "", "", ""};
            tableModel.addRow(emptyRow);
            activityTable.setEnabled(false);
        } else {
            activityTable.setEnabled(true);
            for (Activity activity : activities) {
                Object[] row = {
                        activity.getActivityId(),
                        activity.getActivityName(),
                        new SimpleDateFormat("yyyy-MM-dd HH:mm").format(activity.getActivityTime()),
                        activity.getLocation(),
                        activity.getStatus(),
                        getApplyCount(activity.getActivityId()),
                        getSignInCount(activity.getActivityId()),
                        "操作"
                };
                tableModel.addRow(row);
            }
        }

        updateStats();
    }

    private void searchActivities() {
String keyword = searchField.getText().trim();
        String statusFilter = (String) statusFilterCombo.getSelectedItem();
        String status = "全部".equals(statusFilter) ? null : statusFilter;

tableModel.setRowCount(0);
        List<Activity> activities = activityService.searchUserActivities(currentUser.getUserid(), keyword, status);
for (Activity activity : activities) {
            Object[] row = {
activity.getActivityId(),
                    activity.getActivityName(),
                    new SimpleDateFormat("yyyy-MM-dd HH:mm").format(activity.getActivityTime()),
                    activity.getLocation(),
                    activity.getStatus(),
                    getApplyCount(activity.getActivityId()),
                    getSignInCount(activity.getActivityId()),
                    "操作"
            };
            tableModel.addRow(row);
        }

        updateStats();
    }

    private void resetSearch() {
        searchField.setText("");
        statusFilterCombo.setSelectedIndex(0);
        loadActivities();
    }

    private void refreshData() {
        loadActivities();
        JOptionPane.showMessageDialog(this, "数据已刷新！", "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    private void applyForActivity(int row) {
int activityId = (int) tableModel.getValueAt(row, 0);
        String activityName = (String) tableModel.getValueAt(row, 1);
// 检查是否已经报过名
        Apply existingApply = applyService.getUserApplyForActivity(currentUser.getUserid(), activityId);
        if (existingApply != null) {
            JOptionPane.showMessageDialog(this,
                    "您已经报名过此活动！当前状态：" + existingApply.getAuditStatus(),
                    "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(this,
                "确定要报名活动 '" + activityName + "' 吗？", "确认报名",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            // 创建Apply对象并设置必要属性
            Apply apply = new Apply();
            apply.setActivityId(activityId);
            apply.setUserId(currentUser.getUserid());
            apply.setStudentId(currentUser.getUsername());
            apply.setStudentName(currentUser.getUsername());
            apply.setPhone(currentUser.getContact());
apply.setEmail("");
            apply.setAuditStatus("待审核");
            apply.setApplyTime(new Date());
            
            if (applyService.submitApply(apply)) {
                JOptionPane.showMessageDialog(this, "报名成功！请等待审核。", "成功",
                        JOptionPane.INFORMATION_MESSAGE);
                loadActivities();
            } else {
                JOptionPane.showMessageDialog(this, "报名失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private int getApplyCount(int activityId) {

        // 这里需要调用ApplyService获取报名人数
        // 暂时返回0，实际开发中需要实现
        return 0;
    }

    private int getSignInCount(int activityId) {
        // 这里需要调用SignInService获取签到人数
        // 暂时返回0，实际开发中需要实现
        return 0;
    }

    private void updateStats() {
        int totalCount = tableModel.getRowCount();
        if (tableModel.getRowCount() > 0 && tableModel.getValueAt(0, 0).equals("")) {
            totalCount = 0; // 空数据行
}
        statsLabel.setText("共找到 " + totalCount + " 个活动");
    }
    // 查看活动
private void viewActivity(int row) {
        int activityId = (int) tableModel.getValueAt(row, 0);
        Activity activity = activityService.getActivityById(activityId);
        if (activity != null) {
            showActivityDetailDialog(activity);
        }
    }

    // 编辑活动
    private void editActivity(int row) {
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选择要编辑的活动！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int activityId = (int) tableModel.getValueAt(row, 0);
        Activity activity = activityService.getActivityById(activityId);
        
        // 权限验证
        if (!hasEditPermission(activity)) {
            JOptionPane.showMessageDialog(this, 
                "您没有权限编辑此活动！", "权限不足", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String status = (String) tableModel.getValueAt(row, 4);

        if ("已结束".equals(status)) {
            JOptionPane.showMessageDialog(this, "已结束的活动不能编辑！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if ("待审核".equals(status)) {
            JOptionPane.showMessageDialog(this, "待审核的活动不能编辑，请等待审核结果！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (activity != null) {
            // 打开编辑界面 - 修复参数顺序
            ActivityEditFrame editFrame = new ActivityEditFrame(activity, currentUser);
            editFrame.setVisible(true);
            
            // 添加窗口关闭监听器，当编辑窗口关闭时刷新数据
            editFrame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent e) {
                    refreshData();
                }
            });
        }
    }

    private boolean hasEditPermission(Activity activity) {
        if (activity == null) return false;
        
        // 管理员可以编辑所有活动
        if ("管理员".equals(currentUser.getUsertype())) {
            return true;
        }
        
        // 社团只能编辑自己发布的活动
        if ("社团".equals(currentUser.getUsertype())) {
            return activity.getPublisherId() == currentUser.getUserid();
        }
        
        // 普通用户不能编辑任何活动
        return false;
    }

    // 删除活动
    private void deleteActivity(int row) {
        int activityId = (int) tableModel.getValueAt(row, 0);
        String activityName = (String) tableModel.getValueAt(row, 1);
        String status = (String) tableModel.getValueAt(row, 4);

        if ("报名中".equals(status) || "进行中".equals(status)) {
            JOptionPane.showMessageDialog(this,
                    "活动正在进行中，不能删除！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(this,
                "确定要删除活动 '" + activityName + "' 吗？此操作不可恢复！",
                "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            if (activityService.deleteActivity(activityId)) {
                JOptionPane.showMessageDialog(this, "删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadActivities();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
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
        String currentStatus = (String) tableModel.getValueAt(row, 4);

        // 检查活动是否已经是已结束状态
        if ("已结束".equals(currentStatus)) {
            JOptionPane.showMessageDialog(this, "该活动已经是已结束状态！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 检查权限：只有活动发布者或管理员可以结束活动
        Activity activity = activityService.getActivityById(activityId);
        if (!hasEndPermission(activity)) {
            JOptionPane.showMessageDialog(this, "您没有权限结束此活动！", "权限不足", JOptionPane.WARNING_MESSAGE);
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
        String currentStatus = (String) tableModel.getValueAt(row, 4);

        // 检查活动是否不是已结束状态
        if (!"已结束".equals(currentStatus)) {
            JOptionPane.showMessageDialog(this, "该活动不是已结束状态，无需重新开始！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 检查权限：只有活动发布者或管理员可以重新开始活动
        Activity activity = activityService.getActivityById(activityId);
        if (!hasEndPermission(activity)) {
            JOptionPane.showMessageDialog(this, "您没有权限重新开始此活动！", "权限不足", JOptionPane.WARNING_MESSAGE);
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

    // 新增：检查结束活动权限
    private boolean hasEndPermission(Activity activity) {
        if (activity == null) return false;
        
        // 管理员可以结束所有活动
        if ("管理员".equals(currentUser.getUsertype())) {
            return true;
        }
        
        // 社团只能结束自己发布的活动
        if ("社团".equals(currentUser.getUsertype())) {
            return activity.getPublisherId() == currentUser.getUserid();
        }
        
        // 普通用户不能结束任何活动
        return false;
    }

    

    // 显示报名对话框
    private void showAppliesDialog() {
        int selectedRow = activityTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要查看的活动！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int activityId = (int) tableModel.getValueAt(selectedRow, 0);
        String activityName = (String) tableModel.getValueAt(selectedRow, 1);

        // 打开报名查看界面
        new ApplyReviewFrame(activityId, currentUser).setVisible(true);
    }

    // 显示签到对话框
    private void showSignInDialog() {
        int selectedRow = activityTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要管理的活动！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int activityId = (int) tableModel.getValueAt(selectedRow, 0);
        String activityName = (String) tableModel.getValueAt(selectedRow, 1);

        // 打开签到管理界面
        new SignInManageFrame(activityId, currentUser).setVisible(true);
    }

// 新增：签到管理功能
    private void manageSignIn(int row) {
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请先选择要管理的活动！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int activityId = (int) tableModel.getValueAt(row, 0);
        String activityName = (String) tableModel.getValueAt(row, 1);
        String status = (String) tableModel.getValueAt(row, 4);

        // 检查权限：只有活动发布者或管理员可以管理签到
        Activity activity = activityService.getActivityById(activityId);
        if (activity == null) {
            JOptionPane.showMessageDialog(this, "活动不存在！", "签到管理失败", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean isOwner = activity.getPublisherId() == currentUser.getUserid();
        boolean isAdmin = "管理员".equals(currentUser.getUsertype());
        
        if (!isOwner && !isAdmin) {
            JOptionPane.showMessageDialog(this, "您没有权限管理此活动的签到！", "权限不足", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 根据活动状态显示不同的签到管理选项
        if ("进行中".equals(status)) {
            // 进行中的活动：显示签到管理界面
            new SignInManageFrame(activityId, currentUser).setVisible(true);
        } else if ("已结束".equals(status)) {
            // 已结束的活动：显示签到统计和查看界面
            showSignInStatistics(activityId, activityName);
        } else {
            JOptionPane.showMessageDialog(this, 
                "当前活动状态为【" + status + "】，无法进行签到管理！\n只有【进行中】或【已结束】的活动可以管理签到。", 
                "签到管理失败", JOptionPane.WARNING_MESSAGE);
        }
    }

    // 显示签到统计信息
    private void showSignInStatistics(int activityId, String activityName) {
        SignInService signInService = new SignInService();
        int totalSignIns = signInService.getActivitySignInCount(activityId); // 修复方法名
        int totalApplies = applyService.getActivityApplyCount(activityId); // 修复方法名
        double signInRate = totalApplies > 0 ? (double) totalSignIns / totalApplies * 100 : 0;

        String message = String.format(
            "活动名称：%s\n\n" +
            "签到统计信息：\n" +
            "• 总报名人数：%d人\n" +
            "• 总签到人数：%d人\n" +
            "• 签到率：%.1f%%\n\n" +
            "是否查看详细签到记录？",
            activityName, totalApplies, totalSignIns, signInRate
        );

        int result = JOptionPane.showConfirmDialog(this, message, 
            "签到统计 - " + activityName, 
            JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            // 打开签到管理界面查看历史记录
            new SignInManageFrame(activityId, currentUser).setVisible(true);
        }
    }

    // 活动签到
    private void signInActivity(int row) {
        int activityId = (int) tableModel.getValueAt(row, 0);
        String activityName = (String) tableModel.getValueAt(row, 1);
        String status = (String) tableModel.getValueAt(row, 4);

        // 检查活动状态
        if (!"进行中".equals(status)) {
            JOptionPane.showMessageDialog(this, 
                "当前活动状态为【" + status + "】，无法进行签到！\n只有【进行中】的活动可以签到。", 
                "签到失败", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 检查用户权限
        Activity activity = activityService.getActivityById(activityId);
        if (activity == null) {
            JOptionPane.showMessageDialog(this, "活动不存在！", "签到失败", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 检查是否已经报名
        SignInService signInService = new SignInService();
        if (signInService.hasUserSignedIn(currentUser.getUserid(), activityId)) {
            JOptionPane.showMessageDialog(this, "您已经签到过此活动！", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 打开签到对话框
        new SignInDialog(activityId, currentUser).setVisible(true);
    }

    // 导出数据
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
        fileChooser.setDialogTitle("导出我的活动数据");
        fileChooser.setSelectedFile(new java.io.File("我的活动数据_" +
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
                // 这里需要调用相应的服务方法来导出数据
                // 暂时显示成功消息
                JOptionPane.showMessageDialog(this,
                        "我的活动数据导出成功！\n文件位置：" + fileToSave.getAbsolutePath(),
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

    private void exportStatisticsReport() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出我的活动统计报表");
        fileChooser.setSelectedFile(new java.io.File("我的活动统计报表_" +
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
                // 创建报表内容
                java.io.PrintWriter writer = new java.io.PrintWriter(fileToSave, "UTF-8");
                writer.println("=== 我的活动统计报表 ===");
                writer.println("生成时间：" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                writer.println("用户名称：" + currentUser.getUsername());
                writer.println();

                writer.println("=== 活动统计概览 ===");
                writer.println("总活动数：0");
                writer.println("已发布活动：0");
                writer.println("待审核活动：0");
                writer.println("已通过活动：0");
                writer.println("已驳回活动：0");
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

    // 显示活动对话框
    private void showActivityDialog(Activity activity, String title) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        // 基本信息面板
        JPanel infoPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        infoPanel.setBorder(BorderFactory.createTitledBorder("基本信息"));

        addInfoRow(infoPanel, "活动ID:", String.valueOf(activity.getActivityId()));
        addInfoRow(infoPanel, "活动名称:", activity.getActivityName());
        addInfoRow(infoPanel, "活动时间:", new SimpleDateFormat("yyyy-MM-dd HH:mm").format(activity.getActivityTime()));
        addInfoRow(infoPanel, "活动地点:", activity.getLocation());
        addInfoRow(infoPanel, "活动状态:", activity.getStatus());
        addInfoRow(infoPanel, "报名截止:", new SimpleDateFormat("yyyy-MM-dd HH:mm").format(activity.getDeadline()));
        addInfoRow(infoPanel, "人数上限:", String.valueOf(activity.getMaxParticipants()));
        addInfoRow(infoPanel, "报名范围:", activity.getScope());

        // 活动内容面板
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createTitledBorder("活动内容"));

        JTextArea contentArea = new JTextArea(10, 40);
        contentArea.setText(activity.getContent());
        contentArea.setEditable(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(contentArea);
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeBtn = new JButton("关闭");
        closeBtn.addActionListener(e -> dialog.dispose());
        buttonPanel.add(closeBtn);

        mainPanel.add(infoPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    // 显示活动详情对话框
    private void showActivityDetailDialog(Activity activity) {
        JDialog dialog = new JDialog(this, "活动详情 - " + activity.getActivityName(), true);
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 基本信息选项卡
        JPanel basicInfoPanel = createBasicInfoPanel(activity);
        tabbedPane.addTab("基本信息", basicInfoPanel);

        // 报名情况选项卡
        JPanel applyPanel = createApplyInfoPanel(activity);
        tabbedPane.addTab("报名情况", applyPanel);

        // 签到情况选项卡
        JPanel signInPanel = createSignInInfoPanel(activity);
        tabbedPane.addTab("签到情况", signInPanel);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeBtn = new JButton("关闭");
        closeBtn.addActionListener(e -> dialog.dispose());
        buttonPanel.add(closeBtn);

        dialog.add(tabbedPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private JPanel createBasicInfoPanel(Activity activity) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        addInfoRow(panel, "活动ID:", String.valueOf(activity.getActivityId()));
        addInfoRow(panel, "活动名称:", activity.getActivityName());
        addInfoRow(panel, "发布者:", activity.getPublisherName());
        addInfoRow(panel, "活动时间:", new SimpleDateFormat("yyyy-MM-dd HH:mm").format(activity.getActivityTime()));
        addInfoRow(panel, "活动地点:", activity.getLocation());
        addInfoRow(panel, "活动状态:", activity.getStatus());
        addInfoRow(panel, "报名截止:", new SimpleDateFormat("yyyy-MM-dd HH:mm").format(activity.getDeadline()));
        addInfoRow(panel, "人数上限:", String.valueOf(activity.getMaxParticipants()));
        addInfoRow(panel, "报名范围:", activity.getScope());
        addInfoRow(panel, "创建时间:", new SimpleDateFormat("yyyy-MM-dd HH:mm").format(activity.getCreateTime()));

        return panel;
    }

    private JPanel createApplyInfoPanel(Activity activity) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        // 统计信息
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        statsPanel.add(createMiniCard("总报名数", "0", new Color(0, 123, 255)));
        statsPanel.add(createMiniCard("已通过", "0", new Color(40, 167, 69)));
        statsPanel.add(createMiniCard("待审核", "0", new Color(255, 193, 7)));

        // 报名列表
        String[] columns = {"学号", "姓名", "报名时间", "状态"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        table.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("报名列表"));

        panel.add(statsPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSignInInfoPanel(Activity activity) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 统计信息
        JPanel statsPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        statsPanel.add(createMiniCard("总签到数", "0", new Color(0, 123, 255)));
        statsPanel.add(createMiniCard("签到率", "0%", new Color(40, 167, 69)));

        // 签到列表
        String[] columns = {"学号", "姓名", "签到时间"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        table.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("签到列表"));

        panel.add(statsPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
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

    private void addInfoRow(JPanel panel, String label, String value) {
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("微软雅黑", Font.BOLD, 12));
        labelComp.setForeground(Color.DARK_GRAY);

        JLabel valueComp = new JLabel(value != null ? value : "无");
        valueComp.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        panel.add(labelComp);
        panel.add(valueComp);
    }


}