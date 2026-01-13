package dao;

import entity.SignIn;
import util.DBUtil;
import javax.swing.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class SignInDao {

    /**
     * 添加签到记录
     */
    public boolean addSignIn(SignIn signIn) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO sign_in (activity_id, user_id, sign_time, sign_status, " +
                    "sign_method, sign_location, sign_ip, device_info, operator_id, create_time) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, signIn.getActivityId());
            pstmt.setInt(2, signIn.getUserId());
            pstmt.setTimestamp(3, signIn.getSignTime() != null ?
                    new Timestamp(signIn.getSignTime().getTime()) : null);
            pstmt.setString(4, signIn.getSignStatus());
            pstmt.setString(5, signIn.getSignMethod());
            pstmt.setString(6, signIn.getSignLocation());
            pstmt.setString(7, signIn.getSignIp());
            pstmt.setString(8, signIn.getDeviceInfo());
            pstmt.setInt(9, signIn.getOperatorId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "添加签到记录失败：" + e.getMessage(), "数据库错误", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 根据ID获取签到记录
     */
    public SignIn getSignInById(int signId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        SignIn signIn = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT s.*, u.username, u.clubname, a.activity_name, a.activity_time, a.location " +
                    "FROM sign_in s " +
                    "LEFT JOIN user u ON s.user_id = u.userid " +
                    "LEFT JOIN activity a ON s.activity_id = a.activity_id " +
                    "WHERE s.sign_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, signId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                signIn = new SignIn();
                setSignInFromResultSet(rs, signIn);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return signIn;
    }

    /**
     * 更新签到记录
     */
    public boolean updateSignIn(SignIn signIn) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE sign_in SET sign_time = ?, sign_status = ?, sign_method = ?, " +
                    "sign_location = ?, sign_ip = ?, device_info = ?, operator_id = ? " +
                    "WHERE sign_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setTimestamp(1, signIn.getSignTime() != null ?
                    new Timestamp(signIn.getSignTime().getTime()) : null);
            pstmt.setString(2, signIn.getSignStatus());
            pstmt.setString(3, signIn.getSignMethod());
            pstmt.setString(4, signIn.getSignLocation());
            pstmt.setString(5, signIn.getSignIp());
            pstmt.setString(6, signIn.getDeviceInfo());
            pstmt.setInt(7, signIn.getOperatorId());
            pstmt.setInt(8, signIn.getSignId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "更新签到记录失败：" + e.getMessage(), "数据库错误", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 删除签到记录
     */
    public boolean deleteSignIn(int signId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM sign_in WHERE sign_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, signId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "删除签到记录失败：" + e.getMessage(), "数据库错误", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 获取用户的所有签到记录
     */
    public List<SignIn> getSignInsByUser(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<SignIn> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT s.*, u.username, u.clubname, a.activity_name, a.activity_time, a.location " +
                    "FROM sign_in s " +
                    "LEFT JOIN user u ON s.user_id = u.userid " +
                    "LEFT JOIN activity a ON s.activity_id = a.activity_id " +
                    "WHERE s.user_id = ? " +
                    "ORDER BY s.sign_time DESC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                SignIn signIn = new SignIn();
                setSignInFromResultSet(rs, signIn);
                list.add(signIn);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 获取活动的所有签到记录
     */
    public List<SignIn> getSignInsByActivity(int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<SignIn> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT s.*, u.username, u.clubname, a.activity_name, a.activity_time, a.location " +
                    "FROM sign_in s " +
                    "LEFT JOIN user u ON s.user_id = u.userid " +
                    "LEFT JOIN activity a ON s.activity_id = a.activity_id " +
                    "WHERE s.activity_id = ? " +
                    "ORDER BY s.sign_time DESC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                SignIn signIn = new SignIn();
                setSignInFromResultSet(rs, signIn);
                list.add(signIn);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 获取所有签到记录（管理员用）
     */
    public List<SignIn> getAllSignIns() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<SignIn> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT s.*, u.username, u.clubname, a.activity_name, a.activity_time, a.location " +
                    "FROM sign_in s " +
                    "LEFT JOIN user u ON s.user_id = u.userid " +
                    "LEFT JOIN activity a ON s.activity_id = a.activity_id " +
                    "ORDER BY s.sign_time DESC";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                SignIn signIn = new SignIn();
                setSignInFromResultSet(rs, signIn);
                list.add(signIn);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }
    /**
     * 搜索签到记录
     */
    public List<SignIn> searchSignIns(String keyword, String status, String activityName, String userName) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<SignIn> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            StringBuilder sql = new StringBuilder(
                    "SELECT s.*, u.username, u.clubname, a.activity_name, a.activity_time, a.location " +
                            "FROM sign_in s " +
                            "LEFT JOIN user u ON s.user_id = u.userid " +
                            "LEFT JOIN activity a ON s.activity_id = a.activity_id " +
                            "WHERE 1=1"
            );

            if (keyword != null && !keyword.trim().isEmpty()) {
                sql.append(" AND (u.username LIKE ? OR a.activity_name LIKE ? OR s.sign_location LIKE ?)");
            }
            if (status != null && !status.trim().isEmpty() && !status.equals("全部")) {
                sql.append(" AND s.sign_status = ?");
            }
            if (activityName != null && !activityName.trim().isEmpty()) {
                sql.append(" AND a.activity_name LIKE ?");
            }
            if (userName != null && !userName.trim().isEmpty()) {
                sql.append(" AND u.username LIKE ?");
            }
            sql.append(" ORDER BY s.sign_time DESC");

            pstmt = conn.prepareStatement(sql.toString());
            int paramIndex = 1;

            if (keyword != null && !keyword.trim().isEmpty()) {
                pstmt.setString(paramIndex++, "%" + keyword + "%");
                pstmt.setString(paramIndex++, "%" + keyword + "%");
                pstmt.setString(paramIndex++, "%" + keyword + "%");
            }
            if (status != null && !status.trim().isEmpty() && !status.equals("全部")) {
                pstmt.setString(paramIndex++, status);
            }
            if (activityName != null && !activityName.trim().isEmpty()) {
                pstmt.setString(paramIndex++, "%" + activityName + "%");
            }
            if (userName != null && !userName.trim().isEmpty()) {
                pstmt.setString(paramIndex++, "%" + userName + "%");
            }

            rs = pstmt.executeQuery();
            while (rs.next()) {
                SignIn signIn = new SignIn();
                setSignInFromResultSet(rs, signIn);
                list.add(signIn);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 更新签到状态
     */
    public boolean updateSignInStatus(int signId, String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE sign_in SET sign_status = ?, sign_time = NOW() WHERE sign_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            pstmt.setInt(2, signId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 批量更新签到状态
     */
    public boolean batchUpdateSignInStatus(int[] signIds, String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE sign_in SET sign_status = ?, sign_time = NOW() WHERE sign_id = ?";
            pstmt = conn.prepareStatement(sql);

            for (int signId : signIds) {
                pstmt.setString(1, status);
                pstmt.setInt(2, signId);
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
     * 获取签到统计信息
     */
    public int getSignInCountByStatus(String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM sign_in";
            if (status != null && !status.trim().isEmpty()) {
                sql += " WHERE sign_status = ?";
            }

            pstmt = conn.prepareStatement(sql);
            if (status != null && !status.trim().isEmpty()) {
                pstmt.setString(1, status);
            }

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
     * 检查用户是否已签到
     */
    public boolean hasUserSignedIn(int userId, int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM sign_in WHERE user_id = ? AND activity_id = ? AND sign_status = '已签到'";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, activityId);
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
     * 获取用户对活动的签到记录
     */
    public SignIn getUserSignInForActivity(int userId, int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        SignIn signIn = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT s.*, u.username, u.clubname, a.activity_name, a.activity_time, a.location " +
                    "FROM sign_in s " +
                    "LEFT JOIN user u ON s.user_id = u.userid " +
                    "LEFT JOIN activity a ON s.activity_id = a.activity_id " +
                    "WHERE s.user_id = ? AND s.activity_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, activityId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                signIn = new SignIn();
                setSignInFromResultSet(rs, signIn);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return signIn;
    }

    /**
     * 获取活动的签到人数
     */
    public int getActivitySignInCount(int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM sign_in WHERE activity_id = ? AND sign_status = '已签到'";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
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
     * 获取活动的签到率
     */
    public double getActivitySignInRate(int activityId, int totalParticipants) {
        if (totalParticipants <= 0) {
            return 0.0;
        }

        int signedCount = getActivitySignInCount(activityId);
        return (double) signedCount / totalParticipants * 100;
    }

    /**
     * 手动签到
     */
    public boolean manualSignIn(int activityId, int userId, String signMethod, int operatorId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO sign_in (activity_id, user_id, sign_time, sign_status, " +
                    "create_time) " +
                    "VALUES (?, ?, NOW(), '已签到', NOW())";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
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
     * 批量签到
     */
    public boolean batchSignIn(int[] userIds, int activityId, String signMethod, int operatorId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO sign_in (activity_id, user_id, sign_time, sign_status, " +
                    "create_time) " +
                    "VALUES (?, ?, NOW(), '已签到', NOW())";
            pstmt = conn.prepareStatement(sql);

            for (int userId : userIds) {
                pstmt.setInt(1, activityId);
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
     * 取消签到
     */
    public boolean cancelSignIn(int signId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE sign_in SET sign_status = '未签到', sign_time = NULL, operator_id = NULL " +
                    "WHERE sign_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, signId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 批量取消签到
     */
    public boolean batchCancelSignIn(int[] signIds) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE sign_in SET sign_status = '未签到', sign_time = NULL, operator_id = NULL " +
                    "WHERE sign_id = ?";
            pstmt = conn.prepareStatement(sql);

            for (int signId : signIds) {
                pstmt.setInt(1, signId);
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
     * 获取用户参与的活动列表
     */
    public List<SignIn> getUserParticipatedActivities(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<SignIn> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT s.*, u.username, u.clubname, a.activity_name, a.activity_time, a.location " +
                    "FROM sign_in s " +
                    "LEFT JOIN user u ON s.user_id = u.userid " +
                    "LEFT JOIN activity a ON s.activity_id = a.activity_id " +
                    "WHERE s.user_id = ? AND s.sign_status = '已签到' " +
                    "ORDER BY s.sign_time DESC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                SignIn signIn = new SignIn();
                setSignInFromResultSet(rs, signIn);
                list.add(signIn);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 获取今日签到记录
     */
    public List<SignIn> getTodaySignIns() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<SignIn> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT s.*, u.username, u.clubname, a.activity_name, a.activity_time, a.location " +
                    "FROM sign_in s " +
                    "LEFT JOIN user u ON s.user_id = u.userid " +
                    "LEFT JOIN activity a ON s.activity_id = a.activity_id " +
                    "WHERE DATE(s.sign_time) = CURDATE() " +
                    "ORDER BY s.sign_time DESC";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                SignIn signIn = new SignIn();
                setSignInFromResultSet(rs, signIn);
                list.add(signIn);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 获取最近签到记录
     */
    public List<SignIn> getRecentSignIns(int limit) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<SignIn> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT s.*, u.username, u.clubname, a.activity_name, a.activity_time, a.location " +
                    "FROM sign_in s " +
                    "LEFT JOIN user u ON s.user_id = u.userid " +
                    "LEFT JOIN activity a ON s.activity_id = a.activity_id " +
                    "ORDER BY s.sign_time DESC LIMIT ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, limit);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                SignIn signIn = new SignIn();
                setSignInFromResultSet(rs, signIn);
                list.add(signIn);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 导出签到数据到Excel
     */
    public boolean exportSignInsToExcel(String filePath, int activityId) {
        // 这里实现导出逻辑，可以使用Apache POI库
        // 暂时返回true表示功能待实现
        JOptionPane.showMessageDialog(null, "导出功能待实现", "提示", JOptionPane.INFORMATION_MESSAGE);
        return true;
    }

    /**
     * 获取签到统计信息
     */
    public Map<String, Integer> getSignInStatistics(int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<String, Integer> statistics = new HashMap<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT sign_status, COUNT(*) as count FROM sign_in WHERE activity_id = ? GROUP BY sign_status";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                statistics.put(rs.getString("sign_status"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return statistics;
    }

    /**
     * 获取签到方式统计
     */
    public Map<String, Integer> getSignMethodStatistics(int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<String, Integer> statistics = new HashMap<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT sign_method, COUNT(*) as count FROM sign_in WHERE activity_id = ? AND sign_status = '已签到' GROUP BY sign_method";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                statistics.put(rs.getString("sign_method"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return statistics;
    }

    /**
     * 获取签到时间统计
     */
    public Map<String, Integer> getSignInTimeStatistics(int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<String, Integer> statistics = new HashMap<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT HOUR(sign_time) as hour, COUNT(*) as count " +
                    "FROM sign_in " +
                    "WHERE activity_id = ? AND sign_status = '已签到' " +
                    "GROUP BY HOUR(sign_time) " +
                    "ORDER BY hour";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                statistics.put(rs.getString("hour"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return statistics;
    }

    /**
     * 从ResultSet设置SignIn对象
     */
    private void setSignInFromResultSet(ResultSet rs, SignIn signIn) throws SQLException {
        signIn.setSignId(rs.getInt("sign_id"));
        signIn.setActivityId(rs.getInt("activity_id"));
        signIn.setUserId(rs.getInt("user_id"));
        signIn.setSignTime(rs.getTimestamp("sign_time"));
        signIn.setSignStatus(rs.getString("sign_status"));
        signIn.setSignMethod(rs.getString("sign_method"));
        signIn.setSignLocation(rs.getString("sign_location"));
        signIn.setSignIp(rs.getString("sign_ip"));
        signIn.setDeviceInfo(rs.getString("device_info"));
        signIn.setOperatorId(rs.getInt("operator_id"));
        signIn.setCreateTime(rs.getTimestamp("create_time"));

        // 关联信息
        signIn.setUsername(rs.getString("username"));
        signIn.setClubname(rs.getString("clubname"));
        signIn.setActivityName(rs.getString("activity_name"));
        signIn.setActivityTime(rs.getTimestamp("activity_time"));
        signIn.setLocation(rs.getString("location"));
    }

    /**
     * 获取签到总数
     */
    public int getTotalSignInCount() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM sign_in";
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
     * 获取今日签到数
     */
    public int getTodaySignInCount() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM sign_in WHERE DATE(sign_time) = CURDATE()";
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
     * 获取用户签到数
     */
    public int getUserSignInCount(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM sign_in WHERE user_id = ? AND sign_status = '已签到'";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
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