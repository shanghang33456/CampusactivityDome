package view;
// 活动发布主界面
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
import com.toedter.calendar.JSpinnerDateEditor;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.io.IOException;

public class ActivityPublishFrame extends JFrame {
    private User publisher;
    private ActivityService activityService = new ActivityService();

    // 表单组件
    private JTextField nameField;
    private JDateChooser timeChooser;
    private JDateChooser deadlineChooser;
    private JTextField locationField;
    private JSpinner maxParticipantsSpinner;
    private JComboBox<String> scopeCombo;
    private JComboBox<String> typeCombo;
    private JComboBox<String> statusCombo;
    private JTextArea contentArea;
    private JTextPane richContentPane;
    private JButton publishBtn;
    private JButton cancelBtn;
    
    // 图片相关组件
    private JLabel imageLabel;
    private JButton uploadImageBtn;
    private JButton removeImageBtn;
    private File selectedImageFile;
    private String imageFileName;

    public ActivityPublishFrame(User publisher) {
        this.publisher = publisher;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("发布活动 - " + publisher.getUsername() +
                ("社团".equals(publisher.getUsertype()) ? " (" + publisher.getClubname() + ")" : ""));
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
        JLabel titleLabel = new JLabel("发布新活动", JLabel.CENTER);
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

        publishBtn = createStyledButton("发布活动", new Color(40, 167, 69), 120, 40);
        cancelBtn = createStyledButton("取消", new Color(108, 117, 125), 120, 40);

        buttonPanel.add(publishBtn);
        buttonPanel.add(cancelBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // 事件处理
        publishBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                publishActivity();
            }
        });

        cancelBtn.addActionListener(new ActionListener() {
            @Override
public void actionPerformed(ActionEvent e) {
                int result = JOptionPane.showConfirmDialog(ActivityPublishFrame.this,
                        "确定要取消发布吗？已填写的内容将丢失。", "确认取消",
                        JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (result == JOptionPane.YES_OPTION) {
                    dispose();
                }
            }
        });

        // 设置默认值
        setDefaultValues();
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
        timeChooser = new JDateChooser(new Date());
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
        deadlineChooser = new JDateChooser(new Date());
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
        panel.add(createLabel("报名范围*:"), gbc);

        gbc.gridx = 1; gbc.gridy = 5;
        gbc.weightx = 1.0;
        scopeCombo = new JComboBox<>(new String[]{"全校", "本院系", "本专业"});
        scopeCombo.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        panel.add(scopeCombo, gbc);

        // 活动类型
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.weightx = 0;
        panel.add(createLabel("活动类型*:"), gbc);

        gbc.gridx = 1; gbc.gridy = 6;
        gbc.weightx = 1.0;
        typeCombo = new JComboBox<>(new String[]{"学术讲座", "文体活动", "志愿服务", "社会实践", "竞赛比赛", "其他"});
        typeCombo.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        panel.add(typeCombo, gbc);

        // 活动状态
        gbc.gridx = 0; gbc.gridy = 7;
        gbc.weightx = 0;
        panel.add(createLabel("活动状态*:"), gbc);

        gbc.gridx = 1; gbc.gridy = 7;
        gbc.weightx = 1.0;
        statusCombo = new JComboBox<>(new String[]{"未开始", "报名中", "已结束"});
        statusCombo.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        statusCombo.setSelectedItem("报名中");
        panel.add(statusCombo, gbc);

        // 添加空白区域以填充空间
        gbc.gridx = 0; gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.weighty = 1.0;
        panel.add(Box.createGlue(), gbc);

        return panel;
    }

    private JPanel createDetailInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 简要介绍
        JPanel briefPanel = new JPanel(new BorderLayout());
        briefPanel.setBorder(BorderFactory.createTitledBorder("活动简介*"));
        briefPanel.setPreferredSize(new Dimension(600, 120));

        contentArea = new JTextArea(5, 50);
        contentArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);

        JScrollPane briefScroll = new JScrollPane(contentArea);
        briefPanel.add(briefScroll, BorderLayout.CENTER);

        // 富文本详情
        JPanel richPanel = new JPanel(new BorderLayout());
        richPanel.setBorder(BorderFactory.createTitledBorder("活动详情（富文本）"));
        richPanel.setPreferredSize(new Dimension(600, 300));

        // 富文本工具栏
        JPanel toolbarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbarPanel.setBackground(Color.WHITE);

        JButton boldBtn = createToolbarButton("B", "加粗");
        JButton italicBtn = createToolbarButton("I", "斜体");
        JButton underlineBtn = createToolbarButton("U", "下划线");
        JButton colorBtn = createToolbarButton("颜色", "文字颜色");
        JButton imageBtn = createToolbarButton("图片", "插入图片");

        toolbarPanel.add(boldBtn);
        toolbarPanel.add(italicBtn);
        toolbarPanel.add(underlineBtn);
