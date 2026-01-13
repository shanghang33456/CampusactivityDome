package view;
// 活动编辑主界面
import entity.Activity;
import entity.User;
import service.ActivityService;
import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.Date;
import com.toedter.calendar.JDateChooser;


public class ActivityEditFrame extends JFrame {
    private User publisher;
    private ActivityService activityService = new ActivityService();
    private Activity activity;

    // 表单组件
    private JTextField nameField;
    private JDateChooser timeChooser;
    private JDateChooser deadlineChooser;
    private JTextField locationField;
    private JSpinner maxParticipantsSpinner;
    private JComboBox<String> scopeCombo;
    private JComboBox<String> typeCombo;
    private JTextArea contentArea;
    private JTextPane richContentPane;
    private JButton saveBtn;
    private JButton cancelBtn;

    // 图片相关组件
    private JLabel imageLabel;
    private JButton uploadImageBtn;
    private JButton removeImageBtn;
    private File selectedImageFile;
    private String imageFileName;

    public ActivityEditFrame(Activity activity, User publisher) {
        this.activity = activity;
        this.publisher = publisher;
        initializeUI();
        loadActivityData();
    }

    private void initializeUI() {
        setTitle("编辑活动 - " + activity.getActivityName());
        setSize(700, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(240, 245, 250));

        // 标题面板
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setBackground(new Color(240, 245, 250));
        JLabel titleLabel = new JLabel("编辑活动信息", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 120, 215));
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // 表单面板
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(new Color(240, 245, 250));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 基本信息和详细信息的选项卡
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        // 基本信息选项卡
        JPanel basicInfoPanel = createBasicInfoPanel();
        tabbedPane.addTab("基本信息", basicInfoPanel);

        // 详细信息选项卡
        JPanel detailInfoPanel = createDetailInfoPanel();
        tabbedPane.addTab("活动详情", detailInfoPanel);

