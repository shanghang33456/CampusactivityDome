package view;
// 活动回顾上传主界面
import entity.ActivityReview;
import entity.User;
import service.ActivityReviewService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ActivityReviewUploadFrame extends JFrame {
    private User publisher;
    private Integer activityId; // 可以为null，表示需要用户输入
    private ActivityReviewService reviewService = new ActivityReviewService();

    // 表单组件
    private JTextField activityIdField;
    private JTextArea contentArea;
    private JButton uploadBtn;
    private JButton cancelBtn;
    private JButton browseBtn;
    private JList<String> imageList;
    private DefaultListModel<String> imageListModel;
    private List<File> selectedImages;
    
    // 视频上传组件
    private JButton videoBrowseBtn;
    private JLabel videoInfoLabel;
    private File selectedVideo;
    private JButton videoRemoveBtn;
    private JButton videoPreviewBtn;

    public ActivityReviewUploadFrame(User publisher) {
        this.publisher = publisher;
        this.activityId = null;
        initializeUI();
    }

    public ActivityReviewUploadFrame(User publisher, int activityId) {
        this.publisher = publisher;
        this.activityId = activityId;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("上传活动回顾 - " + publisher.getUsername());
        setSize(650, 600); // 增加高度以容纳视频上传区域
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
        JLabel titleLabel = new JLabel("上传活动回顾", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 120, 215));
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // 表单面板
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(new Color(240, 245, 250));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 活动ID输入面板
        JPanel activityIdPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        activityIdPanel.setBackground(new Color(240, 245, 250));
        activityIdPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel activityIdLabel = new JLabel("活动ID*:");
        activityIdLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        activityIdLabel.setPreferredSize(new Dimension(80, 30));
        activityIdPanel.add(activityIdLabel);

        activityIdField = new JTextField(15);
        activityIdField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        if (activityId != null) {
            activityIdField.setText(String.valueOf(activityId));
            activityIdField.setEditable(false); // 如果指定了活动ID，则不可编辑
        }
        activityIdPanel.add(activityIdField);

        // 添加活动ID查找按钮
        JButton findActivityBtn = createStyledButton("查找活动", new Color(0, 123, 255), 100, 30);
        findActivityBtn.addActionListener(e -> findActivity());
        activityIdPanel.add(findActivityBtn);

        formPanel.add(activityIdPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 回顾内容面板
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(240, 245, 250));
        contentPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.setBorder(BorderFactory.createTitledBorder("回顾内容*"));

        contentArea = new JTextArea(8, 40); // 减少行数以容纳视频区域
        contentArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentPanel.add(contentScroll, BorderLayout.CENTER);

        formPanel.add(contentPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 图片上传面板
        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.setBackground(new Color(240, 245, 250));
        imagePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        imagePanel.setBorder(BorderFactory.createTitledBorder("上传图片（可选）"));

        // 图片列表
        imageListModel = new DefaultListModel<>();
        imageList = new JList<>(imageListModel);
        imageList.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        imageList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane imageScroll = new JScrollPane(imageList);
        imageScroll.setPreferredSize(new Dimension(300, 80));

        // 图片操作按钮面板
        JPanel imageButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        imageButtonPanel.setBackground(new Color(240, 245, 250));

        browseBtn = createStyledButton("选择图片", new Color(40, 167, 69), 100, 30);
        JButton removeBtn = createStyledButton("移除图片", new Color(220, 53, 69), 100, 30);
        JButton clearBtn = createStyledButton("清空图片", new Color(255, 193, 7), 100, 30);

        imageButtonPanel.add(browseBtn);
        imageButtonPanel.add(removeBtn);
        imageButtonPanel.add(clearBtn);

        imagePanel.add(imageScroll, BorderLayout.CENTER);
        imagePanel.add(imageButtonPanel, BorderLayout.SOUTH);

        formPanel.add(imagePanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 视频上传面板
        JPanel videoPanel = new JPanel(new BorderLayout());
        videoPanel.setBackground(new Color(240, 245, 250));
        videoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        videoPanel.setBorder(BorderFactory.createTitledBorder("上传视频（可选）"));

        // 视频信息显示
        videoInfoLabel = new JLabel("未选择视频文件（支持格式：MP4, AVI, MOV，最大100MB）", JLabel.CENTER);
        videoInfoLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        videoInfoLabel.setForeground(Color.GRAY);
        videoInfoLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // 视频操作按钮面板
        JPanel videoButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        videoButtonPanel.setBackground(new Color(240, 245, 250));

        videoBrowseBtn = createStyledButton("选择视频", new Color(23, 162, 184), 100, 30);
        videoRemoveBtn = createStyledButton("移除视频", new Color(220, 53, 69), 100, 30);
        videoPreviewBtn = createStyledButton("预览视频", new Color(255, 193, 7), 100, 30);

        videoRemoveBtn.setEnabled(false);
        videoPreviewBtn.setEnabled(false);

        videoButtonPanel.add(videoBrowseBtn);
        videoButtonPanel.add(videoRemoveBtn);
        videoButtonPanel.add(videoPreviewBtn);

        videoPanel.add(videoInfoLabel, BorderLayout.CENTER);
        videoPanel.add(videoButtonPanel, BorderLayout.SOUTH);

        formPanel.add(videoPanel);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(240, 245, 250));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        uploadBtn = createStyledButton("上传回顾", new Color(40, 167, 69), 120, 40);
        cancelBtn = createStyledButton("取消", new Color(108, 117, 125), 120, 40);

        buttonPanel.add(uploadBtn);
        buttonPanel.add(cancelBtn);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // 初始化图片列表
        selectedImages = new ArrayList<>();
        selectedVideo = null;

        // 事件处理
        browseBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                browseImages();
            }
        });

        removeBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                removeSelectedImage();
            }
        });

        clearBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearImages();
            }
        });

        // 视频按钮事件处理
        videoBrowseBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                browseVideo();
            }
        });

        videoRemoveBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                removeVideo();
            }
        });

        videoPreviewBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                previewVideo();
            }
        });

        uploadBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                uploadReview();
            }
        });

        cancelBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
