package view;

import entity.ActivityReview;
import entity.User;
import service.ActivityReviewService;
import service.ActivityService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class ReviewDetailDialog extends JDialog {
    private ActivityReview review;
    private User currentUser;
    private ActivityReviewService reviewService;
    private ActivityService activityService;

    public ReviewDetailDialog(ActivityReview review, User currentUser) {
        this.review = review;
        this.currentUser = currentUser;
        this.reviewService = new ActivityReviewService();
        this.activityService = new ActivityService();

        initUI();
        setupDialog();
    }

    private void initUI() {
        setTitle("回顾详情 - " + (review.getTitle() != null ? review.getTitle() : "无标题"));
        setSize(800, 700); // 增加窗口大小以容纳媒体内容
        setLocationRelativeTo(null);
        setModal(true);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("微软雅黑", Font.BOLD, 12));

        // 基本信息选项卡
        JPanel basicInfoPanel = createBasicInfoPanel();
        tabbedPane.addTab("基本信息", basicInfoPanel);

        // 内容详情选项卡
        JPanel contentPanel = createContentPanel();
        tabbedPane.addTab("内容详情", contentPanel);

        // 媒体内容选项卡
        JPanel mediaPanel = createMediaPanel();
        tabbedPane.addTab("媒体内容", mediaPanel);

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

        setLayout(new BorderLayout());
        add(tabbedPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void setupDialog() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private JPanel createBasicInfoPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        addInfoRow(panel, "回顾ID:", String.valueOf(review.getReviewId()));
        addInfoRow(panel, "活动名称:", review.getActivityName());
        addInfoRow(panel, "发布者:", review.getUsername() + " (" + review.getClubname() + ")");
        addInfoRow(panel, "发布时间:", formatTime(review.getCreateTime()));
        addInfoRow(panel, "状态:", review.getStatus());
        addInfoRow(panel, "创建时间:", new SimpleDateFormat("yyyy-MM-dd HH:mm").format(review.getCreateTime()));
        if (review.getUpdateTime() != null) {
            addInfoRow(panel, "更新时间:", new SimpleDateFormat("yyyy-MM-dd HH:mm").format(review.getUpdateTime()));
        }

        return panel;
    }

    private JPanel createContentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 内容标题
        JLabel contentLabel = new JLabel("回顾内容:");
        contentLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        contentLabel.setForeground(Color.DARK_GRAY);

        // 内容文本区域
        JTextArea contentArea = new JTextArea(review.getContent() != null ? review.getContent() : "无内容");
        contentArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setEditable(false);
        contentArea.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(contentArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("详细内容"));

        panel.add(contentLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createMediaPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 图片显示区域
        JPanel imagePanel = createImagePanel();
        // 视频显示区域
        JPanel videoPanel = createVideoPanel();

        JPanel mediaContainer = new JPanel(new BorderLayout(10, 10));
        mediaContainer.add(imagePanel, BorderLayout.CENTER);
        mediaContainer.add(videoPanel, BorderLayout.SOUTH);

        panel.add(mediaContainer, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createImagePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("图片"));

        JPanel imageContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        imageContainer.setBackground(Color.WHITE);

        String imagePaths = review.getImagePaths();
        if (imagePaths != null && !imagePaths.trim().isEmpty()) {
            // 分割图片路径（假设用逗号分隔）
            String[] paths = imagePaths.split(",");
            for (String path : paths) {
                String trimmedPath = path.trim();
                if (!trimmedPath.isEmpty()) {
                    try {
                        // 处理路径：如果是相对路径，尝试多种可能的位置
                        File imageFile = resolveImagePath(trimmedPath);
                        
                        if (imageFile.exists()) {
                            // 创建缩略图
                            ImageIcon originalIcon = new ImageIcon(imageFile.getAbsolutePath());
                            Image scaledImage = originalIcon.getImage().getScaledInstance(150, 100, Image.SCALE_SMOOTH);
                            JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
                            imageLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
                            
                            // 添加点击查看大图功能
                            imageLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
                            imageLabel.addMouseListener(new java.awt.event.MouseAdapter() {
                                public void mouseClicked(java.awt.event.MouseEvent evt) {
                                    showImageInDialog(originalIcon, imageFile.getName());
                                }
                            });
                            
                            imageContainer.add(imageLabel);
                        } else {
                            // 文件不存在，显示占位符
                            JLabel missingLabel = new JLabel("图片丢失: " + trimmedPath);
                            missingLabel.setForeground(Color.RED);
                            imageContainer.add(missingLabel);
                            System.out.println("图片文件不存在: " + imageFile.getAbsolutePath());
                        }
                    } catch (Exception e) {
                        JLabel errorLabel = new JLabel("图片加载失败: " + e.getMessage());
                        errorLabel.setForeground(Color.RED);
                        imageContainer.add(errorLabel);
                        e.printStackTrace();
                    }
                }
            }
        } else {
            JLabel noImageLabel = new JLabel("暂无图片");
            noImageLabel.setForeground(Color.GRAY);
            imageContainer.add(noImageLabel);
        }

        JScrollPane scrollPane = new JScrollPane(imageContainer);
        scrollPane.setPreferredSize(new Dimension(700, 200));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createVideoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("视频"));

        String videoPath = review.getVideoPath();
        if (videoPath != null && !videoPath.trim().isEmpty()) {
            // 处理路径：如果是相对路径，尝试多种可能的位置
            File videoFile = resolveVideoPath(videoPath);
            
            if (videoFile.exists()) {
                JPanel videoContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
                videoContainer.setBackground(Color.WHITE);

                // 显示视频信息
                JLabel videoInfo = new JLabel("视频文件: " + videoFile.getName());
                videoInfo.setFont(new Font("微软雅黑", Font.PLAIN, 12));

                // 播放按钮
                JButton playBtn = new JButton("播放视频");
                playBtn.addActionListener(e -> {
                    try {
                        // 使用系统默认程序打开视频文件
                        Desktop.getDesktop().open(videoFile);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, 
                            "无法播放视频: " + ex.getMessage(), 
                            "错误", JOptionPane.ERROR_MESSAGE);
                    }
                });

                videoContainer.add(videoInfo);
                videoContainer.add(playBtn);
                panel.add(videoContainer, BorderLayout.CENTER);
            } else {
                JLabel missingLabel = new JLabel("视频文件不存在: " + videoPath);
                missingLabel.setForeground(Color.RED);
                panel.add(missingLabel, BorderLayout.CENTER);
                System.out.println("视频文件不存在: " + videoFile.getAbsolutePath());
            }
        } else {
            JLabel noVideoLabel = new JLabel("暂无视频");
            noVideoLabel.setForeground(Color.GRAY);
            panel.add(noVideoLabel, BorderLayout.CENTER);
        }

        return panel;
    }

    /**
     * 解析图片路径，支持旧数据（仅文件名）和新数据（完整相对路径）
     */
    private File resolveImagePath(String path) {
        File file = new File(path);
        
        // 如果已经是绝对路径或相对路径存在，直接返回
        if (file.exists()) {
            return file;
        }
        
        // 尝试在images/review目录下查找
        File reviewDirFile = new File("images/review", path);
        if (reviewDirFile.exists()) {
            return reviewDirFile;
        }
        
        // 尝试在images/activity目录下查找（兼容旧数据）
        File activityDirFile = new File("images/activity", path);
        if (activityDirFile.exists()) {
            return activityDirFile;
        }
        
        // 尝试在项目根目录下查找
        File rootFile = new File(path);
        if (rootFile.exists()) {
            return rootFile;
        }
        
        return file; // 返回原始路径的文件对象
    }
    
    /**
     * 解析视频路径，支持旧数据（仅文件名）和新数据（完整相对路径）
     */
    private File resolveVideoPath(String path) {
        File file = new File(path);
        
        // 如果已经是绝对路径或相对路径存在，直接返回
        if (file.exists()) {
            return file;
        }
        
        // 尝试在videos/review目录下查找
        File reviewDirFile = new File("videos/review", path);
        if (reviewDirFile.exists()) {
            return reviewDirFile;
        }
        
        // 尝试在项目根目录下查找
        File rootFile = new File(path);
        if (rootFile.exists()) {
            return rootFile;
        }
        
        return file; // 返回原始路径的文件对象
    }

    private void showImageInDialog(ImageIcon imageIcon, String imageName) {
        JDialog imageDialog = new JDialog(this, "图片预览 - " + imageName, true);
        imageDialog.setSize(600, 500);
        imageDialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout());
        
        // 显示原始大小的图片
        JLabel imageLabel = new JLabel(imageIcon);
        JScrollPane scrollPane = new JScrollPane(imageLabel);
        
        // 关闭按钮
        JButton closeBtn = new JButton("关闭");
        closeBtn.addActionListener(e -> imageDialog.dispose());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(closeBtn);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        imageDialog.add(panel);
        imageDialog.setVisible(true);
    }

    /**
     * 格式化时间显示
     */
    private String formatTime(java.sql.Timestamp timestamp) {
        if (timestamp == null) {
            return "未知";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(new Date(timestamp.getTime()));
    }

    /**
     * 添加信息行
     */
    private void addInfoRow(JPanel panel, String label, String value) {
        JPanel rowPanel = new JPanel(new BorderLayout());
        rowPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(new Font("微软雅黑", Font.BOLD, 12));
        
        JLabel valueComponent = new JLabel(value);
        valueComponent.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        
        rowPanel.add(labelComponent, BorderLayout.WEST);
        rowPanel.add(valueComponent, BorderLayout.CENTER);
        
        panel.add(rowPanel);
    }
}