package view;
// 活动回顾编辑主界面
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

public class ActivityReviewEditFrame extends JFrame {
    private ActivityReview review;
    private User currentUser;
    private ActivityReviewService reviewService = new ActivityReviewService();

    // 表单组件
    private JTextArea contentArea;
    private JButton saveBtn;
    private JButton cancelBtn;
    private JButton browseBtn;
    private JList<String> imageList;
    private DefaultListModel<String> imageListModel;
    private List<File> selectedImages;
    
    // 图片操作按钮
    private JButton removeBtn;
    private JButton clearBtn;
    
    // 视频上传组件
    private JButton videoBrowseBtn;
    private JLabel videoInfoLabel;
    private File selectedVideo;
    private JButton videoRemoveBtn;
    private JButton videoPreviewBtn;

    public ActivityReviewEditFrame(ActivityReview review, User currentUser) {
        this.review = review;
        this.currentUser = currentUser;
        initializeUI();
        loadReviewData();
    }

    private void initializeUI() {
        setTitle("编辑活动回顾 - " + review.getReviewId());
        setSize(650, 600);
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
        JLabel titleLabel = new JLabel("编辑活动回顾", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 120, 215));
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // 表单面板
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(new Color(240, 245, 250));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 基本信息面板
        JPanel infoPanel = new JPanel(new GridLayout(0, 2, 10, 5));
        infoPanel.setBackground(new Color(240, 245, 250));
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.setBorder(BorderFactory.createTitledBorder("基本信息"));

        addInfoRow(infoPanel, "回顾ID:", String.valueOf(review.getReviewId()));
        addInfoRow(infoPanel, "活动名称:", review.getActivityName());
        addInfoRow(infoPanel, "发布者:", review.getUsername());
        addInfoRow(infoPanel, "发布时间:", review.getCreateTime().toString());

        formPanel.add(infoPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // 回顾内容面板
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(240, 245, 250));
        contentPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.setBorder(BorderFactory.createTitledBorder("回顾内容*"));

        contentArea = new JTextArea(8, 40);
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
        removeBtn = createStyledButton("移除图片", new Color(220, 53, 69), 100, 30);
        clearBtn = createStyledButton("清空图片", new Color(255, 193, 7), 100, 30);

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

