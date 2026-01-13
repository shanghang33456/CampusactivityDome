package util;

import java.sql.*;

public class DBUtil {
    private static final String URL = "jdbc:mysql://localhost:3306/campus_activity_db";
    private static final String USER = "root";
    private static final String PASSWORD = "x5";
    
    // 加载驱动 - 使用正确的MySQL 5.x驱动
    static {
        try {
            Class.forName("com.mysql.jdbc.Driver");
            System.out.println("MySQL 5.x驱动加载成功！");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL驱动加载失败！请检查mysql-connector-java-5.1.7-bin.jar是否在类路径中。");
            e.printStackTrace();
        }
    }
    
    //连接驱动
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
    
    //关闭资源
    public static void close(Connection conn, Statement pstmt, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    //测试连接状态
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("MySQL 5.0连接成功！");
        } catch (SQLException e) {
            System.err.println("连接失败：" + e.getMessage());
        }
    }
}