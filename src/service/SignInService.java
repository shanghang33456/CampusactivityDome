package service;

import entity.SignIn;
import dao.SignInDao;
import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import java.util.Date;
public class SignInService {
    private SignInDao signInDao = new SignInDao();

    /**
     * 添加签到记录
     */
    public boolean addSignIn(SignIn signIn) {
        // 验证签到信息
        if (!validateSignIn(signIn)) {
            return false;
        }

        // 检查是否已经签到
        if (signInDao.hasUserSignedIn(signIn.getUserId(), signIn.getActivityId())) {
            JOptionPane.showMessageDialog(null, "您已经签到过了！", "重复签到", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // 设置签到时间
        if (signIn.getSignTime() == null) {
            signIn.setSignTime(new Date());
}

        // 设置默认状态
        if (signIn.getSignStatus() == null || signIn.getSignStatus().trim().isEmpty()) {
            signIn.setSignStatus("已签到");
        }

        return signInDao.addSignIn(signIn);
    }

    /**
     * 根据ID获取签到记录
     */
    public SignIn getSignInById(int signId) {
        return signInDao.getSignInById(signId);
    }

    /**
     * 更新签到记录
     */
    public boolean updateSignIn(SignIn signIn) {
        if (!validateSignIn(signIn)) {
            return false;
        }

        return signInDao.updateSignIn(signIn);
    }

    /**
     * 删除签到记录
     */
    public boolean deleteSignIn(int signId) {
        int result = JOptionPane.showConfirmDialog(null,
                "确定要删除此签到记录吗？此操作不可恢复！",
                "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            return signInDao.deleteSignIn(signId);
        }
        return false;
    }

    /**
     * 获取用户的所有签到记录
     */
    public List<SignIn> getSignInsByUser(int userId) {
        return signInDao.getSignInsByUser(userId);
    }

    /**
     * 获取活动的所有签到记录
     */
    public List<SignIn> getSignInsByActivity(int activityId) {
        return signInDao.getSignInsByActivity(activityId);
    }

    /**
     * 获取所有签到记录（管理员用）
     */
    public List<SignIn> getAllSignIns() {
        return signInDao.getAllSignIns();
    }

    /**
     * 搜索签到记录
     */
    public List<SignIn> searchSignIns(String keyword, String status, String activityName, String userName) {
        return signInDao.searchSignIns(keyword, status, activityName, userName);
    }

    /**
     * 更新签到状态
     */
    public boolean updateSignInStatus(int signId, String status) {
        return signInDao.updateSignInStatus(signId, status);
    }

    /**
     * 批量更新签到状态
     */
    public boolean batchUpdateSignInStatus(int[] signIds, String status) {
        return signInDao.batchUpdateSignInStatus(signIds, status);
    }

    /**
     * 获取签到统计信息
     */
    public int getSignInCountByStatus(String status) {
        return signInDao.getSignInCountByStatus(status);
    }

    /**
     * 检查用户是否已签到
     */
    public boolean hasUserSignedIn(int userId, int activityId) {
        return signInDao.hasUserSignedIn(userId, activityId);
    }

    /**
     * 获取用户对活动的签到记录
     */
    public SignIn getUserSignInForActivity(int userId, int activityId) {
        return signInDao.getUserSignInForActivity(userId, activityId);
    }
/**
     * 获取活动的签到人数
     */
    public int getActivitySignInCount(int activityId) {
        return signInDao.getActivitySignInCount(activityId);
    }

    /**
     * 获取活动的签到率
     */
    public double getActivitySignInRate(int activityId, int totalParticipants) {
        return signInDao.getActivitySignInRate(activityId, totalParticipants);
    }

    /**
     * 手动签到
     */
    public boolean manualSignIn(int activityId, int userId, String signMethod, int operatorId) {
        // 检查是否已经签到
        if (signInDao.hasUserSignedIn(userId, activityId)) {
            JOptionPane.showMessageDialog(null, "该用户已经签到过了！", "重复签到", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return signInDao.manualSignIn(activityId, userId, signMethod, operatorId);
    }

    /**
     * 批量签到
     */
    public boolean batchSignIn(int[] userIds, int activityId, String signMethod, int operatorId) {
        return signInDao.batchSignIn(userIds, activityId, signMethod, operatorId);
    }

    /**
     * 取消签到
     */
    public boolean cancelSignIn(int signId) {
        int result = JOptionPane.showConfirmDialog(null,
                "确定要取消此签到吗？",
                "确认取消", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            return signInDao.cancelSignIn(signId);
        }
        return false;
    }

    /**
     * 批量取消签到
     */
    public boolean batchCancelSignIn(int[] signIds) {
        int result = JOptionPane.showConfirmDialog(null,
                "确定要批量取消这些签到吗？",
                "确认取消", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            return signInDao.batchCancelSignIn(signIds);
        }
        return false;
    }

    /**
     * 获取用户参与的活动
     */
    public List<SignIn> getUserParticipatedActivities(int userId) {
        return signInDao.getUserParticipatedActivities(userId);
    }

    /**
     * 获取今日签到记录
     */
    public List<SignIn> getTodaySignIns() {
        return signInDao.getTodaySignIns();
    }

    /**
     * 获取最近签到记录
     */
    public List<SignIn> getRecentSignIns(int limit) {
        return signInDao.getRecentSignIns(limit);
    }

    /**
     * 导出签到数据到Excel
     */
    public boolean exportSignInsToExcel(String filePath, int activityId) {
        return signInDao.exportSignInsToExcel(filePath, activityId);
    }

    /**
     * 获取签到统计信息
     */
    public Map<String, Integer> getSignInStatistics(int activityId) {
        return signInDao.getSignInStatistics(activityId);
    }

    /**
     * 获取签到方式统计
     */
    public Map<String, Integer> getSignMethodStatistics(int activityId) {
        return signInDao.getSignMethodStatistics(activityId);
    }

    /**
     * 获取签到时间统计
     */
    public Map<String, Integer> getSignInTimeStatistics(int activityId) {
        return signInDao.getSignInTimeStatistics(activityId);
    }

    /**
     * 获取签到总数
     */
    public int getTotalSignInCount() {
        return signInDao.getTotalSignInCount();
    }

    /**
     * 获取今日签到数
     */
    public int getTodaySignInCount() {
        return signInDao.getTodaySignInCount();
    }

    /**
     * 获取用户签到数
     */
    public int getUserSignInCount(int userId) {
        return signInDao.getUserSignInCount(userId);
    }

    /**
     * 获取社团用户发布活动的已签到记录数量
     */
    public int getSignedCountByClub(int clubUserId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            // 查询该社团用户发布的活动中的已签到记录数量
            String sql = "SELECT COUNT(*) FROM sign_in s " +
                    "JOIN activity a ON s.activity_id = a.activity_id " +
                    "WHERE a.publisher_id = ? AND s.sign_status = '已签到'";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clubUserId);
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
* 二维码签到
     */
    public boolean qrCodeSignIn(int activityId, int userId, String location, String ip, String deviceInfo) {
        // 检查是否已经签到
        if (signInDao.hasUserSignedIn(userId, activityId)) {
            JOptionPane.showMessageDialog(null, "您已经签到过了！", "重复签到", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // 创建签到记录
        SignIn signIn = new SignIn();
        signIn.setActivityId(activityId);
        signIn.setUserId(userId);
        signIn.setSignTime(new Date());
        signIn.setSignStatus("已签到");
        signIn.setSignMethod("二维码");
        signIn.setSignLocation(location);
        signIn.setSignIp(ip);
        signIn.setDeviceInfo(deviceInfo);
signIn.setOperatorId(userId); // 用户自己操作

        return signInDao.addSignIn(signIn);
    }

    /**
     * GPS定位签到
     */
    public boolean gpsSignIn(int activityId, int userId, double latitude, double longitude,
                             String location, String ip, String deviceInfo) {
        // 检查是否已经签到
        if (signInDao.hasUserSignedIn(userId, activityId)) {
            JOptionPane.showMessageDialog(null, "您已经签到过了！", "重复签到", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // 这里可以添加GPS距离验证逻辑
        // 验证用户是否在活动地点附近
        if (!validateGPSLocation(activityId, latitude, longitude)) {
            JOptionPane.showMessageDialog(null, "您不在活动地点附近，无法签到！", "位置不符", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // 创建签到记录
        SignIn signIn = new SignIn();
        signIn.setActivityId(activityId);
signIn.setUserId(userId);
        signIn.setSignTime(new Date());
        signIn.setSignStatus("已签到");
        signIn.setSignMethod("GPS定位");
        signIn.setSignLocation(location + " (" + latitude + "," + longitude + ")");
        signIn.setSignIp(ip);
        signIn.setDeviceInfo(deviceInfo);
        signIn.setOperatorId(userId);

        return signInDao.addSignIn(signIn);
    }


    /**
     * 人脸识别签到
     */
    public boolean faceRecognitionSignIn(int activityId, int userId, String imagePath,
                                         String location, String ip, String deviceInfo) {
        // 检查是否已经签到
        if (signInDao.hasUserSignedIn(userId, activityId)) {
            JOptionPane.showMessageDialog(null, "您已经签到过了！", "重复签到", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // 这里可以添加人脸识别验证逻辑
        // 验证人脸是否匹配
        if (!validateFaceRecognition(userId, imagePath)) {
            JOptionPane.showMessageDialog(null, "人脸识别失败，请重试！", "识别失败", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // 创建签到记录
        SignIn signIn = new SignIn();
        signIn.setActivityId(activityId);
        signIn.setUserId(userId);
        signIn.setSignTime(new Date());
        signIn.setSignStatus("已签到");
        signIn.setSignMethod("人脸识别");
        signIn.setSignLocation(location);
        signIn.setSignIp(ip);
        signIn.setDeviceInfo(deviceInfo);
        signIn.setOperatorId(userId);

        return signInDao.addSignIn(signIn);
    }

    /**
     * 获取签到排行榜（按签到次数）
     */
    public List<Map<String, Object>> getSignInRanking(int limit) {
        java.sql.Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Map<String, Object>> ranking = new java.util.ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT u.userid, u.username, u.clubname, COUNT(s.sign_id) as sign_count " +
                    "FROM user u " +
                    "LEFT JOIN sign_in s ON u.userid = s.user_id AND s.sign_status = '已签到' " +
                    "WHERE u.usertype = '普通用户' " +
                    "GROUP BY u.userid, u.username, u.clubname " +
                    "ORDER BY sign_count DESC, u.username ASC " +
                    "LIMIT ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, limit);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> userRank = new java.util.HashMap<>();
                userRank.put("userId", rs.getInt("userid"));
                userRank.put("username", rs.getString("username"));
                userRank.put("clubname", rs.getString("clubname"));
                userRank.put("signCount", rs.getInt("sign_count"));
                ranking.add(userRank);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return ranking;
    }

    /**
     * 获取签到趋势分析
     */
    public Map<String, Integer> getSignInTrend(int days) {
        java.sql.Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<String, Integer> trend = new java.util.HashMap<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT DATE(sign_time) as sign_date, COUNT(*) as count " +
                    "FROM sign_in " +
                    "WHERE sign_time >= DATE_SUB(CURDATE(), INTERVAL ? DAY) " +
                    "AND sign_status = '已签到' " +
                    "GROUP BY DATE(sign_time) " +
                    "ORDER BY sign_date";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, days);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                trend.put(rs.getString("sign_date"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return trend;
    }

    /**
     * 获取活动签到详情统计
     */
    public Map<String, Object> getActivitySignInDetail(int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<String, Object> detail = new java.util.HashMap<>();
        try {
            conn = DBUtil.getConnection();

            // 获取基本统计信息
            String sql = "SELECT " +
                    "COUNT(*) as total_count, " +
                    "SUM(CASE WHEN sign_status = '已签到' THEN 1 ELSE 0 END) as signed_count, " +
                    "SUM(CASE WHEN sign_status = '迟到' THEN 1 ELSE 0 END) as late_count, " +
                    "SUM(CASE WHEN sign_status = '缺席' THEN 1 ELSE 0 END) as absent_count, " +
                    "MIN(sign_time) as first_sign_time, " +
                    "MAX(sign_time) as last_sign_time " +
                    "FROM sign_in " +
                    "WHERE activity_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                detail.put("totalCount", rs.getInt("total_count"));
                detail.put("signedCount", rs.getInt("signed_count"));
                detail.put("lateCount", rs.getInt("late_count"));
                detail.put("absentCount", rs.getInt("absent_count"));
                detail.put("firstSignTime", rs.getTimestamp("first_sign_time"));
                detail.put("lastSignTime", rs.getTimestamp("last_sign_time"));
            }

            rs.close();
            pstmt.close();

            // 获取签到方式统计
            sql = "SELECT sign_method, COUNT(*) as count " +
                    "FROM sign_in " +
                    "WHERE activity_id = ? AND sign_status = '已签到' " +
                    "GROUP BY sign_method";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            rs = pstmt.executeQuery();

            Map<String, Integer> methodStats = new java.util.HashMap<>();
            while (rs.next()) {
                methodStats.put(rs.getString("sign_method"), rs.getInt("count"));
            }
            detail.put("methodStatistics", methodStats);

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return detail;
    }

    /**
     * 测试数据库连接
     */
    public boolean testConnection() {
        return signInDao.testConnection();
    }

    /**
     * 验证签到信息
     */
    private boolean validateSignIn(SignIn signIn) {
        if (signIn.getActivityId() <= 0) {
            JOptionPane.showMessageDialog(null, "活动ID不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (signIn.getUserId() <= 0) {
            JOptionPane.showMessageDialog(null, "用户ID不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (signIn.getSignStatus() == null || signIn.getSignStatus().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "签到状态不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (signIn.getSignMethod() == null || signIn.getSignMethod().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "签到方式不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    /**
     * 验证GPS位置（模拟实现）
     */
    private boolean validateGPSLocation(int activityId, double latitude, double longitude) {
        // 这里应该实现GPS位置验证逻辑
        // 从数据库获取活动地点坐标，然后计算距离
        // 暂时返回true表示验证通过
        return true;
    }

    /**
     * 验证人脸识别（模拟实现）
     */
    private boolean validateFaceRecognition(int userId, String imagePath) {
        // 这里应该实现人脸识别验证逻辑
        // 调用人脸识别API进行验证
        // 暂时返回true表示验证通过
        return true;
    }

    /**
     * 获取签到方式统计（全局）
     */
    public Map<String, Integer> getSignInMethodStats() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<String, Integer> methodStats = new java.util.HashMap<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT sign_method, COUNT(*) as count " +
                    "FROM sign_in " +
                    "WHERE sign_status = '已签到' " +
                    "GROUP BY sign_method";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                methodStats.put(rs.getString("sign_method"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return methodStats;
    }

    /**
     * 获取社团用户发布活动的签到方式统计
     */
    public Map<String, Integer> getSignInMethodStatsByClub(int clubUserId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<String, Integer> methodStats = new java.util.HashMap<>();
        
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT sign_method, COUNT(*) as count " +
                    "FROM sign_in s " +
                    "JOIN activity a ON s.activity_id = a.activity_id " +
                    "WHERE a.publisher_id = ? AND s.sign_status = '已签到' " +
                    "GROUP BY sign_method";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clubUserId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                methodStats.put(rs.getString("sign_method"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return methodStats;
    }


    /**
     * 获取已签到人数
     */
    public int getSignedInCount() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(DISTINCT user_id) as count FROM sign_in WHERE sign_status = '已签到'";
            pstmt = conn.prepareStatement(sql);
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
     * 获取未签到人数（基于报名记录）
     */
    public int getNotSignedInCount() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            // 计算已报名但未签到的人数
            String sql = "SELECT COUNT(DISTINCT a.user_id) as count " +
                    "FROM apply a " +
                    "LEFT JOIN sign_in s ON a.user_id = s.user_id AND a.activity_id = s.activity_id " +
                    "WHERE s.sign_id IS NULL AND a.audit_status = '通过'";
            pstmt = conn.prepareStatement(sql);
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
     * 获取签到最多的活动
     */
    public List<Map<String, Object>> getTopActivitiesBySignIn(int limit) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Map<String, Object>> topActivities = new java.util.ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.activity_id, a.activity_name, COUNT(s.sign_id) as sign_in_count " +
                    "FROM activity a " +
                    "LEFT JOIN sign_in s ON a.activity_id = s.activity_id AND s.sign_status = '已签到' " +
                    "GROUP BY a.activity_id, a.activity_name " +
                    "ORDER BY sign_in_count DESC " +
                    "LIMIT ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, limit);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> activity = new java.util.HashMap<>();
                activity.put("activityId", rs.getInt("activity_id"));
                activity.put("activityName", rs.getString("activity_name"));
                activity.put("signInCount", rs.getInt("sign_in_count"));
                topActivities.add(activity);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return topActivities;
    }

    /**
     * 导出社团签到数据到CSV文件
     */
    public boolean exportClubSignInToCSV(String filePath, int clubUserId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        java.io.PrintWriter writer = null;

        try {
            conn = DBUtil.getConnection();
            // 查询社团相关的签到数据
            String sql = "SELECT s.sign_id, s.activity_id, a.activity_name, s.user_id, u.username, " +
                    "s.sign_time, s.sign_method, s.sign_status, s.notes, " +
                    "a.activity_time, a.location, u.clubname " +
                    "FROM sign_in s " +
                    "JOIN activity a ON s.activity_id = a.activity_id " +
                    "JOIN user u ON s.user_id = u.user_id " +
                    "WHERE a.publisher_id = ? " +
                    "ORDER BY s.sign_time DESC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clubUserId);
            rs = pstmt.executeQuery();

            // 创建CSV文件
            writer = new java.io.PrintWriter(new java.io.File(filePath), "UTF-8");

            // 写入表头
            writer.println("签到ID,活动ID,活动名称,用户ID,用户名,签到时间,签到方式,签到状态,备注,活动时间,活动地点,所属社团");

            // 写入数据
            while (rs.next()) {
                writer.println(String.format("%d,%d,\"%s\",%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"",
                        rs.getInt("sign_id"),
                        rs.getInt("activity_id"),
                        rs.getString("activity_name").replace("\"", "\"\""),
                        rs.getInt("user_id"),
                        rs.getString("username").replace("\"", "\"\""),
                        rs.getTimestamp("sign_time"),
                        rs.getString("sign_method").replace("\"", "\"\""),
                        rs.getString("sign_status").replace("\"", "\"\""),
                        rs.getString("notes") != null ? rs.getString("notes").replace("\"", "\"\"") : "",
                        rs.getTimestamp("activity_time"),
                        rs.getString("location").replace("\"", "\"\""),
                        rs.getString("clubname").replace("\"", "\"\"")));
            }

            writer.flush();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, rs);
            if (writer != null) {
                writer.close();
            }
        }
    }

    /**
     * 获取社团签到统计数据
     */
    public Map<String, Object> getClubSignInStatistics(int clubUserId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<String, Object> stats = new java.util.HashMap<>();

        try {
            conn = DBUtil.getConnection();

            // 总签到数
            String sql = "SELECT COUNT(*) as total FROM sign_in s " +
                    "JOIN activity a ON s.activity_id = a.activity_id " +
                    "WHERE a.publisher_id = ? AND s.sign_status = '已签到'";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clubUserId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                stats.put("total", rs.getInt("total"));
            }

// 今日签到数
            sql = "SELECT COUNT(*) as today FROM sign_in s " +
                    "JOIN activity a ON s.activity_id = a.activity_id " +
                    "WHERE a.publisher_id = ? AND s.sign_status = '已签到' " +
                    "AND DATE(s.sign_time) = CURDATE()";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clubUserId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                stats.put("today", rs.getInt("today"));
            }

            // 最近7天签到数
            sql = "SELECT COUNT(*) as last7days FROM sign_in s " +
                    "JOIN activity a ON s.activity_id = a.activity_id " +
                    "WHERE a.publisher_id = ? AND s.sign_status = '已签到' " +
                    "AND s.sign_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clubUserId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                stats.put("last7days", rs.getInt("last7days"));
            }

            // 签到率（基于报名记录）
            sql = "SELECT " +
                    "COUNT(DISTINCT s.user_id) as signed_count, " +
                    "COUNT(DISTINCT a.user_id) as applied_count " +
                    "FROM activity act " +
                    "LEFT JOIN apply a ON act.activity_id = a.activity_id AND a.audit_status = '通过' " +
                    "LEFT JOIN sign_in s ON act.activity_id = s.activity_id AND s.sign_status = '已签到' " +
                    "WHERE act.publisher_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clubUserId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                int appliedCount = rs.getInt("applied_count");
                int signedCount = rs.getInt("signed_count");
                double signInRate = appliedCount > 0 ? (signedCount * 100.0 / appliedCount) : 0;
                stats.put("signInRate", signInRate);
            }

            // 平均签到时间
            sql = "SELECT AVG(HOUR(s.sign_time)) as avg_hour FROM sign_in s " +
                    "JOIN activity a ON s.activity_id = a.activity_id " +
                    "WHERE a.publisher_id = ? AND s.sign_status = '已签到'";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clubUserId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                double avgHour = rs.getDouble("avg_hour");
                stats.put("avgSignInTime", String.format("%.1f:00", avgHour));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return stats;
    }

    /**
     * 获取社团热门活动（按签到人数排序）
     */
    public List<Map<String, Object>> getClubPopularActivities(int clubUserId, int limit) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Map<String, Object>> popularActivities = new java.util.ArrayList<>();

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.activity_id, a.activity_name, COUNT(s.sign_id) as sign_in_count " +
                    "FROM activity a " +
                    "LEFT JOIN sign_in s ON a.activity_id = s.activity_id AND s.sign_status = '已签到' " +
                    "WHERE a.publisher_id = ? " +
                    "GROUP BY a.activity_id, a.activity_name " +
                    "ORDER BY sign_in_count DESC " +
                    "LIMIT ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clubUserId);
            pstmt.setInt(2, limit);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> activity = new java.util.HashMap<>();
                activity.put("activityId", rs.getInt("activity_id"));
                activity.put("activityName", rs.getString("activity_name"));
                activity.put("signInCount", rs.getInt("sign_in_count"));
                popularActivities.add(activity);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return popularActivities;
    }

    /**
     * 获取社团签到趋势（最近30天）
     */
    public List<Map<String, Object>> getClubSignInTrend(int clubUserId, int days) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Map<String, Object>> signInTrend = new java.util.ArrayList<>();

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT DATE(s.sign_time) as sign_in_date, COUNT(*) as count " +
                    "FROM sign_in s " +
                    "JOIN activity a ON s.activity_id = a.activity_id " +
                    "WHERE a.publisher_id = ? AND s.sign_status = '已签到' " +
                    "AND s.sign_time >= DATE_SUB(CURDATE(), INTERVAL ? DAY) " +
                    "GROUP BY DATE(s.sign_time) "+
                    "ORDER BY sign_in_date DESC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clubUserId);
            pstmt.setInt(2, days);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> trend = new java.util.HashMap<>();
                trend.put("sign_in_date", rs.getDate("sign_in_date").toString());
                trend.put("count", rs.getInt("count"));
                signInTrend.add(trend);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return signInTrend;
    }

    /**
     * 获取社团用户今日签到人数
     */
    public int getTodaySignedCountByClub(int clubUserId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM sign_in si " +
                    "JOIN activity a ON si.activity_id = a.activity_id " +
                    "WHERE a.publisher_id = ? AND si.sign_status = '已签到' " +
                    "AND DATE(si.sign_time) = CURDATE()";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clubUserId);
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
     * 检查活动是否有效可签到
     */
    public boolean isActivityValidForSignIn(int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT activity_time, end_time, activity_status FROM activity WHERE activity_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                java.util.Date activityTime = rs.getTimestamp("activity_time");
                java.util.Date endTime = rs.getTimestamp("end_time");
                String activityStatus = rs.getString("activity_status");

                java.util.Date now = new java.util.Date();

                // 检查活动状态
                if ("已结束".equals(activityStatus) || "已取消".equals(activityStatus)) {
                    return false;
                }

                // 检查活动时间：允许在活动开始前30分钟到结束后1小时内签到
                long startTimeMs = activityTime.getTime() - (30 * 60 * 1000); // 提前30分钟
                long endTimeMs = endTime.getTime() + (60 * 60 * 1000); // 延后1小时

                return now.getTime() >= startTimeMs && now.getTime() <= endTimeMs;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return false;
    }

    /**
     * 检查用户是否已报名该活动
     */
    public boolean hasUserAppliedForActivity(int userId, int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM apply WHERE user_id = ? AND activity_id = ? AND audit_status = '通过'";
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
}