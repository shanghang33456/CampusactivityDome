// 替换整个UserStatsFrame类，修复组件访问问题

package view;

import entity.User;
import service.UserService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class UserStatsFrame extends JFrame {
    private User currentUser;
    private UserService userService = new UserService();
    private Map<String, Object> currentStats; // 保存当前统计数据

    // 界面组件 - 使用自定义的统计卡片类
    private StatsCard totalUsersCard;
    private StatsCard adminCountCard;
    private StatsCard clubCountCard;
    private StatsCard studentCountCard;
    private StatsCard activeCountCard;
    private StatsCard disabledCountCard;
    private StatsCard todayRegCard;
    private StatsCard monthRegCard;
    private JTable statsTable;
    private DefaultTableModel tableModel;

    public UserStatsFrame(User currentUser) {
        this.currentUser = currentUser;
        initializeUI();
        loadStatsData();
    }

    private void initializeUI() {
        setTitle("用户统计 - " + currentUser.getUsername());
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(240, 245, 250));

        // 顶部标题面板
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // 统计卡片面板
        JPanel statsCardPanel = createStatsCardPanel();
        mainPanel.add(statsCardPanel, BorderLayout.CENTER);

        // 详细统计表格
        JPanel tablePanel = createTablePanel();
        mainPanel.add(tablePanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(240, 245, 250));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // 左侧标题
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(new Color(240, 245, 250));

        JLabel titleLabel = new JLabel("用户统计分析", JLabel.LEFT);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 120, 215));
        titlePanel.add(titleLabel);

        // 右侧按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(240, 245, 250));

        JButton refreshBtn = createStyledButton("刷新数据", new Color(40, 167, 69), 100, 35);
        JButton exportBtn = createStyledButton("导出报表", new Color(111, 66, 193), 100, 35);
        JButton closeBtn = createStyledButton("关闭", new Color(108, 117, 125), 80, 35);

        refreshBtn.addActionListener(e -> loadStatsData());
        exportBtn.addActionListener(e -> exportReport());
        closeBtn.addActionListener(e -> dispose());

        buttonPanel.add(refreshBtn);
        buttonPanel.add(exportBtn);
        buttonPanel.add(closeBtn);

        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(buttonPanel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createStatsCardPanel() {
        JPanel cardPanel = new JPanel(new GridLayout(2, 4, 15, 15));
        cardPanel.setBackground(new Color(240, 245, 250));
        cardPanel.setBorder(BorderFactory.createTitledBorder("关键指标"));

        // 创建统计卡片
        totalUsersCard = new StatsCard("总用户数", "0", new Color(0, 123, 255), "人");
        adminCountCard = new StatsCard("管理员", "0", new Color(40, 167, 69), "人");
        clubCountCard = new StatsCard("社团用户", "0", new Color(255, 193, 7), "人");
        studentCountCard = new StatsCard("普通用户", "0", new Color(111, 66, 193), "人");
        activeCountCard = new StatsCard("正常用户", "0", new Color(40, 167, 69), "人");
        disabledCountCard = new StatsCard("禁用用户", "0", new Color(220, 53, 69), "人");
        todayRegCard = new StatsCard("今日注册", "0", new Color(23, 162, 184), "人");
        monthRegCard = new StatsCard("本月注册", "0", new Color(253, 126, 20), "人");

        cardPanel.add(totalUsersCard);
        cardPanel.add(adminCountCard);
        cardPanel.add(clubCountCard);
        cardPanel.add(studentCountCard);
        cardPanel.add(activeCountCard);
        cardPanel.add(disabledCountCard);
        cardPanel.add(todayRegCard);
        cardPanel.add(monthRegCard);

        return cardPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(new Color(240, 245, 250));
        tablePanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // 创建表格模型
        String[] columns = {"统计项目", "数量", "占比", "说明"};
        tableModel = new DefaultTableModel(columns, 0);

        statsTable = new JTable(tableModel);
        statsTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statsTable.setRowHeight(30);
        statsTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(statsTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("详细统计信息"));
        scrollPane.setPreferredSize(new Dimension(0, 200));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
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

    private void loadStatsData() {
        try {
            // 获取统计数据
            currentStats = userService.getUserStatistics();
            
            // 更新统计卡片
            totalUsersCard.setValue(String.valueOf(currentStats.get("totalUsers")));
            adminCountCard.setValue(String.valueOf(currentStats.get("adminCount")));
            clubCountCard.setValue(String.valueOf(currentStats.get("clubCount")));
            studentCountCard.setValue(String.valueOf(currentStats.get("studentCount")));
            activeCountCard.setValue(String.valueOf(currentStats.get("activeCount")));
            disabledCountCard.setValue(String.valueOf(currentStats.get("disabledCount")));
            todayRegCard.setValue(String.valueOf(currentStats.get("todayRegCount")));
            monthRegCard.setValue(String.valueOf(currentStats.get("monthRegCount")));

            // 更新详细统计表格
            updateStatsTable(currentStats);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载统计数据失败：" + e.getMessage(), 
                    "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStatsTable(Map<String, Object> stats) {
        tableModel.setRowCount(0);
        
        int totalUsers = (int) stats.get("totalUsers");
        
        // 添加统计行
        addTableRow("总用户数", String.valueOf(totalUsers), "100%", "系统所有注册用户");
        addTableRow("管理员用户", String.valueOf(stats.get("adminCount")), 
                calculatePercentage((int)stats.get("adminCount"), totalUsers), "具有管理权限的用户");
        addTableRow("社团用户", String.valueOf(stats.get("clubCount")), 
                calculatePercentage((int)stats.get("clubCount"), totalUsers), "社团组织用户");
        addTableRow("普通用户", String.valueOf(stats.get("studentCount")), 
                calculatePercentage((int)stats.get("studentCount"), totalUsers), "学生普通用户");
        addTableRow("正常状态用户", String.valueOf(stats.get("activeCount")), 
                calculatePercentage((int)stats.get("activeCount"), totalUsers), "可正常使用的用户");
        addTableRow("禁用状态用户", String.valueOf(stats.get("disabledCount")), 
                calculatePercentage((int)stats.get("disabledCount"), totalUsers), "被禁用的用户");
        addTableRow("今日注册用户", String.valueOf(stats.get("todayRegCount")), 
                calculatePercentage((int)stats.get("todayRegCount"), totalUsers), "今天注册的用户");
        addTableRow("本月注册用户", String.valueOf(stats.get("monthRegCount")), 
                calculatePercentage((int)stats.get("monthRegCount"), totalUsers), "本月注册的用户");
        addTableRow("最近登录用户", String.valueOf(stats.get("recentLoginCount")), 
                calculatePercentage((int)stats.get("recentLoginCount"), totalUsers), "最近7天登录过的用户");
    }

    private void addTableRow(String item, String count, String percentage, String description) {
        tableModel.addRow(new Object[]{item, count, percentage, description});
    }

    private String calculatePercentage(int part, int total) {
        if (total == 0) return "0%";
        double percentage = (part * 100.0) / total;
        return String.format("%.1f%%", percentage);
    }

    private void exportReport() {
        if (currentStats == null) {
            JOptionPane.showMessageDialog(this, "请先加载统计数据", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 创建导出选项对话框
        String[] options = {"导出为CSV文件", "导出为Excel文件", "取消"};
        int choice = JOptionPane.showOptionDialog(this,
                "请选择导出格式：",
                "导出报表",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);

        switch (choice) {
            case 0:
                exportToCSV();
                break;
            case 1:
                exportToExcel();
                break;
            default:
                // 取消操作
                break;
        }
    }

    private void exportToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("保存CSV文件");
        
        // 设置默认文件名
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
        String defaultFileName = "用户统计报表_" + sdf.format(new Date()) + ".csv";
        fileChooser.setSelectedFile(new File(defaultFileName));
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".csv")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".csv");
            }
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(fileToSave, false))) {
                // 写入文件头部信息
                writer.println("用户统计报表");
                writer.println("生成时间：" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                writer.println("生成用户：" + currentUser.getUsername());
                writer.println();
                
                // 写入关键指标数据
                writer.println("关键指标统计");
                writer.println("统计项目,数量,单位");
                writer.println("总用户数," + currentStats.get("totalUsers") + ",人");
                writer.println("管理员," + currentStats.get("adminCount") + ",人");
                writer.println("社团用户," + currentStats.get("clubCount") + ",人");
                writer.println("普通用户," + currentStats.get("studentCount") + ",人");
                writer.println("正常状态用户," + currentStats.get("activeCount") + ",人");
                writer.println("禁用状态用户," + currentStats.get("disabledCount") + ",人");
                writer.println("今日注册," + currentStats.get("todayRegCount") + ",人");
                writer.println("本月注册," + currentStats.get("monthRegCount") + ",人");
                writer.println();
                
                // 写入详细统计表格数据
                writer.println("详细统计信息");
                writer.println("统计项目,数量,占比,说明");
                
                int totalUsers = (int) currentStats.get("totalUsers");
                writeCSVRow(writer, "总用户数", String.valueOf(totalUsers), "100%", "系统所有注册用户");
                writeCSVRow(writer, "管理员用户", String.valueOf(currentStats.get("adminCount")), 
                        calculatePercentage((int)currentStats.get("adminCount"), totalUsers), "具有管理权限的用户");
                writeCSVRow(writer, "社团用户", String.valueOf(currentStats.get("clubCount")), 
                        calculatePercentage((int)currentStats.get("clubCount"), totalUsers), "社团组织用户");
                writeCSVRow(writer, "普通用户", String.valueOf(currentStats.get("studentCount")), 
                        calculatePercentage((int)currentStats.get("studentCount"), totalUsers), "学生普通用户");
                writeCSVRow(writer, "正常状态用户", String.valueOf(currentStats.get("activeCount")), 
                        calculatePercentage((int)currentStats.get("activeCount"), totalUsers), "可正常使用的用户");
                writeCSVRow(writer, "禁用状态用户", String.valueOf(currentStats.get("disabledCount")), 
                        calculatePercentage((int)currentStats.get("disabledCount"), totalUsers), "被禁用的用户");
                writeCSVRow(writer, "今日注册用户", String.valueOf(currentStats.get("todayRegCount")), 
                        calculatePercentage((int)currentStats.get("todayRegCount"), totalUsers), "今天注册的用户");
                writeCSVRow(writer, "本月注册用户", String.valueOf(currentStats.get("monthRegCount")), 
                        calculatePercentage((int)currentStats.get("monthRegCount"), totalUsers), "本月注册的用户");
                writeCSVRow(writer, "最近登录用户", String.valueOf(currentStats.get("recentLoginCount")), 
                        calculatePercentage((int)currentStats.get("recentLoginCount"), totalUsers), "最近7天登录过的用户");
                
                writer.flush();
                JOptionPane.showMessageDialog(this, "CSV文件导出成功！\n文件路径：" + fileToSave.getAbsolutePath(), 
                        "导出成功", JOptionPane.INFORMATION_MESSAGE);
                
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "导出CSV文件失败：" + e.getMessage(), 
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void writeCSVRow(PrintWriter writer, String item, String count, String percentage, String description) {
        // 处理CSV中的特殊字符（逗号和引号）
        item = escapeCSV(item);
        count = escapeCSV(count);
        percentage = escapeCSV(percentage);
        description = escapeCSV(description);
        writer.println(item + "," + count + "," + percentage + "," + description);
    }

    private String escapeCSV(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            value = value.replace("\"", "\"\"");
            value = "\"" + value + "\"";
        }
        return value;
    }

    private void exportToExcel() {
        // 由于没有Excel库，我们使用HTML格式模拟Excel
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("保存Excel文件");
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
        String defaultFileName = "用户统计报表_" + sdf.format(new Date()) + ".html";
        fileChooser.setSelectedFile(new File(defaultFileName));
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".html")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".html");
            }
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(fileToSave, false))) {
                // 生成HTML格式的报表
                writer.println("<!DOCTYPE html>");
                writer.println("<html>");
                writer.println("<head>");
                writer.println("<meta charset=\"UTF-8\">");
                writer.println("<title>用户统计报表</title>");
                writer.println("<style>");
                writer.println("body { font-family: 'Microsoft YaHei', Arial, sans-serif; margin: 20px; }");
                writer.println("h1 { color: #007bff; text-align: center; }");
                writer.println("h2 { color: #495057; border-bottom: 2px solid #007bff; padding-bottom: 5px; }");
                writer.println("table { width: 100%; border-collapse: collapse; margin: 15px 0; }");
                writer.println("th, td { border: 1px solid #dee2e6; padding: 8px; text-align: left; }");
                writer.println("th { background-color: #007bff; color: white; }");
                writer.println("tr:nth-child(even) { background-color: #f8f9fa; }");
                writer.println(".summary { background-color: #e9ecef; padding: 10px; margin: 10px 0; }");
                writer.println("</style>");
                writer.println("</head>");
                writer.println("<body>");
                
                // 报表标题和基本信息
                writer.println("<h1>用户统计报表</h1>");
                writer.println("<div class=\"summary\">");
                writer.println("<p><strong>生成时间：</strong>" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "</p>");
                writer.println("<p><strong>生成用户：</strong>" + currentUser.getUsername() + "</p>");
                writer.println("</div>");
                
                // 关键指标统计
                writer.println("<h2>关键指标统计</h2>");
                writer.println("<table>");
                writer.println("<tr><th>统计项目</th><th>数量</th><th>单位</th></tr>");
                writeHTMLRow(writer, "总用户数", String.valueOf(currentStats.get("totalUsers")), "人");
                writeHTMLRow(writer, "管理员", String.valueOf(currentStats.get("adminCount")), "人");
                writeHTMLRow(writer, "社团用户", String.valueOf(currentStats.get("clubCount")), "人");
                writeHTMLRow(writer, "普通用户", String.valueOf(currentStats.get("studentCount")), "人");
                writeHTMLRow(writer, "正常状态用户", String.valueOf(currentStats.get("activeCount")), "人");
                writeHTMLRow(writer, "禁用状态用户", String.valueOf(currentStats.get("disabledCount")), "人");
                writeHTMLRow(writer, "今日注册", String.valueOf(currentStats.get("todayRegCount")), "人");
                writeHTMLRow(writer, "本月注册", String.valueOf(currentStats.get("monthRegCount")), "人");
                writer.println("</table>");
                
                // 详细统计信息
                writer.println("<h2>详细统计信息</h2>");
                writer.println("<table>");
                writer.println("<tr><th>统计项目</th><th>数量</th><th>占比</th><th>说明</th></tr>");
                
                int totalUsers = (int) currentStats.get("totalUsers");
                writeHTMLDetailRow(writer, "总用户数", String.valueOf(totalUsers), "100%", "系统所有注册用户");
                writeHTMLDetailRow(writer, "管理员用户", String.valueOf(currentStats.get("adminCount")), 
                        calculatePercentage((int)currentStats.get("adminCount"), totalUsers), "具有管理权限的用户");
                writeHTMLDetailRow(writer, "社团用户", String.valueOf(currentStats.get("clubCount")), 
                        calculatePercentage((int)currentStats.get("clubCount"), totalUsers), "社团组织用户");
                writeHTMLDetailRow(writer, "普通用户", String.valueOf(currentStats.get("studentCount")), 
                        calculatePercentage((int)currentStats.get("studentCount"), totalUsers), "学生普通用户");
                writeHTMLDetailRow(writer, "正常状态用户", String.valueOf(currentStats.get("activeCount")), 
                        calculatePercentage((int)currentStats.get("activeCount"), totalUsers), "可正常使用的用户");
                writeHTMLDetailRow(writer, "禁用状态用户", String.valueOf(currentStats.get("disabledCount")), 
                        calculatePercentage((int)currentStats.get("disabledCount"), totalUsers), "被禁用的用户");
                writeHTMLDetailRow(writer, "今日注册用户", String.valueOf(currentStats.get("todayRegCount")), 
                        calculatePercentage((int)currentStats.get("todayRegCount"), totalUsers), "今天注册的用户");
                writeHTMLDetailRow(writer, "本月注册用户", String.valueOf(currentStats.get("monthRegCount")), 
                        calculatePercentage((int)currentStats.get("monthRegCount"), totalUsers), "本月注册的用户");
                writeHTMLDetailRow(writer, "最近登录用户", String.valueOf(currentStats.get("recentLoginCount")), 
                        calculatePercentage((int)currentStats.get("recentLoginCount"), totalUsers), "最近7天登录过的用户");
                writer.println("</table>");
                
                writer.println("</body>");
                writer.println("</html>");
                
                writer.flush();
                JOptionPane.showMessageDialog(this, "Excel文件（HTML格式）导出成功！\n文件路径：" + fileToSave.getAbsolutePath() + 
                        "\n\n注意：这是一个HTML格式的文件，可以用Excel打开查看。", 
                        "导出成功", JOptionPane.INFORMATION_MESSAGE);
                
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "导出Excel文件失败：" + e.getMessage(), 
                        "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void writeHTMLRow(PrintWriter writer, String item, String count, String unit) {
        writer.println("<tr><td>" + escapeHTML(item) + "</td><td>" + escapeHTML(count) + "</td><td>" + escapeHTML(unit) + "</td></tr>");
    }

    private void writeHTMLDetailRow(PrintWriter writer, String item, String count, String percentage, String description) {
        writer.println("<tr><td>" + escapeHTML(item) + "</td><td>" + escapeHTML(count) + "</td><td>" + 
                escapeHTML(percentage) + "</td><td>" + escapeHTML(description) + "</td></tr>");
    }

    private String escapeHTML(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&#39;");
    }

    // 自定义统计卡片类
    private class StatsCard extends JPanel {
        private JLabel valueLabel;
        private String unit;

        public StatsCard(String title, String initialValue, Color color, String unit) {
            this.unit = unit;
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color, 2),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
            ));

            JLabel titleLabel = new JLabel(title, JLabel.CENTER);
            titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
            titleLabel.setForeground(Color.DARK_GRAY);

            valueLabel = new JLabel(initialValue + " " + unit, JLabel.CENTER);
            valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
            valueLabel.setForeground(color);

            add(titleLabel, BorderLayout.NORTH);
            add(valueLabel, BorderLayout.CENTER);
        }

        public void setValue(String value) {
            valueLabel.setText(value + " " + unit);
        }
    }


}