int result = JOptionPane.showConfirmDialog(ActivityReviewUploadFrame.this,
                        "确定要取消上传吗？已填写的内容将丢失。", "确认取消",
                        JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (result == JOptionPane.YES_OPTION) {
                    dispose();
                }
            }
        });

        // 设置默认内容模板
setDefaultContent();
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

    private void findActivity() {
        String activityIdStr = JOptionPane.showInputDialog(this,
                "请输入要查找的活动ID:", "查找活动", JOptionPane.QUESTION_MESSAGE);
        if (activityIdStr != null && !activityIdStr.trim().isEmpty()) {
            try {
                int id = Integer.parseInt(activityIdStr.trim());
                // 这里可以调用Service验证活动是否存在
                // 暂时简单处理
                activityIdField.setText(activityIdStr);
                JOptionPane.showMessageDialog(this, "已设置活动ID: " + id, "成功",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "活动ID必须是数字！", "输入错误",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void browseImages() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择活动图片");
        fileChooser.setMultiSelectionEnabled(true); // 允许多选
        fileChooser.setFileFilter(new FileNameExtensionFilter(
                "图片文件 (*.jpg, *.jpeg, *.png, *.gif)", "jpg", "jpeg", "png", "gif"));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File[] files = fileChooser.getSelectedFiles();
            for (File file : files) {
                if (!selectedImages.contains(file)) {
                    selectedImages.add(file);
                    imageListModel.addElement(file.getName() + " (" + formatFileSize(file.length()) + ")");
                }
            }
            updateImageButtons();
        }
    }

    // 视频浏览方法
    private void browseVideo() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择活动视频");
        fileChooser.setMultiSelectionEnabled(false); // 只允许单选
        fileChooser.setFileFilter(new FileNameExtensionFilter(
                "视频文件 (*.mp4, *.avi, *.mov)", "mp4", "avi", "mov"));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            
            // 检查文件大小（限制100MB）
            long maxSize = 100 * 1024 * 1024; // 100MB
            if (file.length() > maxSize) {
                JOptionPane.showMessageDialog(this, 
                    "视频文件大小不能超过100MB！当前文件大小：" + formatFileSize(file.length()),
                    "文件过大", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            selectedVideo = file;
            videoInfoLabel.setText(file.getName() + " (" + formatFileSize(file.length()) + ")");
            videoInfoLabel.setForeground(Color.BLACK);
            videoInfoLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
            
            // 启用移除和预览按钮
            videoRemoveBtn.setEnabled(true);
            videoPreviewBtn.setEnabled(true);
        }
    }

    // 移除视频方法
    private void removeVideo() {
        if (selectedVideo != null) {
            int result = JOptionPane.showConfirmDialog(this,
                    "确定要移除已选择的视频吗？", "确认移除",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (result == JOptionPane.YES_OPTION) {
                selectedVideo = null;
                videoInfoLabel.setText("未选择视频文件（支持格式：MP4, AVI, MOV，最大100MB）");
                videoInfoLabel.setForeground(Color.GRAY);
                videoInfoLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
                
                // 禁用移除和预览按钮
                videoRemoveBtn.setEnabled(false);
                videoPreviewBtn.setEnabled(false);
            }
        }
    }

    // 预览视频方法
    private void previewVideo() {
        if (selectedVideo != null) {
            try {
                // 使用系统默认程序打开视频文件
                Desktop.getDesktop().open(selectedVideo);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "无法预览视频文件：" + e.getMessage() + "\n请确保系统有支持该视频格式的播放器。",
                        "预览失败", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void removeSelectedImage() {
        int selectedIndex = imageList.getSelectedIndex();
        if (selectedIndex != -1) {
            selectedImages.remove(selectedIndex);
            imageListModel.remove(selectedIndex);
            updateImageButtons();
        } else {
            JOptionPane.showMessageDialog(this, "请先选择要移除的图片！", "提示",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void clearImages() {
        if (!selectedImages.isEmpty()) {
            int result = JOptionPane.showConfirmDialog(this,
                    "确定要清空所有已选择的图片吗？", "确认清空",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (result == JOptionPane.YES_OPTION) {
                selectedImages.clear();
                imageListModel.clear();
                updateImageButtons();
            }
        }
    }

    private void updateImageButtons() {
        boolean hasImages = !selectedImages.isEmpty();
        browseBtn.setEnabled(hasImages || selectedImages.size() < 10); // 限制最多10张图片
    }

    private String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.1f KB", size / 1024.0);
        } else {
            return String.format("%.1f MB", size / (1024.0 * 1024.0));
        }
    }

    private void setDefaultContent() {
        // 设置默认的回顾内容模板
        String template = "请在此处填写活动回顾内容：\n\n" +
                "活动概况：\n" +
                "活动时间：\n" +
                "参与人数：\n" +
                "活动亮点：\n" +
                "成果总结：\n" +
                "未来展望：";
        contentArea.setText(template);
    }

    private void uploadReview() {
        try {
            // 收集数据
            int activityId = Integer.parseInt(activityIdField.getText().trim());
            String content = contentArea.getText().trim();
            
            // 修复：使用正确的变量名
            String imagePathsStr = processImages(); // 使用processImages方法处理图片路径
            String videoPathStr = processVideo();   // 使用processVideo方法处理视频路径
            
            // 输入验证
            if (!validateInput(activityId, content)) {
                return;
            }
            
            // 创建回顾对象
            ActivityReview review = new ActivityReview();
            review.setActivityId(activityId);
            review.setUserId(publisher.getUserid());
            review.setPublisherId(publisher.getUserid());
            
            // 自动生成标题（修复：缺少title字段）
            String title = "活动" + activityId + "的回顾";
            review.setTitle(title);
            
            review.setContent(content);
            review.setRichContent(content);
            review.setImagePaths(imagePathsStr);
            review.setVideoPath(videoPathStr);
            review.setStatus("已发布");
            
            // 修复：使用java.sql.Timestamp而不是java.util.Date
            java.sql.Timestamp currentTime = new java.sql.Timestamp(System.currentTimeMillis());
            review.setCreateTime(currentTime);
            review.setUpdateTime(currentTime);
            
            // 调用服务提交回顾
            boolean success = reviewService.submitReview(review);
            
            if (success) {
                JOptionPane.showMessageDialog(this, "回顾上传成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "回顾上传失败，请检查活动ID是否正确或您是否已提交过回顾！", "失败", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "活动ID必须是数字！", "输入错误", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "上传过程中出现错误：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private boolean validateInput(int activityId, String content) {
        // 检查必填字段
        if (activityId <= 0) {
            JOptionPane.showMessageDialog(this, "活动ID必须是正整数！", "输入错误", JOptionPane.ERROR_MESSAGE);
            activityIdField.requestFocus();
            return false;
        }
    
        if (content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写回顾内容！", "输入错误", JOptionPane.ERROR_MESSAGE);
            contentArea.requestFocus();
            return false;
        }
    
        if (content.length() < 10) {
            JOptionPane.showMessageDialog(this, "回顾内容太短，请至少填写10个字符！", "输入错误", JOptionPane.ERROR_MESSAGE);
            contentArea.requestFocus();
            return false;
        }
    
        if (content.length() > 5000) {
            JOptionPane.showMessageDialog(this, "回顾内容不能超过5000个字符！", "输入错误", JOptionPane.ERROR_MESSAGE);
            contentArea.requestFocus();
            return false;
        }
    
        return true;
    }

    private String processImages() {
        if (selectedImages.isEmpty()) {
            return null;
        }

        // 创建回顾图片目录
        File reviewImageDir = new File("images/review");
        if (!reviewImageDir.exists()) {
            boolean created = reviewImageDir.mkdirs();
            if (!created) {
                JOptionPane.showMessageDialog(this, 
                    "无法创建图片目录: " + reviewImageDir.getAbsolutePath(),
                    "目录创建错误", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }

        StringBuilder sb = new StringBuilder();
        for (File file : selectedImages) {
            try {
                // 生成唯一文件名（时间戳+原文件名）
                String timestamp = String.valueOf(System.currentTimeMillis());
                String originalName = file.getName();
                String newFileName = timestamp + "_" + originalName;
                
                // 目标文件路径
                File destFile = new File(reviewImageDir, newFileName);
                
                // 检查源文件是否存在
                if (!file.exists()) {
                    JOptionPane.showMessageDialog(this, 
                        "源文件不存在: " + file.getAbsolutePath(),
                        "文件错误", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
                
                // 复制文件
                java.nio.file.Files.copy(file.toPath(), destFile.toPath(), 
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                
                // 验证文件是否复制成功
                if (!destFile.exists()) {
                    JOptionPane.showMessageDialog(this, 
                        "文件复制失败: " + destFile.getAbsolutePath(),
                        "文件复制错误", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
                
                // 存储相对路径
                if (sb.length() > 0) {
                    sb.append(",");
                }
                sb.append("images/review/").append(newFileName);
                
                System.out.println("图片文件复制成功: " + file.getName() + " -> " + destFile.getAbsolutePath());
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "复制图片文件失败：" + file.getName() + "\n错误：" + e.getMessage(),
                    "文件处理错误", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
                return null;
            }
        }
        return sb.toString();
    }
    
    // 处理视频文件
    private String processVideo() {
        if (selectedVideo == null) {
            return null;
        }
        
        // 创建回顾视频目录
        File reviewVideoDir = new File("videos/review");
        if (!reviewVideoDir.exists()) {
            boolean created = reviewVideoDir.mkdirs();
            if (!created) {
                JOptionPane.showMessageDialog(this, 
                    "无法创建视频目录: " + reviewVideoDir.getAbsolutePath(),
                    "目录创建错误", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }
        
        try {
            // 生成唯一文件名（时间戳+原文件名）
            String timestamp = String.valueOf(System.currentTimeMillis());
            String originalName = selectedVideo.getName();
            String newFileName = timestamp + "_" + originalName;
            
            // 目标文件路径
            File destFile = new File(reviewVideoDir, newFileName);
            
            // 检查源文件是否存在
            if (!selectedVideo.exists()) {
                JOptionPane.showMessageDialog(this, 
                    "源视频文件不存在: " + selectedVideo.getAbsolutePath(),
                    "文件错误", JOptionPane.ERROR_MESSAGE);
                return null;
            }
            
            // 复制文件
            java.nio.file.Files.copy(selectedVideo.toPath(), destFile.toPath(), 
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            
            // 验证文件是否复制成功
            if (!destFile.exists()) {
                JOptionPane.showMessageDialog(this, 
                    "视频文件复制失败: " + destFile.getAbsolutePath(),
                    "文件复制错误", JOptionPane.ERROR_MESSAGE);
                return null;
            }
            
            // 存储相对路径
            String resultPath = "videos/review/" + newFileName;
            System.out.println("视频文件复制成功: " + selectedVideo.getName() + " -> " + destFile.getAbsolutePath());
            return resultPath;
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "复制视频文件失败：" + selectedVideo.getName() + "\n错误：" + e.getMessage(),
                "文件处理错误", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return null;
        }
    }
    
    // 添加缺失的clearForm方法
    private void clearForm() {
        // 清空活动ID字段（如果当前activityId为null，说明可以编辑）
        if (activityId == null) {
            activityIdField.setText("");
        }
        
        // 清空内容区域
        contentArea.setText("");
        
        // 清空图片列表
        selectedImages.clear();
        imageListModel.clear();
        
        // 清空视频选择
        selectedVideo = null;
        videoInfoLabel.setText("未选择视频文件（支持格式：MP4, AVI, MOV，最大100MB）");
        videoInfoLabel.setForeground(Color.GRAY);
        videoRemoveBtn.setEnabled(false);
        videoPreviewBtn.setEnabled(false);
        
        // 更新按钮状态
        updateImageButtons();
    }
}