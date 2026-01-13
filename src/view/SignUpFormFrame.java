package view;

import entity.Activity;
import entity.Apply;
import entity.User;
import service.ActivityService;
import service.ApplyService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SignUpFormFrame extends JFrame {
    private int activityId;
    private User currentUser;
    private Activity currentActivity;
    private ActivityService activityService = new ActivityService();
    private ApplyService applyService = new ApplyService();

    // 表单组件
    private JLabel activityInfoLabel;
    private JLabel deadlineLabel;
    private JLabel statusLabel;
    private JTextField studentIdField;
    private JTextField studentNameField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextArea additionalInfoArea;
    private JButton submitBtn;
    private JButton cancelBtn;
    private JLabel formStatusLabel;

    public SignUpFormFrame(int activityId, User currentUser) {
        this.activityId = activityId;
        this.currentUser = currentUser;
        initializeUI();
        loadActivityInfo();
        checkApplyStatus();
    }

    private void initializeUI() {
        setTitle("活动报名 - 活动ID: " + activityId);
        setSize(600, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(240, 245, 250));

        // 顶部活动信息面板
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // 中心表单面板
        JPanel formPanel = createFormPanel();
        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 底部按钮面板
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout(10, 10));
        headerPanel.setBackground(new Color(240, 245, 250));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // 活动信息卡片
        JPanel infoCard = new JPanel(new BorderLayout(10, 10));
        infoCard.setBackground(Color.WHITE);
        infoCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // 活动标题
        JLabel titleLabel = new JLabel("活动报名", JLabel.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 120, 215));
        infoCard.add(titleLabel, BorderLayout.NORTH);

        // 活动信息容器
        JPanel infoContainer = new JPanel(new BorderLayout(10, 10));
        infoContainer.setBackground(Color.WHITE);

        // 添加图片显示（如果有图片）
        if (currentActivity != null && currentActivity.getImageName() != null && !currentActivity.getImageName().isEmpty()) {
            try {
                // 构建正确的图片路径
                String imagePath = "images/activity/" + currentActivity.getImageName();
                File imageFile = new File(imagePath);
                
                if (imageFile.exists()) {
                    ImageIcon originalIcon = new ImageIcon(imageFile.getAbsolutePath());
                    Image scaledImage = originalIcon.getImage().getScaledInstance(200, 150, Image.SCALE_SMOOTH);
                    JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
                    imageLabel.setHorizontalAlignment(JLabel.CENTER);
                    imageLabel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
                    
                    JPanel imagePanel = new JPanel(new BorderLayout());
                    imagePanel.setBackground(Color.WHITE);
                    imagePanel.add(imageLabel, BorderLayout.CENTER);
                    imagePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
                    
                    infoContainer.add(imagePanel, BorderLayout.NORTH);
                }
            } catch (Exception e) {
                System.out.println("图片加载失败: " + e.getMessage());
                // 图片加载失败时不显示，继续显示其他信息
            }
        }

        // 活动基本信息
        JPanel textInfoPanel = new JPanel(new BorderLayout(5, 5));
        textInfoPanel.setBackground(Color.WHITE);

        activityInfoLabel = new JLabel("正在加载活动信息...");
        activityInfoLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        activityInfoLabel.setForeground(Color.DARK_GRAY);

        // 截止时间和状态
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        statusPanel.setBackground(Color.WHITE);

        deadlineLabel = new JLabel("报名截止: 加载中...");
        deadlineLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        deadlineLabel.setForeground(Color.RED);

        statusLabel = new JLabel("状态: 加载中...");
        statusLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));

        statusPanel.add(deadlineLabel);
        statusPanel.add(statusLabel);

        textInfoPanel.add(activityInfoLabel, BorderLayout.NORTH);
        textInfoPanel.add(statusPanel, BorderLayout.SOUTH);

        infoContainer.add(textInfoPanel, BorderLayout.CENTER);
        infoCard.add(infoContainer, BorderLayout.CENTER);
        headerPanel.add(infoCard, BorderLayout.CENTER);

        return headerPanel;
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new BorderLayout(10, 10));
        formPanel.setBackground(new Color(240, 245, 250));

        // 表单卡片
        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // 表单状态标签
        formStatusLabel = new JLabel("请填写报名信息", JLabel.CENTER);
        formStatusLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        formStatusLabel.setForeground(new Color(0, 120, 215));
        formStatusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formCard.add(formStatusLabel);
        formCard.add(Box.createRigidArea(new Dimension(0, 15)));

        // 基本信息面板
        JPanel basicInfoPanel = createBasicInfoPanel();
        formCard.add(basicInfoPanel);
        formCard.add(Box.createRigidArea(new Dimension(0, 20)));

        // 联系信息面板
        JPanel contactPanel = createContactPanel();
        formCard.add(contactPanel);
        formCard.add(Box.createRigidArea(new Dimension(0, 20)));

        // 补充信息面板
        JPanel additionalPanel = createAdditionalInfoPanel();
        formCard.add(additionalPanel);

        formPanel.add(formCard, BorderLayout.CENTER);

        return formPanel;
    }

    private JPanel createBasicInfoPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("基本信息"));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // 学号
        JPanel studentIdPanel = createFormRow("学号*:", 0);
        studentIdField = new JTextField();
        studentIdField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        studentIdField.setMaximumSize(new Dimension(300, 35));
        studentIdPanel.add(studentIdField);
        panel.add(studentIdPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 姓名
        JPanel namePanel = createFormRow("姓名*:", 0);
        studentNameField = new JTextField();
        studentNameField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        studentNameField.setMaximumSize(new Dimension(300, 35));
        namePanel.add(studentNameField);
        panel.add(namePanel);

        return panel;
    }

    private JPanel createContactPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("联系信息"));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // 手机号
        JPanel phonePanel = createFormRow("手机号:", 0);
        phoneField = new JTextField();
        phoneField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        phoneField.setMaximumSize(new Dimension(300, 35));
        phonePanel.add(phoneField);
        panel.add(phonePanel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 邮箱
        JPanel emailPanel = createFormRow("邮箱:", 0);
        emailField = new JTextField();
        emailField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        emailField.setMaximumSize(new Dimension(300, 35));
        emailPanel.add(emailField);
        panel.add(emailPanel);

        return panel;
    }

    private JPanel createAdditionalInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder("补充信息（选填）"));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(500, 200));

        // 补充信息文本区域
        additionalInfoArea = new JTextArea(5, 40);
        additionalInfoArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        additionalInfoArea.setLineWrap(true);
        additionalInfoArea.setWrapStyleWord(true);
        additionalInfoArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        JScrollPane scrollPane = new JScrollPane(additionalInfoArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFormRow(String label, int type) {
        JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        rowPanel.setBackground(Color.WHITE);
        rowPanel.setMaximumSize(new Dimension(500, 40));

        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("微软雅黑", Font.BOLD, 14));
        labelComp.setPreferredSize(new Dimension(80, 35));
        rowPanel.add(labelComp);

        return rowPanel;
    }
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(240, 245, 250));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // 提交按钮
        submitBtn = createStyledButton("提交报名", new Color(40, 167, 69), 120, 40);
        submitBtn.addActionListener(e -> submitApplication());

        // 取消按钮
        cancelBtn = createStyledButton("取消", new Color(108, 117, 125), 120, 40);
        cancelBtn.addActionListener(e -> dispose());

        buttonPanel.add(submitBtn);
        buttonPanel.add(cancelBtn);

        return buttonPanel;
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
        currentActivity = activityService.getActivityById(activityId);
        if (currentActivity != null) {
            updateActivityInfo();
        } else {
            activityInfoLabel.setText("活动信息加载失败！");
            setFormEnabled(false);
        }
    }

    private void updateActivityInfo() {
        // 更新活动信息显示
        activityInfoLabel.setText("<html><b>" + currentActivity.getActivityName() + "</b><br>" +
                "时间: " + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(currentActivity.getActivityTime()) +
                " | 地点: " + currentActivity.getLocation() + "</html>");

        // 更新截止时间
        deadlineLabel.setText("报名截止: " +
                new SimpleDateFormat("yyyy-MM-dd HH:mm").format(currentActivity.getDeadline()));

        // 更新状态
        updateFormStatus();

        // 设置默认值
        setDefaultValues();
    }

    private void updateFormStatus() {
        Date now = new Date();
        Date deadline = currentActivity.getDeadline();

        if (now.after(deadline)) {
            statusLabel.setText("状态: 报名已截止");
            statusLabel.setForeground(Color.RED);
            setFormEnabled(false);
            formStatusLabel.setText("报名已截止，无法提交报名");
            formStatusLabel.setForeground(Color.RED);
        } else if ("已结束".equals(currentActivity.getStatus())) {
            statusLabel.setText("状态: 活动已结束");
            statusLabel.setForeground(Color.RED);
            setFormEnabled(false);
            formStatusLabel.setText("活动已结束，无法报名");
            formStatusLabel.setForeground(Color.RED);
        } else if (!"报名中".equals(currentActivity.getStatus())) {
            statusLabel.setText("状态: " + currentActivity.getStatus());
            statusLabel.setForeground(Color.ORANGE);
            setFormEnabled(false);
            formStatusLabel.setText("活动当前状态无法报名");
            formStatusLabel.setForeground(Color.ORANGE);
        } else {
            statusLabel.setText("状态: 可报名");
            statusLabel.setForeground(new Color(40, 167, 69));
            setFormEnabled(true);
            formStatusLabel.setText("请填写报名信息");
            formStatusLabel.setForeground(new Color(0, 120, 215));
        }
    }

    private void setFormEnabled(boolean enabled) {
        studentIdField.setEnabled(enabled);
        studentNameField.setEnabled(enabled);
        phoneField.setEnabled(enabled);
        emailField.setEnabled(enabled);
        additionalInfoArea.setEnabled(enabled);
        submitBtn.setEnabled(enabled);

        if (!enabled) {
            submitBtn.setBackground(new Color(200, 200, 200));
            submitBtn.setForeground(Color.DARK_GRAY);
        } else {
            submitBtn.setBackground(new Color(40, 167, 69));
            submitBtn.setForeground(Color.WHITE);
        }
    }

    private void setDefaultValues() {
        // 设置当前用户信息
        if (currentUser != null) {
            studentIdField.setText(currentUser.getUsername());
            studentNameField.setText(currentUser.getUsername());

            // 如果有联系信息，可以预填
            if (currentUser.getContact() != null && !currentUser.getContact().isEmpty()) {
                phoneField.setText(currentUser.getContact());
            }
        }
    }

    private void checkApplyStatus() {
        if (currentUser == null) return;

        // 检查是否已经报过名
        Apply existingApply = applyService.getUserApplyForActivity(activityId, currentUser.getUserid());
        if (existingApply != null) {
            showAlreadyAppliedDialog(existingApply);
        }
    }

    private void showAlreadyAppliedDialog(Apply apply) {
        String status = apply.getAuditStatus() != null ? apply.getAuditStatus() : "待审核";
        String message = "您已经报名过此活动！\n" +
                "报名时间: " + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(apply.getApplyTime()) + "\n" +
                "当前状态: " + status;

        if ("通过".equals(status)) {
            message += "\n\n恭喜您已成功报名！";
        } else if ("驳回".equals(status)) {
            message += "\n\n很遗憾您的报名未通过审核。";
        }

        JOptionPane.showMessageDialog(this, message, "报名状态", JOptionPane.INFORMATION_MESSAGE);

        // 如果已报名，禁用表单
        setFormEnabled(false);
        formStatusLabel.setText("您已报名此活动");
        formStatusLabel.setForeground(new Color(0, 120, 215));
    }

    private void submitApplication() {
        if (!validateForm()) {
            return;
        }

        // 收集表单数据
        String studentId = studentIdField.getText().trim();
        String studentName = studentNameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String additionalInfo = additionalInfoArea.getText().trim();

        // 创建报名对象
        Apply apply = new Apply();
        apply.setActivityId(activityId);
        apply.setUserId(currentUser.getUserid());
        apply.setStudentId(studentId);
        apply.setStudentName(studentName);
        apply.setPhone(phone);
        apply.setEmail(email);
        apply.setAdditionalInfo(additionalInfo);
        apply.setApplyTime(new Date());
        apply.setAuditStatus("待审核");

        // 显示确认对话框
        int result = JOptionPane.showConfirmDialog(this,
                "确认提交报名申请吗？\n\n" +
                        "活动: " + currentActivity.getActivityName() + "\n" +
                        "姓名: " + studentName + "\n" +
                        "学号: " + studentId,
                "确认报名", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            // 提交报名
            if (applyService.submitApply(apply)) {
                JOptionPane.showMessageDialog(this,
                        "报名成功！请等待审核结果。", "报名成功",
                        JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "报名失败！请稍后重试。", "报名失败",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private boolean validateForm() {
        String studentId = studentIdField.getText().trim();
        String studentName = studentNameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        // 检查必填字段
        if (studentId.isEmpty()) {
            showError("请输入学号！");
            studentIdField.requestFocus();
            return false;
        }

        if (studentName.isEmpty()) {
            showError("请输入姓名！");
            studentNameField.requestFocus();
            return false;
        }

        // 检查学号格式
        if (!studentId.matches("^[0-9]{8,12}$")) {
            showError("学号格式不正确！请输入8-12位数字");
            studentIdField.requestFocus();
            return false;
        }

        // 检查姓名格式
        if (!studentName.matches("^[\\u4e00-\\u9fa5a-zA-Z]{2,20}$")) {
            showError("姓名格式不正确！请输入2-20个中英文字符");
            studentNameField.requestFocus();
            return false;
        }

        // 检查手机号格式
        if (!phone.isEmpty() && !phone.matches("^1[3-9]\\d{9}$")) {
            showError("手机号格式不正确！");
            phoneField.requestFocus();
            return false;
        }

        // 检查邮箱格式
        if (!email.isEmpty() && !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            showError("邮箱格式不正确！");
            emailField.requestFocus();
            return false;
        }

        return true;
    }

    private void showError(String message) {
        formStatusLabel.setText(message);
        formStatusLabel.setForeground(Color.RED);

        // 窗口抖动效果
        shakeWindow();
    }

    private void shakeWindow() {
        final int SHAKE_DISTANCE = 10;
        final int SHAKE_CYCLE = 5;
        final int SHAKE_SPEED = 3;

        Point originalLocation = getLocation();

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    for (int i = 0; i < SHAKE_CYCLE; i++) {
                        setLocation(originalLocation.x + SHAKE_DISTANCE, originalLocation.y);
                        Thread.sleep(SHAKE_SPEED);
                        setLocation(originalLocation.x - SHAKE_DISTANCE, originalLocation.y);
                        Thread.sleep(SHAKE_SPEED);
                    }
                    setLocation(originalLocation);
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                }
            }
        }).start();
    }

}