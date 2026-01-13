package view;
// 签到对话框
import entity.User;
import service.SignInService;
import util.DBUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SignInDialog extends JDialog {
    private int activityId;
    private User currentUser;
    private SignInService signInService;
    
    private JLabel activityInfoLabel;
    private JLabel timeLabel;
    private JLabel locationLabel;
    private JButton signInBtn;
    private JButton cancelBtn;
    
    // 添加签到方式选择变量
    private JRadioButton qrCodeBtn;
    private JRadioButton locationBtn;
    private JRadioButton manualBtn;
    private JRadioButton faceBtn;
    private String selectedMethod = "手动签到"; // 默认签到方式
    
    public SignInDialog(int activityId, User currentUser) {
        this.activityId = activityId;
        this.currentUser = currentUser;
        this.signInService = new SignInService();
        
        initComponents();
        setupLayout();
        setupListeners();
        
        setTitle("活动签到");
        setModal(true);
        setSize(450, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
    
    private void initComponents() {
        activityInfoLabel = new JLabel("活动ID: " + activityId);
        activityInfoLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        
        timeLabel = new JLabel("当前时间: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        timeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        locationLabel = new JLabel("签到地点: 请选择签到方式");
        locationLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        // 初始化签到方式选择按钮
        qrCodeBtn = new JRadioButton("二维码签到");
        locationBtn = new JRadioButton("位置签到");
        manualBtn = new JRadioButton("手动签到");
        faceBtn = new JRadioButton("人脸识别签到");
        
        // 设置默认选中手动签到
        manualBtn.setSelected(true);
        
        signInBtn = new JButton("确认签到");
        signInBtn.setFont(new Font("微软雅黑", Font.BOLD, 14));
        signInBtn.setBackground(new Color(76, 175, 80));
        signInBtn.setForeground(Color.WHITE);
        
        cancelBtn = new JButton("取消");
        cancelBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));
        
        // 顶部信息面板
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new GridLayout(3, 1, 10, 10));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        infoPanel.add(activityInfoLabel);
        infoPanel.add(timeLabel);
        infoPanel.add(locationLabel);
        
        // 签到方式选择面板
        JPanel methodPanel = new JPanel();
        methodPanel.setLayout(new GridLayout(2, 2, 10, 10));
        methodPanel.setBorder(BorderFactory.createTitledBorder("选择签到方式"));
        
        ButtonGroup methodGroup = new ButtonGroup();
        methodGroup.add(qrCodeBtn);
        methodGroup.add(locationBtn);
        methodGroup.add(manualBtn);
        methodGroup.add(faceBtn);
        
        methodPanel.add(qrCodeBtn);
        methodPanel.add(locationBtn);
        methodPanel.add(manualBtn);
        methodPanel.add(faceBtn);
        
        // 添加签到方式说明面板
        JPanel descriptionPanel = new JPanel();
        descriptionPanel.setLayout(new BorderLayout());
        descriptionPanel.setBorder(BorderFactory.createTitledBorder("签到说明"));
        
        JTextArea descriptionArea = new JTextArea();
        descriptionArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setEditable(false);
        descriptionArea.setBackground(getBackground());
        descriptionArea.setText("请根据实际情况选择合适的签到方式：\n" +
                "• 二维码签到：扫描活动二维码\n" +
                "• 位置签到：需要在指定位置范围内\n" +
                "• 手动签到：由工作人员确认\n" +
                "• 人脸识别：通过人脸识别技术");
        
        descriptionPanel.add(new JScrollPane(descriptionArea), BorderLayout.CENTER);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        buttonPanel.add(signInBtn);
        buttonPanel.add(cancelBtn);
        
        // 主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.add(infoPanel, BorderLayout.NORTH);
        
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BorderLayout(10, 10));
        centerPanel.add(methodPanel, BorderLayout.NORTH);
        centerPanel.add(descriptionPanel, BorderLayout.CENTER);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void setupListeners() {
        // 签到方式选择监听
        qrCodeBtn.addActionListener(e -> {
            selectedMethod = "二维码签到";
            locationLabel.setText("签到地点: 请扫描活动二维码");
        });
        
        locationBtn.addActionListener(e -> {
            selectedMethod = "位置签到";
            locationLabel.setText("签到地点: 请在活动地点范围内");
        });
        
        manualBtn.addActionListener(e -> {
            selectedMethod = "手动签到";
            locationLabel.setText("签到地点: 请联系工作人员");
        });
        
        faceBtn.addActionListener(e -> {
            selectedMethod = "人脸识别签到";
            locationLabel.setText("签到地点: 请面向摄像头");
        });
        
        signInBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performSignIn();
            }
        });
        
        cancelBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }
    
    private void performSignIn() {
        try {
            // 检查是否已经签到过
            if (signInService.hasUserSignedIn(currentUser.getUserid(), activityId)) {
                JOptionPane.showMessageDialog(this, "您已经签到过此活动！", "提示", 
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            // 新增：检查活动状态和用户权限
            if (!validateActivityAndUserPermission()) {
                return;
            }
            
            // 根据选择的签到方式执行不同的签到逻辑
            boolean success = false;
            String methodMessage = "";
            
            switch (selectedMethod) {
                case "二维码签到":
                    success = performQRCodeSignIn();
                    methodMessage = "二维码签到";
                    break;
                case "位置签到":
                    success = performLocationSignIn();
                    methodMessage = "位置签到";
                    break;
                case "手动签到":
                    success = performManualSignIn();
                    methodMessage = "手动签到";
                    break;
                case "人脸识别签到":
                    success = performFaceRecognitionSignIn();
                    methodMessage = "人脸识别签到";
                    break;
                default:
                    success = performManualSignIn();
                    methodMessage = "手动签到";
            }
            
            if (success) {
                JOptionPane.showMessageDialog(this, 
                    methodMessage + "成功！\n签到方式: " + selectedMethod, 
                    "签到成功", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, 
                    methodMessage + "失败，请重试！", 
                    "签到失败", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "签到过程中出现错误：" + ex.getMessage(), 
                "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // 新增：验证活动状态和用户权限
    private boolean validateActivityAndUserPermission() {
        try {
            // 检查活动是否正在进行中
            if (!signInService.isActivityValidForSignIn(activityId)) {
                JOptionPane.showMessageDialog(this, 
                    "该活动已结束或尚未开始，无法签到！", 
                    "活动状态错误", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            
            // 检查用户是否已报名该活动
            if (!signInService.hasUserAppliedForActivity(currentUser.getUserid(), activityId)) {
                JOptionPane.showMessageDialog(this, 
                    "您未报名该活动，无法签到！", 
                    "权限不足", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "验证活动状态时出现错误：" + e.getMessage(), 
                "验证错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    private boolean performQRCodeSignIn() {
        // 模拟二维码签到流程
        JOptionPane.showMessageDialog(this,
            "请扫描活动二维码进行签到...",
            "二维码签到", JOptionPane.INFORMATION_MESSAGE);

        // 模拟扫描过程
        try {
            Thread.sleep(1000); // 模拟扫描等待
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 执行签到 - 使用专门的方法而不是manualSignIn
        return signInService.qrCodeSignIn(activityId, currentUser.getUserid(),
            "活动地点", "127.0.0.1", "PC端");
    }

    private boolean performLocationSignIn() {
        // 模拟位置签到流程
        JOptionPane.showMessageDialog(this,
            "正在获取您的位置信息...",
            "位置签到", JOptionPane.INFORMATION_MESSAGE);

        // 模拟位置验证
        boolean locationValid = JOptionPane.showConfirmDialog(this,
            "检测到您在活动地点附近，是否确认签到？",
            "位置验证", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;

        if (!locationValid) {
            JOptionPane.showMessageDialog(this,
                "您不在活动地点范围内，无法签到！",
                "位置验证失败", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // 执行签到 - 使用专门的方法而不是manualSignIn
        return signInService.gpsSignIn(activityId, currentUser.getUserid(),
            39.9042, 116.4074, "北京市", "127.0.0.1", "PC端");
    }

    private boolean performManualSignIn() {
        // 手动签到直接执行
        return signInService.manualSignIn(activityId, currentUser.getUserid(), "手动签到", currentUser.getUserid());
    }

    private boolean performFaceRecognitionSignIn() {
        // 模拟人脸识别签到流程
        JOptionPane.showMessageDialog(this,
            "请面向摄像头进行人脸识别...",
            "人脸识别签到", JOptionPane.INFORMATION_MESSAGE);

        // 模拟人脸识别过程
        try {
            Thread.sleep(1500); // 模拟识别等待
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 模拟识别结果
        boolean faceRecognized = JOptionPane.showConfirmDialog(this,
            "人脸识别成功，是否确认签到？",
            "人脸识别", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;

        if (!faceRecognized) {
            JOptionPane.showMessageDialog(this,
                "人脸识别失败，请重试！",
                "识别失败", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // 执行签到 - 使用专门的方法而不是manualSignIn
        return signInService.faceRecognitionSignIn(activityId, currentUser.getUserid(),
            "face_image.jpg", "活动地点", "127.0.0.1", "PC端");
    }
}