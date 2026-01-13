package view;
// 社团活动统计主界面
import entity.User;
import util.DBUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ClubActivityStatsFrame extends JFrame {
    private User clubUser;
    
    // 统计卡片组件
    private JLabel totalActivitiesLabel;
    private JLabel publishedActivitiesLabel;
    private JLabel pendingActivitiesLabel;
    private JLabel rejectedActivitiesLabel;
    private JLabel totalParticipantsLabel;
    private JLabel avgParticipantsLabel;
    
    // 表格组件
    private JTable activityTable;
    private DefaultTableModel tableModel;
    
    public ClubActivityStatsFrame(User clubUser) {
        this.clubUser = clubUser;
        
        initializeUI();
        loadStatistics();
        loadActivityData();
    }
    
    private void initializeUI() {
        setTitle("社团活动统计 - " + clubUser.getUsername());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        
        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(Color.WHITE);
        
        // 标题
        JLabel titleLabel = new JLabel("社团活动统计", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setForeground(new Color(51, 51, 51));
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        // 统计卡片面板
        JPanel statsPanel = createStatsPanel();
        
        // 活动列表面板
        JPanel tablePanel = createTablePanel();
        
        // 刷新按钮
        JButton refreshBtn = new JButton("刷新数据");
        refreshBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        refreshBtn.setBackground(new Color(0, 123, 255));
        refreshBtn.setForeground(Color.black);
        refreshBtn.setFocusPainted(false);
        refreshBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadStatistics();
                loadActivityData();
            }
        });
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(refreshBtn);
        
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(statsPanel, BorderLayout.CENTER);
        mainPanel.add(tablePanel, BorderLayout.SOUTH);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        // 创建统计卡片
        statsPanel.add(createStatCard("总活动数", "0", new Color(0, 123, 255), totalActivitiesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("已发布", "0", new Color(40, 167, 69), publishedActivitiesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("待审核", "0", new Color(255, 193, 7), pendingActivitiesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("已驳回", "0", new Color(220, 53, 69), rejectedActivitiesLabel = new JLabel("0")));
        statsPanel.add(createStatCard("总参与人数", "0", new Color(111, 66, 193), totalParticipantsLabel = new JLabel("0")));
        statsPanel.add(createStatCard("平均参与", "0", new Color(255, 153, 0), avgParticipantsLabel = new JLabel("0")));
        
        return statsPanel;
    }
    
    private JPanel createStatCard(String title, String value, Color color, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(240, 240, 240), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        // 标题
        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        titleLabel.setForeground(new Color(102, 102, 102));
        
        // 数值
        valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(JLabel.CENTER);
        
        // 颜色指示器
        JPanel colorIndicator = new JPanel();
        colorIndicator.setBackground(color);
        colorIndicator.setPreferredSize(new Dimension(5, 5));
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(colorIndicator, BorderLayout.SOUTH);
        
        return card;
    }
    
    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder("活动列表"));
        
        // 表格模型
        String[] columnNames = {"活动名称", "状态", "发布时间", "参与人数", "签到人数", "签到率"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        activityTable = new JTable(tableModel);
        activityTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        activityTable.setRowHeight(30);
        activityTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        
        JScrollPane scrollPane = new JScrollPane(activityTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        return tablePanel;
    }
    
    private void loadStatistics() {
        try {
            Connection conn = DBUtil.getConnection();
            
            // 总活动数
            String totalSql = "SELECT COUNT(*) FROM activity WHERE publisher_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(totalSql);
            pstmt.setInt(1, clubUser.getUserid());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                totalActivitiesLabel.setText(String.valueOf(rs.getInt(1)));
            }
            
            // 已发布活动数
            String publishedSql = "SELECT COUNT(*) FROM activity WHERE publisher_id = ? AND status = '已发布'";
            pstmt = conn.prepareStatement(publishedSql);
            pstmt.setInt(1, clubUser.getUserid());
            rs = pstmt.executeQuery();
            if (rs.next()) {
                publishedActivitiesLabel.setText(String.valueOf(rs.getInt(1)));
            }
            
            // 待审核活动数
            String pendingSql = "SELECT COUNT(*) FROM activity WHERE publisher_id = ? AND status = '待审核'";
            pstmt = conn.prepareStatement(pendingSql);
            pstmt.setInt(1, clubUser.getUserid());
            rs = pstmt.executeQuery();
            if (rs.next()) {
                pendingActivitiesLabel.setText(String.valueOf(rs.getInt(1)));
            }
            
            // 已驳回活动数
            String rejectedSql = "SELECT COUNT(*) FROM activity WHERE publisher_id = ? AND status = '已驳回'";
            pstmt = conn.prepareStatement(rejectedSql);
            pstmt.setInt(1, clubUser.getUserid());
            rs = pstmt.executeQuery();
            if (rs.next()) {
                rejectedActivitiesLabel.setText(String.valueOf(rs.getInt(1)));
            }
            
            // 总参与人数
            String participantsSql = "SELECT COUNT(DISTINCT a.user_id) FROM apply a " +
                                   "JOIN activity act ON a.activity_id = act.activity_id " +  // 修改这里
                                   "WHERE act.publisher_id = ? AND a.audit_status = '通过'";  // 修改这里
            pstmt = conn.prepareStatement(participantsSql);
            pstmt.setInt(1, clubUser.getUserid());
            rs = pstmt.executeQuery();
            if (rs.next()) {
                totalParticipantsLabel.setText(String.valueOf(rs.getInt(1)));
            }
            
            // 平均参与人数
            String avgSql = "SELECT AVG(participant_count) FROM (" +
                          "SELECT act.activity_id, COUNT(DISTINCT a.user_id) as participant_count " +  // 修改这里
                          "FROM activity act " +
                          "LEFT JOIN apply a ON act.activity_id = a.activity_id AND a.audit_status = '通过' " +  // 修改这里
                          "WHERE act.publisher_id = ? AND act.status = '已发布' " +
                          "GROUP BY act.activity_id) as stats";  // 修改这里
            pstmt = conn.prepareStatement(avgSql);
            pstmt.setInt(1, clubUser.getUserid());
            rs = pstmt.executeQuery();
            if (rs.next()) {
                double avg = rs.getDouble(1);
                avgParticipantsLabel.setText(String.format("%.1f", avg));
            }
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载统计数据失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadActivityData() {
        try {
            tableModel.setRowCount(0);
            
            Connection conn = DBUtil.getConnection();
            String sql = "SELECT a.activity_name, a.status, a.create_time, " +  // 修改这里
                       "COUNT(DISTINCT ap.user_id) as participants, " +
                       "COUNT(DISTINCT s.user_id) as signed, " +
                       "CASE WHEN COUNT(DISTINCT ap.user_id) > 0 THEN " +
                       "ROUND(COUNT(DISTINCT s.user_id) * 100.0 / COUNT(DISTINCT ap.user_id), 1) ELSE 0 END as sign_rate " +
                       "FROM activity a " +
                       "LEFT JOIN apply ap ON a.activity_id = ap.activity_id AND ap.audit_status = '通过' " +  // 修改这里
                       "LEFT JOIN sign_in s ON a.activity_id = s.activity_id " +  // 修改这里
                       "WHERE a.publisher_id = ? " +
                       "GROUP BY a.activity_id, a.activity_name, a.status, a.create_time " +  // 修改这里
                       "ORDER BY a.create_time DESC";
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clubUser.getUserid());
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getString("activity_name"),  // 修改这里
                    rs.getString("status"),
                    rs.getTimestamp("create_time").toString().substring(0, 16),
                    rs.getInt("participants"),
                    rs.getInt("signed"),
                    rs.getDouble("sign_rate") + "%"
                };
                tableModel.addRow(row);
            }
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载活动数据失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}