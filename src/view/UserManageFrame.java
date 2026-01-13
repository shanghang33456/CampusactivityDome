package view;

import entity.User;
import service.UserService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class UserManageFrame extends JFrame {
    private User currentUser;
    private UserService userService = new UserService();

    // 界面组件
    private DefaultTableModel tableModel;
    private JTable userTable;
    private JTextField searchField;
    private JComboBox<String> userTypeCombo;
    private JComboBox<String> statusCombo;
    private JLabel statsLabel;

    public UserManageFrame(User currentUser) {
        this.currentUser = currentUser;
        initializeUI();
        loadUserData();
    }

    private void initializeUI() {
        setTitle("用户管理 - " + currentUser.getUsername());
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

        JLabel titleLabel = new JLabel("用户管理", JLabel.LEFT);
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
        toolbarPanel.add(new JLabel("搜索:"));
        searchField = new JTextField(15);
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        toolbarPanel.add(searchField);

        // 用户类型过滤
        toolbarPanel.add(new JLabel("用户类型:"));
        userTypeCombo = new JComboBox<>(new String[]{"全部", "管理员", "社团", "普通用户"});
        userTypeCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        toolbarPanel.add(userTypeCombo);

        // 状态过滤
        toolbarPanel.add(new JLabel("状态:"));
        statusCombo = new JComboBox<>(new String[]{"全部", "正常", "禁用"});
        statusCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        toolbarPanel.add(statusCombo);

        // 按钮
        JButton searchBtn = createStyledButton("搜索", new Color(0, 123, 255), 80, 25);
        JButton resetBtn = createStyledButton("重置", new Color(108, 117, 125), 80, 25);
        JButton addUserBtn = createStyledButton("添加用户", new Color(40, 167, 69), 100, 25);

        searchBtn.addActionListener(e -> searchUsers());
        resetBtn.addActionListener(e -> resetSearch());
        addUserBtn.addActionListener(e -> showAddUserDialog());

        toolbarPanel.add(searchBtn);
        toolbarPanel.add(resetBtn);
        toolbarPanel.add(addUserBtn);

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
        String[] columns = {"选择", "用户ID", "用户名", "用户类型", "社团名称", "联系方式", "注册时间", "最后登录", "状态", "操作"};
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
                return column == 0 || column == 9; // 选择、操作列可编辑
            }
        };

        userTable = new JTable(tableModel);
        userTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        userTable.setRowHeight(35);
        userTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 设置列宽
        userTable.getColumnModel().getColumn(0).setPreferredWidth(40);   // 选择
        userTable.getColumnModel().getColumn(1).setPreferredWidth(60);   // 用户ID
        userTable.getColumnModel().getColumn(2).setPreferredWidth(100);  // 用户名
        userTable.getColumnModel().getColumn(3).setPreferredWidth(80);   // 用户类型
        userTable.getColumnModel().getColumn(4).setPreferredWidth(120);  // 社团名称
        userTable.getColumnModel().getColumn(5).setPreferredWidth(100);  // 联系方式
        userTable.getColumnModel().getColumn(6).setPreferredWidth(120);   // 注册时间
        userTable.getColumnModel().getColumn(7).setPreferredWidth(120);  // 最后登录
        userTable.getColumnModel().getColumn(8).setPreferredWidth(60);    // 状态
        userTable.getColumnModel().getColumn(9).setPreferredWidth(150);  // 操作

        // 状态列渲染器
        userTable.getColumnModel().getColumn(8).setCellRenderer(new StatusCellRenderer());

        // 操作列渲染器
        userTable.getColumnModel().getColumn(9).setCellRenderer(new ButtonRenderer());
        userTable.getColumnModel().getColumn(9).setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("用户列表"));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    // 在createButtonPanel方法中添加统计按钮
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(240, 245, 250));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
    
        JButton selectAllBtn = createStyledButton("全选", new Color(0, 123, 255), 100, 35);
        JButton selectNoneBtn = createStyledButton("全不选", new Color(108, 117, 125), 100, 35);
        JButton enableBtn = createStyledButton("启用用户", new Color(40, 167, 69), 100, 35);
        JButton disableBtn = createStyledButton("禁用用户", new Color(220, 53, 69), 100, 35);
        JButton resetPwdBtn = createStyledButton("重置密码", new Color(255, 193, 7), 100, 35);
        JButton deleteBtn = createStyledButton("删除用户", new Color(108, 117, 125), 100, 35);
        JButton exportBtn = createStyledButton("导出Excel", new Color(111, 66, 193), 100, 35);
        // 添加统计按钮
        JButton statsBtn = createStyledButton("用户统计", new Color(23, 162, 184), 100, 35);
    
        selectAllBtn.addActionListener(e -> selectAll());
        selectNoneBtn.addActionListener(e -> selectNone());
        enableBtn.addActionListener(e -> batchEnableUsers());
        disableBtn.addActionListener(e -> batchDisableUsers());
        resetPwdBtn.addActionListener(e -> batchResetPassword());
        deleteBtn.addActionListener(e -> batchDeleteUsers());
        exportBtn.addActionListener(e -> exportToExcel());
        statsBtn.addActionListener(e -> showUserStats());
    
        buttonPanel.add(selectAllBtn);
        buttonPanel.add(selectNoneBtn);
        buttonPanel.add(enableBtn);
        buttonPanel.add(disableBtn);
        buttonPanel.add(resetPwdBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(exportBtn);
        buttonPanel.add(statsBtn);  // 添加统计按钮
    
        return buttonPanel;
    }
    
    // 添加显示统计窗口的方法
    private void showUserStats() {
        UserStatsFrame statsFrame = new UserStatsFrame(currentUser);
        statsFrame.setVisible(true);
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
                    case "正常":
                        setBackground(new Color(220, 255, 220));
                        setForeground(new Color(0, 100, 0));
                        break;
                    case "禁用":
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

    // 按钮渲染器 - 优化按钮样式和交互
    class ButtonRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        private JButton editBtn, resetBtn, statusBtn, detailBtn;

        public ButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 3, 0));
            setOpaque(true);
            setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));

            editBtn = createSmallButton("编辑", new Color(0, 123, 255));
            resetBtn = createSmallButton("重置", new Color(255, 193, 7));
            statusBtn = createSmallButton("启用", new Color(40, 167, 69));
            detailBtn = createSmallButton("详情", new Color(111, 66, 193));

            // 添加按钮悬停效果
            addHoverEffect(editBtn);
            addHoverEffect(resetBtn);
            addHoverEffect(statusBtn);
            addHoverEffect(detailBtn);

            add(editBtn);
            add(resetBtn);
            add(statusBtn);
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
            
            // 根据用户状态更新按钮文本和颜色
            if (row >= 0 && row < tableModel.getRowCount()) {
                String status = (String) tableModel.getValueAt(row, 8);
                if ("正常".equals(status)) {
                    statusBtn.setText("禁用");
                    statusBtn.setBackground(new Color(220, 53, 69));
                } else {
                    statusBtn.setText("启用");
                    statusBtn.setBackground(new Color(40, 167, 69));
                }
            }
            
            return this;
        }

        private JButton createSmallButton(String text, Color color) {
            JButton button = new JButton(text);
            button.setFont(new Font("微软雅黑", Font.PLAIN, 9));
            button.setBackground(color);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setPreferredSize(new Dimension(40, 18));
            button.setMargin(new Insets(1, 2, 1, 2));
            return button;
        }

        private void addHoverEffect(JButton button) {
            Color originalColor = button.getBackground();
            button.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    button.setBackground(originalColor.darker());
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    button.setBackground(originalColor);
                }
            });
        }
    }

    // 按钮编辑器 - 优化交互体验
    class ButtonEditor extends javax.swing.AbstractCellEditor implements javax.swing.table.TableCellEditor {
        private JPanel panel;
        private JButton editBtn, resetBtn, statusBtn, detailBtn;
        private int currentRow;

        public ButtonEditor(JCheckBox checkBox) {
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 3, 0));
            panel.setOpaque(true);
            panel.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));

            editBtn = createSmallButton("编辑", new Color(0, 123, 255));
            resetBtn = createSmallButton("重置", new Color(255, 193, 7));
            statusBtn = createSmallButton("启用", new Color(40, 167, 69));
            detailBtn = createSmallButton("详情", new Color(111, 66, 193));

            // 添加按钮悬停效果
            addHoverEffect(editBtn);
            addHoverEffect(resetBtn);
            addHoverEffect(statusBtn);
            addHoverEffect(detailBtn);

            panel.add(editBtn);
            panel.add(resetBtn);
            panel.add(statusBtn);
            panel.add(detailBtn);

            // 添加按钮事件
            editBtn.addActionListener(e -> {
                fireEditingStopped();
                editUser(currentRow);
            });

            resetBtn.addActionListener(e -> {
                fireEditingStopped();
                resetPassword(currentRow);
            });

            statusBtn.addActionListener(e -> {
                fireEditingStopped();
                toggleUserStatus(currentRow);
            });

            detailBtn.addActionListener(e -> {
                fireEditingStopped();
                showUserDetail(currentRow);
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            currentRow = row;
            updateButtonStates(row);
            
            if (isSelected) {
                panel.setBackground(table.getSelectionBackground());
            } else {
                panel.setBackground(table.getBackground());
            }
            
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "操作";
        }

        private void updateButtonStates(int row) {
            String status = (String) tableModel.getValueAt(row, 8);
            if ("正常".equals(status)) {
                statusBtn.setText("禁用");
                statusBtn.setBackground(new Color(220, 53, 69));
            } else {
                statusBtn.setText("启用");
                statusBtn.setBackground(new Color(40, 167, 69));
            }
        }

        private JButton createSmallButton(String text, Color color) {
            JButton button = new JButton(text);
            button.setFont(new Font("微软雅黑", Font.PLAIN, 9));
            button.setBackground(color);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setPreferredSize(new Dimension(40, 18));
            button.setMargin(new Insets(1, 2, 1, 2));
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            return button;
        }

        private void addHoverEffect(JButton button) {
            Color originalColor = button.getBackground();
            button.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    button.setBackground(originalColor.darker());
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    button.setBackground(originalColor);
                }
            });
        }
    }

    private void loadUserData() {
        tableModel.setRowCount(0);
        List<User> users = userService.getAllUsers();

        if (users.isEmpty()) {
            Object[] emptyRow = {false, "", "暂无用户数据", "", "", "", "", "", "", ""};
            tableModel.addRow(emptyRow);
            userTable.setEnabled(false);
        } else {
            userTable.setEnabled(true);
            for (User user : users) {
                Object[] row = {
                        false, // 选择框
                        user.getUserid(),
                        user.getUsername(),
                        user.getUsertype(),
                        user.getClubname() != null ? user.getClubname() : "",
                        user.getContact() != null ? user.getContact() : "",
                        user.getCreateTime() != null ? user.getCreateTime().toString() : "",
                        user.getLastLogin() != null ? user.getLastLogin().toString() : "从未登录",
                        user.getStatus() != null ? user.getStatus() : "正常",
                        "操作" // 操作按钮
                };
                tableModel.addRow(row);
            }
        }

        updateStats();
    }

    private void searchUsers() {
        String keyword = searchField.getText().trim();
        String userType = (String) userTypeCombo.getSelectedItem();
        String status = (String) statusCombo.getSelectedItem();

        userType = "全部".equals(userType) ? null : userType;
        status = "全部".equals(status) ? null : status;

        tableModel.setRowCount(0);
        List<User> users = userService.searchUsers(keyword, userType, status);

        for (User user : users) {
            Object[] row = {
                    false,
                    user.getUserid(),
                    user.getUsername(),
                    user.getUsertype(),
                    user.getClubname() != null ? user.getClubname() : "",
                    user.getContact() != null ? user.getContact() : "",
                    user.getCreateTime() != null ? user.getCreateTime().toString() : "",
                    user.getLastLogin() != null ? user.getLastLogin().toString() : "从未登录",
                    user.getStatus() != null ? user.getStatus() : "正常",
                    "操作"
            };
            tableModel.addRow(row);
        }

        updateStats();
    }

    private void resetSearch() {
        searchField.setText("");
        userTypeCombo.setSelectedIndex(0);
        statusCombo.setSelectedIndex(0);
        loadUserData();
    }

    private void refreshData() {
        loadUserData();
        JOptionPane.showMessageDialog(this, "数据已刷新！", "提示", JOptionPane.INFORMATION_MESSAGE);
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

    private int[] getSelectedUserIds() {
        java.util.List<Integer> selectedIds = new java.util.ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Boolean selected = (Boolean) tableModel.getValueAt(i, 0);
            if (selected != null && selected) {
                int userId = (int) tableModel.getValueAt(i, 1);
                selectedIds.add(userId);
            }
        }

        int[] ids = new int[selectedIds.size()];
        for (int i = 0; i < selectedIds.size(); i++) {
            ids[i] = selectedIds.get(i);
        }
        return ids;
    }

    private void updateStats() {
        int totalCount = tableModel.getRowCount();
        if (tableModel.getRowCount() > 0 && tableModel.getValueAt(0, 0).equals("")) {
            totalCount = 0; // 空数据行
        }
        statsLabel.setText("共找到 " + totalCount + " 个用户");
    }
    private void showAddUserDialog() {
        JDialog dialog = new JDialog(this, "添加用户", true);
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 表单面板
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createTitledBorder("用户信息"));

        // 用户名
        JPanel userPanel = createFormRow("用户名*:", 0);
        JTextField usernameField = new JTextField();
        userPanel.add(usernameField);
        formPanel.add(userPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 密码
        JPanel passPanel = createFormRow("密码*:", 0);
        JPasswordField passwordField = new JPasswordField();
        passPanel.add(passwordField);
        formPanel.add(passPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 用户类型
        JPanel typePanel = createFormRow("用户类型*:", 0);
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"普通用户", "社团", "管理员"});
        typePanel.add(typeCombo);
        formPanel.add(typePanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 社团名称
        JPanel clubPanel = createFormRow("社团名称:", 0);
        JTextField clubField = new JTextField();
        clubPanel.add(clubField);
        formPanel.add(clubPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 联系方式
        JPanel contactPanel = createFormRow("联系方式:", 0);
        JTextField contactField = new JTextField();
        contactPanel.add(contactField);
        formPanel.add(contactPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("保存");
        JButton cancelBtn = new JButton("取消");

        saveBtn.addActionListener(e -> {
            // 验证并保存用户
            if (saveNewUser(usernameField.getText(), new String(passwordField.getPassword()),
                    (String) typeCombo.getSelectedItem(), clubField.getText(), contactField.getText())) {
                dialog.dispose();
                loadUserData();
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private boolean saveNewUser(String username, String password, String userType, String clubName, String contact) {
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "密码长度不能少于6个字符！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setUsertype(userType);
        user.setClubname("社团".equals(userType) ? clubName : null);
        user.setContact(contact);
        user.setStatus("正常");

        if (userService.registerUser(user)) {
            JOptionPane.showMessageDialog(this, "用户添加成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            return true;
        } else {
            JOptionPane.showMessageDialog(this, "用户添加失败！用户名可能已存在。", "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private JPanel createFormRow(String label, int type) {
        JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        rowPanel.setBackground(Color.WHITE);
        rowPanel.setMaximumSize(new Dimension(350, 35));

        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("微软雅黑", Font.BOLD, 12));
        labelComp.setPreferredSize(new Dimension(80, 25));
        rowPanel.add(labelComp);

        return rowPanel;
    }

    private void editUser(int row) {
        int userId = (int) tableModel.getValueAt(row, 1);
        String username = (String) tableModel.getValueAt(row, 2);

        User user = userService.getUserById(userId);
        if (user != null) {
            showEditUserDialog(user);
        }
    }

    private void showEditUserDialog(User user) {
        JDialog dialog = new JDialog(this, "编辑用户 - " + user.getUsername(), true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createTitledBorder("编辑用户信息"));

        // 用户名
        JPanel userPanel = createFormRow("用户名*:", 0);
        JTextField usernameField = new JTextField(user.getUsername());
        usernameField.setEnabled(false); // 用户名不可修改
        userPanel.add(usernameField);
        formPanel.add(userPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 用户类型
        JPanel typePanel = createFormRow("用户类型*:", 0);
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"普通用户", "社团", "管理员"});
        typeCombo.setSelectedItem(user.getUsertype());
        typePanel.add(typeCombo);
        formPanel.add(typePanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 社团名称
        JPanel clubPanel = createFormRow("社团名称:", 0);
        JTextField clubField = new JTextField(user.getClubname() != null ? user.getClubname() : "");
        clubPanel.add(clubField);
        formPanel.add(clubPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 联系方式
        JPanel contactPanel = createFormRow("联系方式:", 0);
        JTextField contactField = new JTextField(user.getContact() != null ? user.getContact() : "");
        contactPanel.add(contactField);
        formPanel.add(contactPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 状态
        JPanel statusPanel = createFormRow("状态:", 0);
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"正常", "禁用"});
        statusCombo.setSelectedItem(user.getStatus() != null ? user.getStatus() : "正常");
        statusPanel.add(statusCombo);
        formPanel.add(statusPanel);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("保存");
        JButton cancelBtn = new JButton("取消");

        saveBtn.addActionListener(e -> {
            if (updateUser(user.getUserid(), (String) typeCombo.getSelectedItem(),
                    clubField.getText(), contactField.getText(), (String) statusCombo.getSelectedItem())) {
                dialog.dispose();
                loadUserData();
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private boolean updateUser(int userId, String userType, String clubName, String contact, String status) {
        User user = new User();
        user.setUserid(userId);
        user.setUsertype(userType);
        user.setClubname("社团".equals(userType) ? clubName : null);
        user.setContact(contact);
        user.setStatus(status);

        if (userService.updateUser(user)) {
            JOptionPane.showMessageDialog(this, "用户信息更新成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            return true;
        } else {
            JOptionPane.showMessageDialog(this, "用户信息更新失败！", "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void resetPassword(int row) {
        int userId = (int) tableModel.getValueAt(row, 1);
        String username = (String) tableModel.getValueAt(row, 2);

        int result = JOptionPane.showConfirmDialog(this,
                "确定要重置用户 '" + username + "' 的密码吗？\n新密码将设置为: 123456",
                "确认重置密码", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            if (userService.resetPassword(userId, "123456")) {
                JOptionPane.showMessageDialog(this, "密码重置成功！新密码: 123456", "成功",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "密码重置失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void toggleUserStatus(int row) {
        int userId = (int) tableModel.getValueAt(row, 1);
        String username = (String) tableModel.getValueAt(row, 2);
        String currentStatus = (String) tableModel.getValueAt(row, 8);

        String newStatus = "正常".equals(currentStatus) ? "禁用" : "正常";
        String action = "正常".equals(currentStatus) ? "禁用" : "启用";

        int result = JOptionPane.showConfirmDialog(this,
                "确定要" + action + "用户 '" + username + "' 吗？",
                "确认" + action + "用户", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            if (userService.updateUserStatus(userId, newStatus)) {
                JOptionPane.showMessageDialog(this, "用户" + action + "成功！", "成功",
                        JOptionPane.INFORMATION_MESSAGE);
                loadUserData();
            } else {
                JOptionPane.showMessageDialog(this, "用户" + action + "失败！", "错误",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showUserDetail(int row) {
        int userId = (int) tableModel.getValueAt(row, 1);
        User user = userService.getUserById(userId);

        if (user != null) {
            showUserDetailDialog(user);
        }
    }

    private void showUserDetailDialog(User user) {
        JDialog dialog = new JDialog(this, "用户详情 - " + user.getUsername(), true);
        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(this);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 用户信息面板
        JPanel infoPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        infoPanel.setBorder(BorderFactory.createTitledBorder("用户详细信息"));

        addDetailRow(infoPanel, "用户ID:", String.valueOf(user.getUserid()));
        addDetailRow(infoPanel, "用户名:", user.getUsername());
        addDetailRow(infoPanel, "用户类型:", user.getUsertype());
        addDetailRow(infoPanel, "社团名称:", user.getClubname() != null ? user.getClubname() : "无");
        addDetailRow(infoPanel, "联系方式:", user.getContact() != null ? user.getContact() : "未设置");
        addDetailRow(infoPanel, "用户状态:", user.getStatus() != null ? user.getStatus() : "正常");
        addDetailRow(infoPanel, "注册时间:", user.getCreateTime() != null ? user.getCreateTime().toString() : "未知");
        addDetailRow(infoPanel, "最后登录:", user.getLastLogin() != null ? user.getLastLogin().toString() : "从未登录");
        addDetailRow(infoPanel, "登录次数:", user.getLoginCount() > 0 ? String.valueOf(user.getLoginCount()) : "0");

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

    private void batchEnableUsers() {
        int[] selectedIds = getSelectedUserIds();
        if (selectedIds.length == 0) {
            JOptionPane.showMessageDialog(this, "请先选择要启用的用户！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(this,
                "确定要启用选中的" + selectedIds.length + "个用户吗？",
                "确认批量启用", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            if (userService.batchUpdateUserStatus(selectedIds, "正常")) {
                JOptionPane.showMessageDialog(this, "批量启用成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadUserData();
            } else {
                JOptionPane.showMessageDialog(this, "批量启用失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void batchDisableUsers() {
        int[] selectedIds = getSelectedUserIds();
        if (selectedIds.length == 0) {
            JOptionPane.showMessageDialog(this, "请先选择要禁用的用户！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(this,
                "确定要禁用选中的" + selectedIds.length + "个用户吗？",
                "确认批量禁用", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            if (userService.batchUpdateUserStatus(selectedIds, "禁用")) {
                JOptionPane.showMessageDialog(this, "批量禁用成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadUserData();
            } else {
                JOptionPane.showMessageDialog(this, "批量禁用失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void batchResetPassword() {
        int[] selectedIds = getSelectedUserIds();
        if (selectedIds.length == 0) {
            JOptionPane.showMessageDialog(this, "请先选择要重置密码的用户！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(this,
                "确定要重置选中" + selectedIds.length + "个用户的密码吗？\n新密码将统一设置为: 123456",
                "确认批量重置密码", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            if (userService.batchResetPassword(selectedIds, "123456")) {
                JOptionPane.showMessageDialog(this,
                        "批量重置密码成功！新密码: 123456", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadUserData();
            } else {
                JOptionPane.showMessageDialog(this, "批量重置密码失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void batchDeleteUsers() {
        int[] selectedIds = getSelectedUserIds();
        if (selectedIds.length == 0) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的用户！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(this,
                "确定要删除选中的" + selectedIds.length + "个用户吗？\n此操作不可恢复！",
                "确认批量删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            if (userService.batchDeleteUsers(selectedIds)) {
                JOptionPane.showMessageDialog(this, "批量删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadUserData();
            } else {
                JOptionPane.showMessageDialog(this, "批量删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportToExcel() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出用户数据");
        fileChooser.setSelectedFile(new File("用户数据_" +
                new java.text.SimpleDateFormat("yyyyMMdd_HHmmss").format(new java.util.Date()) + ".xlsx"));

        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getPath();
            if (userService.exportUsersToExcel(filePath)) {
                JOptionPane.showMessageDialog(this, "导出成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "导出失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }


}