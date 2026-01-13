package dao;

import entity.User;
import util.DBUtil;
import javax.swing.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class UserDao {

    /**
     * 添加用户
     */
    public boolean addUser(User user) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO user (username, password, usertype, clubname, contact, status, create_time) " +
                    "VALUES (?, ?, ?, ?, ?, ?, NOW())";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getUsertype());
            pstmt.setString(4, user.getClubname());
            pstmt.setString(5, user.getContact());
            pstmt.setString(6, user.getStatus());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "添加用户失败：" + e.getMessage(), "数据库错误", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 根据ID获取用户
     */
    public User getUserById(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        User user = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM user WHERE userid = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                user = new User();
                setUserFromResultSet(rs, user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return user;
    }

    /**
     * 根据用户名获取用户
     */
    public User getUserByUsername(String username) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        User user = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM user WHERE username = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                user = new User();
                setUserFromResultSet(rs, user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return user;
    }

/**
     * 更新用户信息
     */
    public boolean updateUser(User user) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE user SET username = ?, usertype = ?, clubname = ?, contact = ?, " +
                    "status = ? WHERE userid = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getUsertype());
            pstmt.setString(3, user.getClubname());
            pstmt.setString(4, user.getContact());
            pstmt.setString(5, user.getStatus());
            pstmt.setInt(6, user.getUserid());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "更新用户失败：" + e.getMessage(), "数据库错误", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 删除用户
     */
    public boolean deleteUser(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM user WHERE userid = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "删除用户失败：" + e.getMessage(), "数据库错误", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 获取所有用户
     */
    public List<User> getAllUsers() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<User> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM user ORDER BY create_time DESC";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                User user = new  User();
                setUserFromResultSet(rs, user);
                list.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 搜索用户
     */
    public List<User> searchUsers(String keyword, String userType, String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<User> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            StringBuilder sql = new StringBuilder("SELECT * FROM user WHERE 1=1");

            if (keyword != null && !keyword.trim().isEmpty()) {
                sql.append(" AND (username LIKE ? OR clubname LIKE ? OR contact LIKE ?)");
            }
            if (userType != null && !userType.trim().isEmpty() && !userType.equals("全部")) {
                sql.append(" AND usertype = ?");
            }
            if (status != null && !status.trim().isEmpty() && !status.equals("全部")) {
                sql.append(" AND status = ?");
            }
            sql.append(" ORDER BY create_time DESC");

            pstmt = conn.prepareStatement(sql.toString());
            int paramIndex = 1;

            if (keyword != null && !keyword.trim().isEmpty()) {
                pstmt.setString(paramIndex++, "%" + keyword + "%");
                pstmt.setString(paramIndex++, "%" + keyword + "%");
                pstmt.setString(paramIndex++, "%" + keyword + "%");
            }
            if (userType != null && !userType.trim().isEmpty() && !userType.equals("全部")) {
                pstmt.setString(paramIndex++, userType);
            }
            if (status != null && !status.trim().isEmpty() && !status.equals("全部")) {
                pstmt.setString(paramIndex++, status);
            }

            rs = pstmt.executeQuery();
            while (rs.next()) {
                User user = new User();
                setUserFromResultSet(rs, user);
                list.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 更新用户状态
     */
    public boolean updateUserStatus(int userId, String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE user SET status = ? WHERE userid = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            pstmt.setInt(2, userId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 批量更新用户状态
     */
    public boolean batchUpdateUserStatus(int[] userIds, String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE user SET status = ? WHERE userid = ?";
            pstmt = conn.prepareStatement(sql);

            for (int userId : userIds) {
                pstmt.setString(1, status);
                pstmt.setInt(2, userId);
                pstmt.addBatch();
}

            int[] results = pstmt.executeBatch();
            for (int result : results) {
                if (result <= 0) {
                    return false;
                }
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 重置密码
     */
    public boolean resetPassword(int userId, String newPassword) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE user SET password = ? WHERE userid = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, newPassword);
            pstmt.setInt(2, userId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 批量重置密码
     */
    public boolean batchResetPassword(int[] userIds, String newPassword) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE user SET password = ? WHERE userid = ?";
            pstmt = conn.prepareStatement(sql);

            for (int userId : userIds) {
                pstmt.setString(1, newPassword);
                pstmt.setInt(2, userId);
                pstmt.addBatch();
            }

            int[] results = pstmt.executeBatch();
            for (int result : results) {
                if (result <= 0) {
                    return false;
                }
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }
    /**
     * 更新最后登录时间和登录次数
     */
    public boolean updateLastLogin(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();

            return true; // 暂时返回true表示成功
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 修改密码
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            // 先验证旧密码
            String sql = "SELECT COUNT(*) FROM user WHERE userid = ? AND password = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setString(2, oldPassword);
            rs = pstmt.executeQuery();

            if (rs.next() && rs.getInt(1) > 0) {
                // 旧密码正确，更新密码
                pstmt.close();
                sql = "UPDATE user SET password = ? WHERE userid = ?";
                pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, newPassword);
                pstmt.setInt(2, userId);
                return pstmt.executeUpdate() > 0;
            } else {
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }

    // 在UserDao类中添加以下方法
    
    /**
     * 获取用户统计信息
     */
    public Map<String, Object> getUserStatistics() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<String, Object> stats = new HashMap<>();
        
        try {
            conn = DBUtil.getConnection();
            
            // 总用户数
            String sql = "SELECT COUNT(*) as total FROM user";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                stats.put("totalUsers", rs.getInt("total"));
            }
            
            // 按用户类型统计
            sql = "SELECT usertype, COUNT(*) as count FROM user GROUP BY usertype";
            pstmt = conn.prepareStatement(sql);
rs = pstmt.executeQuery();
            while (rs.next()) {
                String userType = rs.getString("usertype");
                int count = rs.getInt("count");
                switch (userType) {
                    case "管理员":
                        stats.put("adminCount", count);
                        break;
                    case "社团":
                        stats.put("clubCount", count);
                        break;
                    case "普通用户":
                        stats.put("studentCount", count);
                        break;
                }
            }
            
            // 按状态统计
            sql = "SELECT status, COUNT(*) as count FROM user GROUP BY status";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                String status = rs.getString("status");
                int count = rs.getInt("count");
                if ("正常".equals(status)) {
                    stats.put("activeCount", count);
                } else if ("禁用".equals(status)) {
                    stats.put("disabledCount", count);
                }
            }
            
            // 今日注册数
            sql = "SELECT COUNT(*) as count FROM user WHERE DATE(create_time) = CURDATE()";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                stats.put("todayRegCount", rs.getInt("count"));
            }
            
            // 本月注册数
            sql = "SELECT COUNT(*) as count FROM user WHERE MONTH(create_time) = MONTH(CURDATE()) AND YEAR(create_time) = YEAR(CURDATE())";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                stats.put("monthRegCount", rs.getInt("count"));
            }
            
            // 最近登录用户数（7天内）
            sql = "SELECT COUNT(*) as count FROM user WHERE last_login >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                stats.put("recentLoginCount", rs.getInt("count"));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        // 确保所有键都有值
        stats.putIfAbsent("adminCount", 0);
        stats.putIfAbsent("clubCount", 0);
        stats.putIfAbsent("studentCount", 0);
        stats.putIfAbsent("activeCount", 0);
        stats.putIfAbsent("disabledCount", 0);
        stats.putIfAbsent("todayRegCount", 0);
        stats.putIfAbsent("monthRegCount", 0);
        stats.putIfAbsent("recentLoginCount", 0);
        
        return stats;
    }
    
    /**
     * 获取用户类型分布
     */
    public Map<String, Integer> getUserTypeDistribution() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<String, Integer> distribution = new HashMap<>();
        
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT usertype, COUNT(*) as count FROM user GROUP BY usertype";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                distribution.put(rs.getString("usertype"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        return distribution;
    }
    
    /**
     * 获取用户注册趋势（最近30天）
     */
    public Map<String, Integer> getRegistrationTrend() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<String, Integer> trend = new HashMap<>();
        
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT DATE(create_time) as reg_date, COUNT(*) as count " +
                        "FROM user " +
                        "WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +
                        "GROUP BY DATE(create_time) " +
                        "ORDER BY reg_date";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                trend.put(rs.getString("reg_date"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        return trend;
    }

    /**
     // 修复getUserStatusStatistics方法中的SQL错误
     */
    public Map<String, Integer> getUserStatusStatistics() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<String, Integer> statistics = new HashMap<>();
        try {
            conn = DBUtil.getConnection();
            // 修复：应该查询status字段而不是usertype
            String sql = "SELECT status, COUNT(*) as count FROM user GROUP BY status";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                // 修复：应该获取status字段而不是usertype
                statistics.put(rs.getString("status"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return statistics;
    }

    /**
     * 批量删除用户
     */
    public boolean batchDeleteUsers(int[] userIds) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM user WHERE userid = ?";
            pstmt = conn.prepareStatement(sql);

            for (int userId : userIds) {
                pstmt.setInt(1, userId);
                pstmt.addBatch();
            }

            int[] results = pstmt.executeBatch();
            for (int result : results) {
                if (result <= 0) {
                    return false;
                }
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 导出用户数据到Excel
     */
    public boolean exportUsersToExcel(String filePath) {
        // 这里实现导出逻辑，可以使用Apache POI库
        // 暂时返回true表示功能待实现
        JOptionPane.showMessageDialog(null, "导出功能待实现", "提示", JOptionPane.INFORMATION_MESSAGE);
        return true;
    }

    /**
     * 从ResultSet设置User对象
     */
    private void setUserFromResultSet(ResultSet rs, User user) throws SQLException {
        user.setUserid(rs.getInt("userid"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setUsertype(rs.getString("usertype"));
        user.setClubname(rs.getString("clubname"));
        user.setContact(rs.getString("contact"));
        user.setStatus(rs.getString("status"));
        user.setCreateTime(rs.getTimestamp("create_time"));
        user.setLastLogin(rs.getTimestamp("last_login"));
        user.setLoginCount(rs.getInt("login_count")); 
    }

    /**
     * 获取用户总数
     */
    public int getTotalUserCount() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM user";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 0;
    }

    /**
     * 获取今日新增用户数
     */
    public int getTodayUserCount() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM user WHERE DATE(create_time) = CURDATE()";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 0;
    }

    /**
     * 根据状态获取用户数量
     */
    public int getUserCountByStatus(String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) as count FROM user WHERE status = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        
        return 0;
    }

    /**
     * 获取最近登录的用户
     */
    public List<User> getRecentUsers(int limit) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<User> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM user ORDER BY create_time DESC LIMIT ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, limit);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                User user = new User();
                setUserFromResultSet(rs, user);
                list.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 检查用户名是否存在
     */
    public boolean isUsernameExists(String username) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM user WHERE username = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return false;
    }

    /**
     * 获取社团用户
     */
    public List<User> getClubUsers() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<User> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM user WHERE usertype = '社团' ORDER BY clubname ASC";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                User user = new User();
                setUserFromResultSet(rs, user);
                list.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }
    /**
     * 获取管理员用户
     */
    public List<User> getAdminUsers() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<User> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM user WHERE usertype = '管理员' ORDER BY create_time DESC";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                User user = new User();
                setUserFromResultSet(rs, user);
                list.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 获取普通用户
     */
    public List<User> getNormalUsers() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<User> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM user WHERE usertype = '普通用户' ORDER BY create_time DESC";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                User user = new User();
                setUserFromResultSet(rs, user);
                list.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 更新用户社团信息
     */
    public boolean updateUserClub(int userId, String clubname) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE user SET clubname = ? WHERE userid = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, clubname);
            pstmt.setInt(2, userId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 更新用户联系方式
     */
    public boolean updateUserContact(int userId, String contact) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE user SET contact = ? WHERE userid = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, contact);
            pstmt.setInt(2, userId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 更新用户类型
     */
    public boolean updateUserType(int userId, String userType) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE user SET usertype = ? WHERE userid = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, userType);
            pstmt.setInt(2, userId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 用户登录验证
     */
    public User login(String username, String password) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        User user = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM user WHERE username = ? AND password = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                user = new User();
                setUserFromResultSet(rs, user);

                // 更新最后登录时间
                updateLastLogin(user.getUserid());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return user;
    }

    /**
     * 检查用户权限
     */
    public boolean checkPermission(int userId, String permission) {
        // 这里可以根据需要实现权限检查逻辑
        // 暂时返回true表示有权限
        return true;
    }

    /**
     * 获取用户活跃度排名
     */
    public List<User> getUserActivityRanking(int limit) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<User> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT u.*, " +
                    "(SELECT COUNT(*) FROM apply a WHERE a.user_id = u.userid) as apply_count, " +
                    "(SELECT COUNT(*) FROM sign_in s WHERE s.user_id = u.userid AND s.sign_status = '已签到') as sign_count, " +
                    "(SELECT COUNT(*) FROM activity_review r WHERE r.user_id = u.userid) as review_count " +
                    "FROM user u " +
                    "WHERE u.usertype = '普通用户' " +
                    "ORDER BY (apply_count + sign_count + review_count) DESC, u.create_time DESC " +
                    "LIMIT ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, limit);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                User user = new User();
                setUserFromResultSet(rs, user);
                // 可以设置统计信息
                list.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 获取用户注册趋势
     */
    public Map<String, Integer> getUserRegisterTrend() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<String, Integer> trend = new HashMap<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT DATE(create_time) as register_date, COUNT(*) as count " +
                    "FROM user " +
                    "WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +
                    "GROUP BY DATE(create_time) " +
                    "ORDER BY register_date";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                trend.put(rs.getString("register_date"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return trend;
    }

    /**
     * 测试数据库连接
     */
    public boolean testConnection() {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, null, null);
        }
    }
}