        saveBtn = createStyledButton("保存修改", new Color(40, 167, 69), 120, 40);
        cancelBtn = createStyledButton("取消", new Color(108, 117, 125), 120, 40);

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // 事件处理
        setupEventHandlers();
    }

    private void loadReviewData() {
        // 加载回顾内容
        contentArea.setText(review.getContent() != null ? review.getContent() : "");

        // 加载现有图片
        if (review.getImagePaths() != null && !review.getImagePaths().trim().isEmpty()) {
            String[] paths = review.getImagePaths().split(",");
            for (String path : paths) {
                String trimmedPath = path.trim();
                if (!trimmedPath.isEmpty()) {
                    imageListModel.addElement(trimmedPath);
                }
            }
        }

        // 加载现有视频
        if (review.getVideoPath() != null && !review.getVideoPath().trim().isEmpty()) {
            videoInfoLabel.setText("已选择视频: " + review.getVideoPath());
            selectedVideo = new File(review.getVideoPath());
            videoRemoveBtn.setEnabled(true);
            videoPreviewBtn.setEnabled(true);
        }
    }

    private void setupEventHandlers() {
        // 图片选择事件
        browseBtn.addActionListener(e -> selectImages());

        // 图片移除事件 - 修复：直接使用成员变量
        removeBtn.addActionListener(e -> removeSelectedImage());

        // 图片清空事件 - 修复：直接使用成员变量
        clearBtn.addActionListener(e -> clearImages());

        // 视频选择事件
        videoBrowseBtn.addActionListener(e -> selectVideo());

        // 视频移除事件
        videoRemoveBtn.addActionListener(e -> removeVideo());

        // 视频预览事件
        videoPreviewBtn.addActionListener(e -> previewVideo());

        // 保存按钮事件
        saveBtn.addActionListener(e -> saveReview());

        // 取消按钮事件
        cancelBtn.addActionListener(e -> dispose());
    }

    private void selectImages() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setMultiSelectionEnabled(true);
        fileChooser.setFileFilter(new FileNameExtensionFilter("图片文件", "jpg", "jpeg", "png", "gif", "bmp"));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File[] files = fileChooser.getSelectedFiles();
            for (File file : files) {
                if (file.length() > 10 * 1024 * 1024) { // 10MB限制
                    JOptionPane.showMessageDialog(this, "图片文件大小不能超过10MB: " + file.getName(), "文件过大", JOptionPane.WARNING_MESSAGE);
                    continue;
                }
                imageListModel.addElement(file.getAbsolutePath());
            }
        }
    }

    private void removeSelectedImage() {
        int selectedIndex = imageList.getSelectedIndex();
        if (selectedIndex != -1) {
            imageListModel.remove(selectedIndex);
        } else {
            JOptionPane.showMessageDialog(this, "请先选择要移除的图片", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void clearImages() {
        int result = JOptionPane.showConfirmDialog(this, "确定要清空所有图片吗？", "确认清空", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            imageListModel.clear();
        }
    }

    private void selectVideo() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("视频文件", "mp4", "avi", "mov", "wmv"));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (file.length() > 100 * 1024 * 1024) { // 100MB限制
                JOptionPane.showMessageDialog(this, "视频文件大小不能超过100MB", "文件过大", JOptionPane.WARNING_MESSAGE);
                return;
            }
            selectedVideo = file;
            videoInfoLabel.setText("已选择视频: " + file.getName());
            videoRemoveBtn.setEnabled(true);
            videoPreviewBtn.setEnabled(true);
        }
    }

    private void removeVideo() {
        int result = JOptionPane.showConfirmDialog(this, "确定要移除视频吗？", "确认移除", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            selectedVideo = null;
            videoInfoLabel.setText("未选择视频文件（支持格式：MP4, AVI, MOV，最大100MB）");
            videoRemoveBtn.setEnabled(false);
            videoPreviewBtn.setEnabled(false);
        }
    }

    private void previewVideo() {
        if (selectedVideo != null && selectedVideo.exists()) {
            try {
                Desktop.getDesktop().open(selectedVideo);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "无法播放视频: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveReview() {
        // 验证内容
        String content = contentArea.getText().trim();
        if (content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "回顾内容不能为空！", "输入错误", JOptionPane.WARNING_MESSAGE);
            contentArea.requestFocus();
            return;
        }

        // 更新回顾对象
        review.setContent(content);

        // 更新图片路径
        StringBuilder imagePaths = new StringBuilder();
        for (int i = 0; i < imageListModel.size(); i++) {
            if (i > 0) imagePaths.append(",");
            imagePaths.append(imageListModel.getElementAt(i));
        }
        review.setImagePaths(imagePaths.toString());

        // 更新视频路径
        if (selectedVideo != null) {
            review.setVideoPath(selectedVideo.getAbsolutePath());
        } else {
            review.setVideoPath(null);
        }

        // 设置更新时间
        review.setUpdateTime(new java.sql.Timestamp(new Date().getTime()));

        // 保存到数据库
        if (reviewService.updateReview(review)) {
            JOptionPane.showMessageDialog(this, "回顾修改成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "回顾修改失败！", "错误", JOptionPane.ERROR_MESSAGE);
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

    private void addInfoRow(JPanel panel, String label, String value) {
        JPanel rowPanel = new JPanel(new BorderLayout());
        rowPanel.setBackground(new Color(240, 245, 250));

        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(new Font("微软雅黑", Font.BOLD, 12));
        labelComponent.setPreferredSize(new Dimension(80, 25));

        JLabel valueComponent = new JLabel(value);
        valueComponent.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        rowPanel.add(labelComponent, BorderLayout.WEST);
        rowPanel.add(valueComponent, BorderLayout.CENTER);

        panel.add(rowPanel);
    }
}