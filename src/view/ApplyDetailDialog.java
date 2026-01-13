package view;
// 报名详情对话框
import entity.Apply;
import entity.User;
import entity.Activity;
import service.ActivityService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;

public class ApplyDetailDialog extends JDialog {
    private Apply apply;
    private User currentUser;
    private ActivityService activityService;
    
    public ApplyDetailDialog(Apply apply, User currentUser) {
        this.apply = apply;
        this.currentUser = currentUser;
        this.activityService = new ActivityService();
        
        initUI();
        setupDialog();
    }
    
    private void initUI() {
        setTitle("报名详情");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setModal(true);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // 基本信息面板
        JPanel infoPanel = createInfoPanel();
        
        // 补充信息面板
        JPanel additionalPanel = createAdditionalInfoPanel();
        
        // 审核信息面板
        JPanel auditPanel = createAuditInfoPanel();
        
        // 活动信息面板
        JPanel activityPanel = createActivityInfoPanel();
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeBtn = new JButton("关闭");
        closeBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        buttonPanel.add(closeBtn);
        
        // 布局
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.add(infoPanel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(activityPanel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(additionalPanel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(auditPanel);
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void setupDialog() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
    
    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("基本信息"));
        
        panel.add(createDetailLabel("报名ID:"));
        panel.add(createDetailValue(String.valueOf(apply.getApplyId())));
        
        panel.add(createDetailLabel("学号:"));
        panel.add(createDetailValue(String.valueOf(apply.getUserId())));
        
        panel.add(createDetailLabel("姓名:"));
        panel.add(createDetailValue(apply.getStudentName() != null ? apply.getStudentName() : "未知"));
        
        panel.add(createDetailLabel("手机:"));
        panel.add(createDetailValue(apply.getPhone() != null ? apply.getPhone() : "未填写"));
        
        panel.add(createDetailLabel("邮箱:"));
        panel.add(createDetailValue(apply.getEmail() != null ? apply.getEmail() : "未填写"));
        
        panel.add(createDetailLabel("报名时间:"));
        panel.add(createDetailValue(apply.getApplyTime() != null ? 
                new SimpleDateFormat("yyyy-MM-dd HH:mm").format(apply.getApplyTime()) : "未知"));
        
        return panel;
    }
    
    private JPanel createActivityInfoPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("活动信息"));
        
        Activity activity = activityService.getActivityById(apply.getActivityId());
        if (activity != null) {
            panel.add(createDetailLabel("活动ID:"));
            panel.add(createDetailValue(String.valueOf(activity.getActivityId())));
            
            panel.add(createDetailLabel("活动名称:"));
            panel.add(createDetailValue(activity.getActivityName()));
            
            panel.add(createDetailLabel("活动时间:"));
            panel.add(createDetailValue(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(activity.getActivityTime())));
        } else {
            panel.add(createDetailLabel("活动信息:"));
            panel.add(createDetailValue("活动不存在或已被删除"));
        }
        
        return panel;
    }
    
    private JPanel createAdditionalInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("补充信息"));
        
        JTextArea additionalArea = new JTextArea(5, 40);
        additionalArea.setText(apply.getAdditionalInfo() != null ? apply.getAdditionalInfo() : "无");
        additionalArea.setEditable(false);
        additionalArea.setLineWrap(true);
        additionalArea.setWrapStyleWord(true);
        additionalArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(additionalArea);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createAuditInfoPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("审核信息"));
        
        panel.add(createDetailLabel("审核状态:"));
        panel.add(createDetailValue(apply.getAuditStatus() != null ? apply.getAuditStatus() : "待审核"));
        
        panel.add(createDetailLabel("审核意见:"));
        panel.add(createDetailValue(apply.getAuditOpinion() != null ? apply.getAuditOpinion() : "无"));
        
        return panel;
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