        formPanel.add(tabbedPane);
        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(240, 245, 250));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        saveBtn = createStyledButton("保存修改", new Color(40, 167, 69), 120, 40);
        cancelBtn = createStyledButton("取消", new Color(108, 117, 125), 120, 40);

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // 事件处理
        saveBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveActivity();
            }
        });

        cancelBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int result = JOptionPane.showConfirmDialog(ActivityEditFrame.this,
                        "确定要取消编辑吗？已修改的内容将丢失。", "确认取消",
                        JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (result == JOptionPane.YES_OPTION) {
                    dispose();
                }
            }
        });
    }

    private JPanel createBasicInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // 活动名称
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createLabel("活动名称*:"), gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weightx = 1.0;
        nameField = new JTextField();
        nameField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        nameField.setPreferredSize(new Dimension(300, 30));
        panel.add(nameField, gbc);

        // 活动时间
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0;
        panel.add(createLabel("活动时间*:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        gbc.weightx = 1.0;
        timeChooser = new JDateChooser();
        timeChooser.setDateFormatString("yyyy-MM-dd HH:mm");
        timeChooser.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        panel.add(timeChooser, gbc);

        // 活动地点
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.weightx = 0;
        panel.add(createLabel("活动地点*:"), gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        gbc.weightx = 1.0;
        locationField = new JTextField();
        locationField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        panel.add(locationField, gbc);

        // 报名截止时间
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.weightx = 0;
        panel.add(createLabel("报名截止*:"), gbc);

        gbc.gridx = 1; gbc.gridy = 3;
        gbc.weightx = 1.0;
        deadlineChooser = new JDateChooser();
        deadlineChooser.setDateFormatString("yyyy-MM-dd HH:mm");
        deadlineChooser.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        panel.add(deadlineChooser, gbc);

        // 人数上限
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.weightx = 0;
        panel.add(createLabel("人数上限*:"), gbc);

        gbc.gridx = 1; gbc.gridy = 4;
        gbc.weightx = 1.0;
        maxParticipantsSpinner = new JSpinner(new SpinnerNumberModel(50, 1, 1000, 1));
        maxParticipantsSpinner.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        panel.add(maxParticipantsSpinner, gbc);

        // 报名范围
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.weightx = 0;
        panel.add(createLabel("报名范围:"), gbc);

        gbc.gridx = 1; gbc.gridy = 5;
        gbc.weightx = 1.0;
        scopeCombo = new JComboBox<>(new String[]{"全校", "学院", "专业", "班级"});
        scopeCombo.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        panel.add(scopeCombo, gbc);

        // 活动类型
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.weightx = 0;
        panel.add(createLabel("活动类型:"), gbc);

        gbc.gridx = 1; gbc.gridy = 6;
        gbc.weightx = 1.0;
        typeCombo = new JComboBox<>(new String[]{"文体活动", "学术讲座", "社会实践", "志愿服务", "竞赛活动", "其他"});
        typeCombo.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        panel.add(typeCombo, gbc);

        return panel;
    }

    private JPanel createDetailInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 活动内容
        JLabel contentLabel = createLabel("活动内容:");
        panel.add(contentLabel, BorderLayout.NORTH);

        contentArea = new JTextArea(10, 40);
        contentArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(contentArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("微软雅黑", Font.BOLD, 14));
        label.setForeground(Color.DARK_GRAY);
        return label;
    }

    private JButton createStyledButton(String text, Color color, int width, int height) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(width, height));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 添加悬停效果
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

    private void loadActivityData() {
        if (activity != null) {
            nameField.setText(activity.getActivityName());
            timeChooser.setDate(activity.getActivityTime());
            deadlineChooser.setDate(activity.getDeadline());
            locationField.setText(activity.getLocation());
            maxParticipantsSpinner.setValue(activity.getMaxParticipants());

            // 设置下拉框值
            if (activity.getScope() != null) {
                scopeCombo.setSelectedItem(activity.getScope());
            }
            if (activity.getType() != null) {
                typeCombo.setSelectedItem(activity.getType());
            }

            contentArea.setText(activity.getContent());
        }
    }

    private void saveActivity() {
        // 验证输入
        if (!validateInput()) {
            return;
        }

        try {
            // 更新活动信息
            activity.setActivityName(nameField.getText().trim());
            activity.setActivityTime(timeChooser.getDate());
            activity.setDeadline(deadlineChooser.getDate());
            activity.setLocation(locationField.getText().trim());
            activity.setMaxParticipants((Integer) maxParticipantsSpinner.getValue());
            activity.setScope((String) scopeCombo.getSelectedItem());
            activity.setType((String) typeCombo.getSelectedItem());
            activity.setContent(contentArea.getText().trim());

            // 调用服务更新活动
            if (activityService.updateActivity(activity)) {
                JOptionPane.showMessageDialog(this, "活动信息修改成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "修改失败，请重试！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "修改过程中出现错误：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private boolean validateInput() {
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入活动名称！", "输入错误", JOptionPane.WARNING_MESSAGE);
            nameField.requestFocus();
            return false;
        }

        if (timeChooser.getDate() == null) {
            JOptionPane.showMessageDialog(this, "请选择活动时间！", "输入错误", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (deadlineChooser.getDate() == null) {
            JOptionPane.showMessageDialog(this, "请选择报名截止时间！", "输入错误", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (locationField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入活动地点！", "输入错误", JOptionPane.WARNING_MESSAGE);
            locationField.requestFocus();
            return false;
        }

        // 检查时间逻辑
        Date currentTime = new Date();
        if (timeChooser.getDate().before(currentTime)) {
            JOptionPane.showMessageDialog(this, "活动时间不能早于当前时间！", "时间错误", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (deadlineChooser.getDate().after(timeChooser.getDate())) {
            JOptionPane.showMessageDialog(this, "报名截止时间不能晚于活动开始时间！", "时间错误", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return true;
    }
}