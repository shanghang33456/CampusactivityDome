package view;
// 活动回顾列表主界面
import entity.ActivityReview;
import entity.User;
import service.ActivityReviewService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ActivityReviewListFrame extends JFrame {
    private int activityId;
    private User currentUser;
    private ActivityReviewService reviewService = new ActivityReviewService();
    private DefaultTableModel tableModel;
    private JTable reviewTable;
    
    public ActivityReviewListFrame(int activityId, User user) {
        this.activityId = activityId;
        this.currentUser = user;
        initializeUI();
        loadReviews();
    }

    public ActivityReviewListFrame(User user) {
        this.activityId = -1;
        this.currentUser = user;
        initializeUI();
        loadReviews();
    }

    private void initializeUI() {
        setTitle(activityId == -1 ? "活动回顾管理" : "活动回顾 - 活动ID: " + activityId);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 顶部面板 - 标题和按钮
        JPanel topPanel = createTopPanel();
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // 表格面板
        JPanel tablePanel = createTablePanel();
        mainPanel.add(tablePanel, BorderLayout.CENTER);

        // 底部面板 - 操作按钮
        JPanel bottomPanel = createBottomPanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        
        // 标题
        JLabel titleLabel = new JLabel(activityId == -1 ? "所有活动回顾" : "活动回顾列表");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 100, 200));
        topPanel.add(titleLabel, BorderLayout.WEST);

        // 搜索面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JTextField searchField = new JTextField(15);
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        
        JButton searchBtn = new JButton("搜索");
        searchBtn.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            if (!keyword.isEmpty()) {
                JOptionPane.showMessageDialog(this, "搜索功能待实现", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        searchPanel.add(new JLabel("搜索:"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        
        topPanel.add(searchPanel, BorderLayout.EAST);
        
        return topPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        // 创建表格模型
        String[] columns = activityId == -1 ? 
            new String[]{"回顾ID", "发布者", "活动名称", "内容预览", "发布时间"} :
            new String[]{"回顾ID", "发布者", "内容预览", "发布时间", "操作"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reviewTable = new JTable(tableModel);
        customizeTable();

        JScrollPane scrollPane = new JScrollPane(reviewTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        // 上传回顾按钮（仅当有具体活动ID时显示）
        if (activityId != -1) {
            JButton uploadBtn = createSimpleButton("上传回顾");
            uploadBtn.addActionListener(e -> uploadReview());
            bottomPanel.add(uploadBtn);
        }
        
        // 编辑按钮
        JButton editBtn = createSimpleButton("编辑回顾");
        editBtn.addActionListener(e -> {
            int row = reviewTable.getSelectedRow();
            if (row != -1) {
                editReview(row);
            } else {
                JOptionPane.showMessageDialog(this, "请先选择要编辑的回顾记录", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        bottomPanel.add(editBtn);
        
        // 刷新按钮
        JButton refreshBtn = createSimpleButton("刷新");
        refreshBtn.addActionListener(e -> loadReviews());
        bottomPanel.add(refreshBtn);
        
        return bottomPanel;
    }

    private void customizeTable() {
        reviewTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        reviewTable.setRowHeight(30);
        reviewTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 13));
        reviewTable.setSelectionBackground(new Color(220, 235, 255));
        
        // 设置列宽
        if (activityId == -1) {
            reviewTable.getColumnModel().getColumn(0).setPreferredWidth(60);
            reviewTable.getColumnModel().getColumn(1).setPreferredWidth(100);
            reviewTable.getColumnModel().getColumn(2).setPreferredWidth(150);
            reviewTable.getColumnModel().getColumn(3).setPreferredWidth(300);
            reviewTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        } else {
            reviewTable.getColumnModel().getColumn(0).setPreferredWidth(60);
            reviewTable.getColumnModel().getColumn(1).setPreferredWidth(100);
            reviewTable.getColumnModel().getColumn(2).setPreferredWidth(350);
            reviewTable.getColumnModel().getColumn(3).setPreferredWidth(120);
            reviewTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        }

        // 双击查看详情
        reviewTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int row = reviewTable.getSelectedRow();
                    if (row != -1) {
                        viewReviewDetail(row);
                    }
                }
            }
        });

        // 右键菜单
        createContextMenu();
    }

    private void createContextMenu() {
        JPopupMenu contextMenu = new JPopupMenu();
        
        JMenuItem viewItem = new JMenuItem("查看详情");
        viewItem.addActionListener(e -> {
            int row = reviewTable.getSelectedRow();
            if (row != -1) {
                viewReviewDetail(row);
            }
        });
        
        JMenuItem editItem = new JMenuItem("编辑回顾");
        editItem.addActionListener(e -> {
            int row = reviewTable.getSelectedRow();
            if (row != -1) {
                editReview(row);
            }
        });
        
        JMenuItem deleteItem = new JMenuItem("删除回顾");
        deleteItem.addActionListener(e -> {
            int row = reviewTable.getSelectedRow();
            if (row != -1) {
                deleteReview(row);
            }
        });
        
        contextMenu.add(viewItem);
        contextMenu.add(editItem);
        contextMenu.addSeparator();
        contextMenu.add(deleteItem);
        
        // 设置表格的右键菜单
        reviewTable.setComponentPopupMenu(contextMenu);
        
        // 根据用户权限设置菜单项可用性
        reviewTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent e) {
                maybeShowPopup(e);
            }
            public void mouseReleased(java.awt.event.MouseEvent e) {
                maybeShowPopup(e);
            }
            private void maybeShowPopup(java.awt.event.MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int row = reviewTable.rowAtPoint(e.getPoint());
                    if (row != -1) {
                        reviewTable.setRowSelectionInterval(row, row);
                        
                        // 检查编辑权限
                        boolean canEdit = checkEditPermission(row);
                        editItem.setEnabled(canEdit);
                        deleteItem.setEnabled(canEdit);
                        
                        contextMenu.show(e.getComponent(), e.getX(), e.getY());
                    }
                }
            }
        });
    }

   

    private JButton createSimpleButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        button.setPreferredSize(new Dimension(80, 30));
        return button;
    }

    private void loadReviews() {
        SwingWorker<List<ActivityReview>, Void> worker = new SwingWorker<List<ActivityReview>, Void>() {
            @Override
            protected List<ActivityReview> doInBackground() throws Exception {
                if (activityId == -1) {
                    return reviewService.getAllReviews();
                } else {
                    return reviewService.getReviewsByActivity(activityId);
                }
            }

            @Override
            protected void done() {
                try {
                    List<ActivityReview> reviews = get();
                    updateTable(reviews);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(ActivityReviewListFrame.this, 
                        "加载回顾数据失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void updateTable(List<ActivityReview> reviews) {
        tableModel.setRowCount(0);
        
        if (reviews.isEmpty()) {
            String emptyMessage = activityId == -1 ? "暂无任何活动回顾" : "当前活动还没有任何回顾";
            // 使用空值而不是空字符串，避免类型转换问题
            Object[] emptyRow = activityId == -1 ? 
                new Object[]{null, "暂无数据", null, emptyMessage, null} :
                new Object[]{null, "暂无数据", emptyMessage, null, null};
            tableModel.addRow(emptyRow);
        } else {
            for (ActivityReview review : reviews) {
                String content = review.getContent();
                String preview = content != null && content.length() > 50 ? content.substring(0, 50) + "..." : content;

                if (activityId == -1) {
                    Object[] row = {
                        review.getReviewId(),
                        review.getUsername() != null ? review.getUsername() : "用户" + review.getPublisherId(),
                        review.getActivityName() != null ? review.getActivityName() : "活动" + review.getActivityId(),
                        preview != null ? preview : "",
                        review.getCreateTime() != null ? review.getCreateTime().toString() : ""
                    };
                    tableModel.addRow(row);
                } else {
                    Object[] row = {
                        review.getReviewId(),
                        review.getUsername() != null ? review.getUsername() : "用户" + review.getPublisherId(),
                        preview != null ? preview : "",
                        review.getCreateTime() != null ? review.getCreateTime().toString() : "",
                        "双击查看详情"
                    };
                    tableModel.addRow(row);
                }
            }
        }
    }

    private void uploadReview() {
        if (activityId == -1) {
            JOptionPane.showMessageDialog(this, "请先选择具体活动后再上传回顾", "提示", JOptionPane.INFORMATION_MESSAGE);
        } else {
            new ActivityReviewUploadFrame(currentUser, activityId).setVisible(true);
            // 延迟刷新
            Timer timer = new Timer(1000, e -> loadReviews());
            timer.setRepeats(false);
            timer.start();
        }
    }

    private void viewReviewDetail(int row) {
        int reviewId = (int) tableModel.getValueAt(row, 0);
        ActivityReview review = reviewService.getReviewById(reviewId);
        
        if (review != null) {
            new ReviewDetailDialog(review, currentUser).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "回顾信息加载失败！", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editReview(int row) {
        System.out.println("开始编辑操作，行号: " + row);
        
        // 检查行是否有效
        if (row < 0 || row >= tableModel.getRowCount()) {
            JOptionPane.showMessageDialog(this, "请选择有效的回顾记录", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // 检查是否是空数据行
        Object firstCellValue = tableModel.getValueAt(row, 0);
        if (firstCellValue == null || firstCellValue.toString().trim().isEmpty() || 
            "暂无数据".equals(firstCellValue.toString().trim())) {
            JOptionPane.showMessageDialog(this, "请选择有效的回顾记录", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // 获取回顾ID，确保类型正确
        Object reviewIdObj = tableModel.getValueAt(row, 0);
        if (reviewIdObj == null || reviewIdObj.toString().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "无法获取回顾ID", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int reviewId;
        try {
            reviewId = Integer.parseInt(reviewIdObj.toString());
            System.out.println("获取到回顾ID: " + reviewId);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "回顾ID格式错误: " + reviewIdObj, "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        ActivityReview review = reviewService.getReviewById(reviewId);

        if (review != null) {
            System.out.println("成功加载回顾信息: " + review.getReviewId());
            
            // 检查编辑权限
            boolean hasPermission = checkEditPermission(row);
            System.out.println("编辑权限检查结果: " + hasPermission);
            
            if (!hasPermission) {
                JOptionPane.showMessageDialog(this, 
                    "您没有权限编辑此回顾！\n只能编辑自己发布的回顾。", 
                    "权限不足", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 调试信息
            System.out.println("准备打开编辑窗口 - 回顾ID: " + reviewId + 
                ", 发布者ID: " + review.getPublisherId() + 
                ", 当前用户ID: " + currentUser.getUserid());
            
            try {
                ActivityReviewEditFrame editFrame = new ActivityReviewEditFrame(review, currentUser);
                editFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                editFrame.setVisible(true);
                System.out.println("编辑窗口已打开");
                
                // 添加窗口关闭监听器来刷新数据
                editFrame.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosed(java.awt.event.WindowEvent e) {
                        // 延迟刷新，确保编辑窗口完全关闭
                        Timer timer = new Timer(1000, evt -> {
                            System.out.println("刷新回顾列表");
                            loadReviews();
                        });
                        timer.setRepeats(false);
                        timer.start();
                    }
                });
            } catch (Exception e) {
                System.err.println("打开编辑窗口时出错: " + e.getMessage());
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, 
                    "打开编辑窗口失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            System.err.println("回顾信息加载失败，回顾ID: " + reviewId);
            JOptionPane.showMessageDialog(this, "回顾信息加载失败！回顾ID: " + reviewId, "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean checkEditPermission(int row) {
        System.out.println("检查编辑权限，行号: " + row);
        
        if (row < 0 || row >= tableModel.getRowCount()) {
            System.out.println("行号无效");
            return false;
        }
        
        Object reviewIdObj = tableModel.getValueAt(row, 0);
        if (reviewIdObj == null || reviewIdObj.toString().trim().isEmpty() || 
            "暂无数据".equals(reviewIdObj.toString().trim())) {
            System.out.println("回顾ID为空或无效");
            return false;
        }
        
        int reviewId;
        try {
            reviewId = Integer.parseInt(reviewIdObj.toString());
            System.out.println("权限检查 - 回顾ID: " + reviewId);
        } catch (NumberFormatException e) {
            System.out.println("回顾ID格式错误: " + reviewIdObj);
            return false;
        }
        
        ActivityReview review = reviewService.getReviewById(reviewId);
        
        if (review == null) {
            System.out.println("回顾不存在，ID: " + reviewId);
            return false;
        }
        
        // 管理员可以编辑所有回顾
        if ("管理员".equals(currentUser.getUsertype())) {
            System.out.println("管理员权限，允许编辑");
            return true;
        }
        
        // 发布者只能编辑自己的回顾
        if (review.getPublisherId() == currentUser.getUserid()) {
            System.out.println("发布者权限，允许编辑");
            return true;
        }
        
        System.out.println("权限不足 - 回顾发布者ID: " + review.getPublisherId() + 
            ", 当前用户ID: " + currentUser.getUserid() + 
            ", 当前用户类型: " + currentUser.getUsertype());
        return false;
    }

    private void deleteReview(int row) {
        int reviewId = (int) tableModel.getValueAt(row, 0);
        String publisherName = (String) tableModel.getValueAt(row, 1);

        // 检查删除权限
        if (!checkEditPermission(row)) {
            JOptionPane.showMessageDialog(this, 
                "您没有权限删除此回顾！\n只能删除自己发布的回顾。", 
                "权限不足", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(this,
                "确定要删除由 '" + publisherName + "' 发布的回顾吗？\n此操作不可恢复！",
                "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            if (reviewService.deleteReview(reviewId)) {
                JOptionPane.showMessageDialog(this, "删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadReviews();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}