toolbarPanel.add(colorBtn);
        toolbarPanel.add(imageBtn);

        // 富文本编辑器
        richContentPane = new JTextPane();
        richContentPane.setContentType("text/html");
        richContentPane.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        JScrollPane richScroll = new JScrollPane(richContentPane);

        richPanel.add(toolbarPanel, BorderLayout.NORTH);
        richPanel.add(richScroll, BorderLayout.CENTER);
// 添加工具栏按钮事件
        boldBtn.addActionListener(e -> applyStyle("<b>", "</b>"));
        italicBtn.addActionListener(e -> applyStyle("<i>", "</i>"));
        underlineBtn.addActionListener(e -> applyStyle("<u>", "</u>"));

        colorBtn.addActionListener(e -> {
            Color color = JColorChooser.showDialog(ActivityPublishFrame.this, "选择文字颜色", Color.BLACK);
            if (color != null) {
                applyStyle("<font color='" + String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue()) + "'>", "</font>");
            }
        });

        imageBtn.addActionListener(e -> insertImage());

        // 布局
        panel.add(briefPanel, BorderLayout.NORTH);
        panel.add(richPanel, BorderLayout.CENTER);

        return panel;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("微软雅黑", Font.BOLD, 14));
        label.setPreferredSize(new Dimension(100, 30));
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

    private JButton createToolbarButton(String text, String tooltip) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setPreferredSize(new Dimension(40, 25));
        button.setToolTipText(tooltip);
        return button;
    }

    private void applyStyle(String startTag, String endTag) {
        String selectedText = richContentPane.getSelectedText();
        if (selectedText != null && !selectedText.isEmpty()) {
            String styledText = startTag + selectedText + endTag;
            richContentPane.replaceSelection(styledText);
        } else {
            JOptionPane.showMessageDialog(this, "请先选择要格式化的文本", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * 在富文本编辑器中插入图片
     */
    private void insertImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择要插入的图片");
        fileChooser.setFileFilter(new FileNameExtensionFilter(
            "图片文件 (*.jpg, *.jpeg, *.png, *.gif)", "jpg", "jpeg", "png", "gif"));
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File imageFile = fileChooser.getSelectedFile();
            if (imageFile.length() > 2 * 1024 * 1024) { // 2MB限制
                JOptionPane.showMessageDialog(this, "图片大小不能超过2MB！", "文件过大", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            try {
                // 复制图片到项目目录
                String imagePath = copyImageToProject(imageFile);
                if (imagePath != null) {
                    // 在富文本中插入图片标签
                    String imageTag = "<img src=\"file:" + imagePath + "\" width=\"300\" />";
                    richContentPane.replaceSelection(imageTag);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "图片插入失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void setDefaultValues() {
        // 设置默认值
        nameField.setText("");
        timeChooser.setDate(new Date());
        deadlineChooser.setDate(new Date());
        locationField.setText("");
        maxParticipantsSpinner.setValue(50);
        scopeCombo.setSelectedIndex(0);
        typeCombo.setSelectedIndex(0);
        statusCombo.setSelectedItem("报名中");
        contentArea.setText("");
        richContentPane.setText("");
        
        // 重置图片相关字段
        if (imageLabel != null) {
            imageLabel.setText("未选择图片");
        }
        selectedImageFile = null;
        imageFileName = null;
        if (removeImageBtn != null) {
            removeImageBtn.setEnabled(false);
        }
    }

    /**
     * 上传图片
     */
    private void uploadImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择活动图片");
        fileChooser.setFileFilter(new FileNameExtensionFilter(
            "图片文件 (*.jpg, *.jpeg, *.png, *.gif)", "jpg", "jpeg", "png", "gif"));
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedImageFile = fileChooser.getSelectedFile();
            if (selectedImageFile.length() > 5 * 1024 * 1024) { // 5MB限制
                JOptionPane.showMessageDialog(this, "图片大小不能超过5MB！", "文件过大", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            imageFileName = selectedImageFile.getName();
            imageLabel.setText(imageFileName);
            removeImageBtn.setEnabled(true);
        }
    }

   
    /**
     * 移除图片
     */
    private void removeImage() {
        selectedImageFile = null;
        imageFileName = null;
        imageLabel.setText("未选择图片");
        removeImageBtn.setEnabled(false);
    }

    /**
     * 复制图片到项目目录
     */
    private String copyImageToProject(File imageFile) {
        try {
            // 创建images目录
            File imagesDir = new File("images/activity");
            if (!imagesDir.exists()) {
                imagesDir.mkdirs();
            }
            
            // 生成唯一文件名
            String extension = "";
            int i = imageFile.getName().lastIndexOf('.');
            if (i > 0) {
                extension = imageFile.getName().substring(i);
            }
            String newFileName = System.currentTimeMillis() + "_" + imageFile.getName();
            File destFile = new File(imagesDir, newFileName);
            
            // 复制文件
            Files.copy(imageFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            
            return destFile.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "图片保存失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void publishActivity() {
        // 收集表单数据
        String name = nameField.getText().trim();
        Date time = timeChooser.getDate();
        Date deadline = deadlineChooser.getDate();
        String location = locationField.getText().trim();
        String content = contentArea.getText().trim();
        String richContent = richContentPane.getText();
        int maxParticipants = (Integer) maxParticipantsSpinner.getValue();
        String scope = (String) scopeCombo.getSelectedItem();
        String type = (String) typeCombo.getSelectedItem();
        String status = (String) statusCombo.getSelectedItem();

        // 验证输入
        if (!validateInput(name, time, deadline, location, content)) {
            return;
        }

        // 处理图片上传
        String imagePath = null;
        String imageName = null;
        long imageSize = 0;
        
        if (selectedImageFile != null) {
            imagePath = copyImageToProject(selectedImageFile);
            if (imagePath != null) {
                imageName = selectedImageFile.getName();
                imageSize = selectedImageFile.length();
            } else {
                JOptionPane.showMessageDialog(this, "图片上传失败，活动发布中止", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // 创建活动对象
        Activity activity = new Activity();
        activity.setPublisherId(publisher.getUserid());
        activity.setActivityName(name);
        activity.setActivityTime(time);
        activity.setLocation(location);
        activity.setContent(content);
        activity.setRichContent(richContent);
        activity.setStatus(status);
        activity.setDeadline(deadline);
        activity.setMaxParticipants(maxParticipants);
        activity.setScope(scope);
        activity.setType(type);
        
        // 设置图片信息
        activity.setImagePath(imagePath);
        activity.setImageName(imageName);
        activity.setImageSize(imageSize);

        // 社团发布的活动需要管理员审核
        if ("社团".equals(publisher.getUsertype())) {
            activity.setStatus("待审核");
        }

        // 修复：publishActivity方法只需要一个参数，移除publisher参数
        if (activityService.publishActivity(activity)) {
            JOptionPane.showMessageDialog(this,
                    "活动发布成功！" +
                            ("社团".equals(publisher.getUsertype()) ? "请等待管理员审核。" : ""),
                    "成功", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "活动发布失败！请检查输入信息。",
                    "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateInput(String name, Date time, Date deadline, String location, String content) {
        // 检查必填字段
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写活动名称！", "输入错误", JOptionPane.ERROR_MESSAGE);
            nameField.requestFocus();
            return false;
        }

        if (time == null) {
            JOptionPane.showMessageDialog(this, "请选择活动时间！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (deadline == null) {
            JOptionPane.showMessageDialog(this, "请选择报名截止时间！", "输入错误", JOptionPane.ERROR_MESSAGE);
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

        // 检查时间逻辑
        Date now = new Date();
        
        // 如果活动时间在当前时间之前（历史活动），报名截止时间可以设置为活动时间之前
        if (time.before(now)) {
            // 历史活动：报名截止时间必须在活动时间之前
            if (deadline.after(time)) {
                JOptionPane.showMessageDialog(this, "历史活动的报名截止时间不能晚于活动开始时间！", "时间错误", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } else {
            // 未来活动：报名截止时间必须在当前时间之后，且在活动开始时间之前
            if (deadline.before(now)) {
                JOptionPane.showMessageDialog(this, "报名截止时间不能早于当前时间！", "时间错误", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            if (deadline.after(time)) {
                JOptionPane.showMessageDialog(this, "报名截止时间不能晚于活动开始时间！", "时间错误", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }

        // 检查活动名称长度
        if (name.length() > 100) {
            JOptionPane.showMessageDialog(this, "活动名称不能超过100个字符！", "输入错误", JOptionPane.ERROR_MESSAGE);
            nameField.requestFocus();
            return false;
        }

        return true;
    }


}