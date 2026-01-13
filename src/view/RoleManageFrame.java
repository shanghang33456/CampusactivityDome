package view;

import entity.User;
import service.UserService;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Arrays;

public class RoleManageFrame extends JFrame {
    private User currentAdmin;
    private UserService userService = new UserService();

    // 界面组件
    private JTable userTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> roleFilterCombo;
    private JComboBox<String> statusFilterCombo;

    // 角色定义 - 修复：统一使用"社团"而不是"社团用户"
    private static final String[] USER_ROLES = {"管理员", "社团", "普通用户"};
    private static final String[] USER_STATUS = {"正常", "禁用"};

    public RoleManageFrame(User currentAdmin) {
        this.currentAdmin = currentAdmin;
        initializeUI();
        loadUserData();
    }

    private void initializeUI() {
        setTitle("用户角色管理 - " + currentAdmin.getUsername());
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(240, 245, 250));

        // 顶部标题和搜索面板
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // 用户列表表格
        JPanel tablePanel = createTablePanel();
        mainPanel.add(tablePanel, BorderLayout.CENTER);

        // 底部操作面板
        JPanel actionPanel = createActionPanel();
        mainPanel.add(actionPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(240, 245, 250));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // 左侧标题
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(240, 245, 250));

        JLabel titleLabel = new JLabel("用户角色管理", JLabel.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 120, 215));
        titlePanel.add(titleLabel);

        // 右侧搜索和筛选面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchPanel.setBackground(new Color(240, 245, 250));

        // 搜索框
        searchField = new JTextField(15);
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        searchField.setToolTipText("输入用户名、学号或联系方式进行搜索");

        JButton searchBtn = createStyledButton("搜索", new Color(40, 167, 69), 80, 30);
        searchBtn.addActionListener(e -> searchUsers());

        // 角色筛选
        JLabel roleLabel = new JLabel("角色:");
        roleFilterCombo = new JComboBox<>(USER_ROLES);
        roleFilterCombo.insertItemAt("全部", 0);
        roleFilterCombo.setSelectedIndex(0);

        // 状态筛选
        JLabel statusLabel = new JLabel("状态:");
        statusFilterCombo = new JComboBox<>(USER_STATUS);
        statusFilterCombo.insertItemAt("全部", 0);
        statusFilterCombo.setSelectedIndex(0);

        JButton resetBtn = createStyledButton("重置", new Color(108, 117, 125), 80, 30);
        resetBtn.addActionListener(e -> resetFilters());

        searchPanel.add(new JLabel("搜索:"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(roleLabel);
        searchPanel.add(roleFilterCombo);
        searchPanel.add(statusLabel);
        searchPanel.add(statusFilterCombo);
        searchPanel.add(resetBtn);

        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(searchPanel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(new Color(240, 245, 250));

        // 创建表格模型
        String[] columns = {"用户ID", "用户名", "用户类型", "社团名称", "联系方式", "状态", "注册时间", "操作"};
        tableModel = new DefaultTableModel(columns, 0);

        userTable = new JTable(tableModel);
        userTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        userTable.setRowHeight(40); // 增加行高以容纳按钮
        userTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 设置列宽
        userTable.getColumnModel().getColumn(0).setPreferredWidth(60);   // 用户ID
        userTable.getColumnModel().getColumn(1).setPreferredWidth(100);  // 用户名
        userTable.getColumnModel().getColumn(2).setPreferredWidth(80);   // 用户类型
        userTable.getColumnModel().getColumn(3).setPreferredWidth(120);  // 社团名称
        userTable.getColumnModel().getColumn(4).setPreferredWidth(100);  // 联系方式
        userTable.getColumnModel().getColumn(5).setPreferredWidth(60);   // 状态
        userTable.getColumnModel().getColumn(6).setPreferredWidth(120);  // 注册时间
        userTable.getColumnModel().getColumn(7).setPreferredWidth(200);  // 操作

        // 状态列渲染器
        userTable.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());
        
        // 操作列渲染器和编辑器
        userTable.getColumnModel().getColumn(7).setCellRenderer(new ButtonRenderer());
        userTable.getColumnModel().getColumn(7).setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("用户列表"));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    // 状态单元格渲染器 - 修复：明确实现 TableCellRenderer 接口
    class StatusCellRenderer extends DefaultTableCellRenderer implements javax.swing.table.TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (value != null) {
                String status = value.toString();
                if ("正常".equals(status)) {
                    c.setForeground(new Color(40, 167, 69));
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else if ("禁用".equals(status)) {
                    c.setForeground(new Color(220, 53, 69));
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                }
            }
            return c;
        }
    }

    // 操作按钮渲染器
    class ButtonRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        private JButton roleBtn, statusBtn, resetBtn;

        public ButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 5, 0));
            setOpaque(true);
            setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

            roleBtn = createSmallButton("角色", new Color(0, 123, 255));
            statusBtn = createSmallButton("状态", new Color(255, 193, 7));
            resetBtn = createSmallButton("重置", new Color(111, 66, 193));

            add(roleBtn);
            add(statusBtn);
            add(resetBtn);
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
            button.setPreferredSize(new Dimension(50, 25));
            return button;
        }
    }

    // 操作按钮编辑器
    class ButtonEditor extends javax.swing.AbstractCellEditor implements javax.swing.table.TableCellEditor {
        private JPanel panel;
        private JButton roleBtn, statusBtn, resetBtn;
        private int currentRow;

        public ButtonEditor(JCheckBox checkBox) {
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            panel.setOpaque(true);
            panel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

            roleBtn = createSmallButton("角色", new Color(0, 123, 255));
            statusBtn = createSmallButton("状态", new Color(255, 193, 7));
            resetBtn = createSmallButton("重置", new Color(111, 66, 193));

            panel.add(roleBtn);
            panel.add(statusBtn);
            panel.add(resetBtn);

            // 添加按钮事件
            roleBtn.addActionListener(e -> {
                fireEditingStopped();
                editUserRole();
            });

            statusBtn.addActionListener(e -> {
                fireEditingStopped();
                editUserStatus();
            });

            resetBtn.addActionListener(e -> {
                fireEditingStopped();
                resetUserPassword();
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            currentRow = row;
            userTable.setRowSelectionInterval(row, row);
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
            button.setPreferredSize(new Dimension(50, 25));
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            return button;
        }
    }

    private JPanel createActionPanel() {
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 10));
        actionPanel.setBackground(new Color(240, 245, 250));
        actionPanel.setBorder(BorderFactory.createTitledBorder("操作"));

        // 操作按钮 - 优化样式和布局
        JButton addUserBtn = createStyledButton("添加用户", new Color(40, 167, 69), 100, 35);
        JButton editRoleBtn = createStyledButton("修改角色", new Color(0, 123, 255), 100, 35);
        JButton editStatusBtn = createStyledButton("修改状态", new Color(255, 193, 7), 100, 35);
        JButton resetPwdBtn = createStyledButton("重置密码", new Color(111, 66, 193), 100, 35);
        JButton refreshBtn = createStyledButton("刷新", new Color(23, 162, 184), 80, 35);
        JButton closeBtn = createStyledButton("关闭", new Color(108, 117, 125), 80, 35);

        // 添加图标和提示文本
        addUserBtn.setToolTipText("添加新用户");
        editRoleBtn.setToolTipText("修改选中用户的角色");
        editStatusBtn.setToolTipText("修改选中用户的状态");
        resetPwdBtn.setToolTipText("重置选中用户的密码");
        refreshBtn.setToolTipText("刷新用户数据");
        closeBtn.setToolTipText("关闭窗口");

        addUserBtn.addActionListener(e -> showAddUserDialog());
        editRoleBtn.addActionListener(e -> editUserRole());
        editStatusBtn.addActionListener(e -> editUserStatus());
        resetPwdBtn.addActionListener(e -> resetUserPassword());
        refreshBtn.addActionListener(e -> loadUserData());
        closeBtn.addActionListener(e -> dispose());

        actionPanel.add(addUserBtn);
        actionPanel.add(editRoleBtn);
        actionPanel.add(editStatusBtn);
        actionPanel.add(resetPwdBtn);
        actionPanel.add(refreshBtn);
        actionPanel.add(closeBtn);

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
        
        // 添加圆角效果
        button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // 添加悬停效果
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
                button.setBorder(BorderFactory.createLineBorder(color.brighter(), 1));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
                button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker().darker());
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
        });

        return button;
    }

    private void loadUserData() {
        try {
            List<User> users = userService.getAllUsers();
            updateTable(users);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载用户数据失败：" + e.getMessage(),
                    "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTable(List<User> users) {
        tableModel.setRowCount(0);

        for (User user : users) {
            Object[] row = {
                    user.getUserid(),
                    user.getUsername(),
                    user.getUsertype(),
                    user.getClubname() != null ? user.getClubname() : "无",
                    user.getContact() != null ? user.getContact() : "无",
                    user.getStatus(),
                    user.getCreateTime() != null ?
                            new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(user.getCreateTime()) : "未知"
            };
            tableModel.addRow(row);
        }
    }

    private void searchUsers() {
        String keyword = searchField.getText().trim();
        String roleFilter = roleFilterCombo.getSelectedIndex() == 0 ? "" : (String) roleFilterCombo.getSelectedItem();
        String statusFilter = statusFilterCombo.getSelectedIndex() == 0 ? "" : (String) statusFilterCombo.getSelectedItem();

        try {
            List<User> users = userService.searchUsers(keyword, roleFilter, statusFilter);
            updateTable(users);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "搜索用户失败：" + e.getMessage(),
                    "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetFilters() {
        searchField.setText("");
        roleFilterCombo.setSelectedIndex(0);
        statusFilterCombo.setSelectedIndex(0);
        loadUserData();
    }

    private void editUserRole() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个用户！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String currentRole = (String) tableModel.getValueAt(selectedRow, 2);
        String username = (String) tableModel.getValueAt(selectedRow, 1);
        String currentClub = (String) tableModel.getValueAt(selectedRow, 3);

        // 创建角色选择对话框
        String newRole = (String) JOptionPane.showInputDialog(this,
                "请选择新的角色：\n用户：" + username + "\n当前角色：" + currentRole,
                "修改用户角色",
                JOptionPane.QUESTION_MESSAGE,
                null,
                USER_ROLES,
                currentRole);

        if (newRole != null && !newRole.equals(currentRole)) {
            try {
                User user = userService.getUserById(userId);
                if (user != null) {
                    user.setUsertype(newRole);
                    
                    // 修复：处理社团信息逻辑
                    if ("社团".equals(newRole)) {
                        // 如果是切换到社团角色，需要社团信息
                        if (currentClub == null || currentClub.equals("无")) {
                            String clubName = JOptionPane.showInputDialog(this,
                                    "请输入社团名称：",
                                    "社团信息",
                                    JOptionPane.QUESTION_MESSAGE);
                            if (clubName != null && !clubName.trim().isEmpty()) {
                                user.setClubname(clubName.trim());
                            } else {
                                JOptionPane.showMessageDialog(this, "社团名称不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
                                return;
                            }
                        }
                    } else {
                        // 如果切换到非社团角色，清除社团信息
                        user.setClubname(null);
                    }
                    
                    if (userService.updateUser(user)) {
                        tableModel.setValueAt(newRole, selectedRow, 2);
                        tableModel.setValueAt("社团".equals(newRole) ? user.getClubname() : "无", selectedRow, 3);
                        JOptionPane.showMessageDialog(this, "角色修改成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "角色修改失败！", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "修改角色失败：" + e.getMessage(),
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editUserStatus() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个用户！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String currentStatus = (String) tableModel.getValueAt(selectedRow, 5);
        String username = (String) tableModel.getValueAt(selectedRow, 1);

        // 创建状态选择对话框
        String newStatus = (String) JOptionPane.showInputDialog(this,
                "请选择新的状态：\n用户：" + username + "\n当前状态：" + currentStatus,
                "修改用户状态",
                JOptionPane.QUESTION_MESSAGE,
                null,
                USER_STATUS,
                currentStatus);

        if (newStatus != null && !newStatus.equals(currentStatus)) {
            try {
                if (userService.updateUserStatus(userId, newStatus)) {
                    tableModel.setValueAt(newStatus, selectedRow, 5);
                    JOptionPane.showMessageDialog(this, "状态修改成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "状态修改失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "修改状态失败：" + e.getMessage(),
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetUserPassword() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个用户！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String username = (String) tableModel.getValueAt(selectedRow, 1);

        // 确认对话框
        int confirm = JOptionPane.showConfirmDialog(this,
                "确定要重置用户 " + username + " 的密码吗？\n新密码将设置为：123456",
                "确认重置密码",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (userService.resetPassword(userId, "123456")) {
                    JOptionPane.showMessageDialog(this,
                            "密码重置成功！\n新密码：123456\n请通知用户及时修改密码。",
                            "成功", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "密码重置失败！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "重置密码失败：" + e.getMessage(),
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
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
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        userPanel.setBackground(Color.WHITE);
        userPanel.setMaximumSize(new Dimension(350, 35));
        JLabel userLabel = new JLabel("用户名*:");
        userLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        userLabel.setPreferredSize(new Dimension(80, 25));
        JTextField usernameField = new JTextField(20);
        userPanel.add(userLabel);
        userPanel.add(usernameField);
        formPanel.add(userPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 密码
        JPanel passPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        passPanel.setBackground(Color.WHITE);
        passPanel.setMaximumSize(new Dimension(350, 35));
        JLabel passLabel = new JLabel("密码*:");
        passLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        passLabel.setPreferredSize(new Dimension(80, 25));
        JPasswordField passwordField = new JPasswordField(20);
        passPanel.add(passLabel);
        passPanel.add(passwordField);
        formPanel.add(passPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 用户类型
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        typePanel.setBackground(Color.WHITE);
        typePanel.setMaximumSize(new Dimension(350, 35));
        JLabel typeLabel = new JLabel("用户类型*:");
        typeLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        typeLabel.setPreferredSize(new Dimension(80, 25));
        JComboBox<String> typeCombo = new JComboBox<>(USER_ROLES);
        typePanel.add(typeLabel);
        typePanel.add(typeCombo);
        formPanel.add(typePanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 社团名称
        JPanel clubPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        clubPanel.setBackground(Color.WHITE);
        clubPanel.setMaximumSize(new Dimension(350, 35));
        JLabel clubLabel = new JLabel("社团名称:");
        clubLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        clubLabel.setPreferredSize(new Dimension(80, 25));
        JTextField clubField = new JTextField(20);
        clubPanel.add(clubLabel);
        clubPanel.add(clubField);
        formPanel.add(clubPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 联系方式
        JPanel contactPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        contactPanel.setBackground(Color.WHITE);
        contactPanel.setMaximumSize(new Dimension(350, 35));
        JLabel contactLabel = new JLabel("联系方式:");
        contactLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        contactLabel.setPreferredSize(new Dimension(80, 25));
        JTextField contactField = new JTextField(20);
        contactPanel.add(contactLabel);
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
        // 修复：统一使用"社团"而不是"社团用户"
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
}