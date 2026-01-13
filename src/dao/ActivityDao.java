package dao;

import entity.Activity;
import entity.User;
import util.DBUtil;
import javax.swing.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ActivityDao {

    /**
     * 添加新活动
     */
    public boolean addActivity(Activity activity) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO activity (publisher_id, activity_name, activity_time, location, " +
                    "content, rich_content, image_path, image_name, image_size, status, deadline, " +
                    "max_participants, scope, type) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);

            int paramIndex = 1;
            pstmt.setInt(paramIndex++, activity.getPublisherId());
            pstmt.setString(paramIndex++, activity.getActivityName());
            pstmt.setTimestamp(paramIndex++, new java.sql.Timestamp(activity.getActivityTime().getTime()));
            pstmt.setString(paramIndex++, activity.getLocation());
            pstmt.setString(paramIndex++, activity.getContent());
            pstmt.setString(paramIndex++, activity.getRichContent());
            // 设置图片字段
            pstmt.setString(paramIndex++, activity.getImagePath());
            pstmt.setString(paramIndex++, activity.getImageName());
            pstmt.setLong(paramIndex++, activity.getImageSize());
            pstmt.setString(paramIndex++, activity.getStatus());
            pstmt.setTimestamp(paramIndex++, new java.sql.Timestamp(activity.getDeadline().getTime()));
            pstmt.setInt(paramIndex++, activity.getMaxParticipants());
            pstmt.setString(paramIndex++, activity.getScope());
            pstmt.setString(paramIndex++, activity.getType());

            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("添加活动失败，错误信息：" + e.getMessage());
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return false;
    }
    /**
     * 根据ID获取活动
     */
    public Activity getActivityById(int activityId) {
        // 参数验证
        if (activityId <= 0) {
            throw new IllegalArgumentException("活动ID必须大于0");
        }
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Activity activity = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.*, u.username as publisher_name, u.clubname " +
                    "FROM activity a LEFT JOIN user u ON a.publisher_id = u.userid " +
                    "WHERE a.activity_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                activity = new Activity();
                setActivityFromResultSet(rs, activity);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("获取活动信息失败，活动ID：" + activityId + "，错误信息：" + e.getMessage());
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return activity;
    }

    /**
     * 更新活动信息
     */
    public boolean updateActivity(Activity activity) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE activity SET activity_name=?, activity_time=?, location=?, content=?, " +
                    "rich_content=?, image_path=?, image_name=?, image_size=?, deadline=?, " +
                    "max_participants=?, scope=?, type=?, status=? WHERE activity_id=?";
            pstmt = conn.prepareStatement(sql);

            int paramIndex = 1;
            pstmt.setString(paramIndex++, activity.getActivityName());
            pstmt.setTimestamp(paramIndex++, new java.sql.Timestamp(activity.getActivityTime().getTime()));
            pstmt.setString(paramIndex++, activity.getLocation());
            pstmt.setString(paramIndex++, activity.getContent());
            pstmt.setString(paramIndex++, activity.getRichContent());
            // 设置图片字段
            pstmt.setString(paramIndex++, activity.getImagePath());
            pstmt.setString(paramIndex++, activity.getImageName());
            pstmt.setLong(paramIndex++, activity.getImageSize());
            pstmt.setTimestamp(paramIndex++, new java.sql.Timestamp(activity.getDeadline().getTime()));
            pstmt.setInt(paramIndex++, activity.getMaxParticipants());
            pstmt.setString(paramIndex++, activity.getScope());
            pstmt.setString(paramIndex++, activity.getType());
            pstmt.setString(paramIndex++, activity.getStatus());
            pstmt.setInt(paramIndex++, activity.getActivityId());

            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("更新活动失败，活动ID：" + activity.getActivityId() + "，错误信息：" + e.getMessage());
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return false;
    }
    /**
     * 删除活动
     */
    public boolean deleteActivity(int activityId) {
        // 参数验证
        if (activityId <= 0) {
            JOptionPane.showMessageDialog(null, "活动ID无效", "参数错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            // 开启事务
            conn.setAutoCommit(false);

            // 先删除相关数据
            String[] deleteSqls = {
                    "DELETE FROM apply WHERE activity_id = ?",
                    "DELETE FROM sign_in WHERE activity_id = ?",
                    "DELETE FROM activity_review WHERE activity_id = ?",
                    "DELETE FROM activity WHERE activity_id = ?"
            };

            boolean success = true;
            for (String sql : deleteSqls) {
                pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, activityId);
                int result = pstmt.executeUpdate();
                pstmt.close();
                
                // 检查删除结果
                if (result < 0) {
                    success = false;
                    break;
                }
            }

            if (success) {
                conn.commit();
                return true;
            } else {
                conn.rollback();
                JOptionPane.showMessageDialog(null, "删除活动相关数据失败", "数据库错误", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "删除活动失败：" + e.getMessage(), "数据库错误", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 获取用户发布的活动列表
     */
    public List<Activity> getActivitiesByUser(int userId, String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Activity> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
StringBuilder sql = new StringBuilder(
                    "SELECT a.*, u.username as publisher_name, u.clubname " +
                            "FROM activity a LEFT JOIN user u ON a.publisher_id = u.userid " +
                            "WHERE a.publisher_id = ?"
            );

            if (status != null && !status.trim().isEmpty() && !status.equals("全部")) {
                sql.append(" AND a.status = ?");
            }
            sql.append(" ORDER BY a.create_time DESC");

            pstmt = conn.prepareStatement(sql.toString());
            pstmt.setInt(1, userId);
            if (status != null && !status.trim().isEmpty() && !status.equals("全部")) {
                pstmt.setString(2, status);
            }

            rs = pstmt.executeQuery();
            while (rs.next()) {
                Activity activity = new Activity();
                setActivityFromResultSet(rs, activity);
                list.add(activity);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 搜索用户活动
     */
    public List<Activity> searchUserActivities(int userId, String keyword, String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Activity> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            StringBuilder sql = new StringBuilder(
                    "SELECT a.*, u.username as publisher_name, u.clubname " +
                            "FROM activity a LEFT JOIN user u ON a.publisher_id = u.userid " +
                            "WHERE a.publisher_id = ?"
            );

            if (keyword != null && !keyword.trim().isEmpty()) {
                sql.append(" AND (a.activity_name LIKE ? OR a.location LIKE ?)");
            }
            if (status != null && !status.trim().isEmpty() && !status.equals("全部")) {
                sql.append(" AND a.status = ?");
            }
            sql.append(" ORDER BY a.create_time DESC");

            pstmt = conn.prepareStatement(sql.toString());
            int paramIndex = 1;
            pstmt.setInt(paramIndex++, userId);

            if (keyword != null && !keyword.trim().isEmpty()) {
                pstmt.setString(paramIndex++, "%" + keyword + "%");
                pstmt.setString(paramIndex++, "%" + keyword + "%");
            }
            if (status != null && !status.trim().isEmpty() && !status.equals("全部")) {
                pstmt.setString(paramIndex++, status);
            }

            rs = pstmt.executeQuery();
            while (rs.next()) {
                Activity activity = new Activity();
                setActivityFromResultSet(rs, activity);
                list.add(activity);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 获取所有活动（管理员用）
     */
    public List<Activity> getAllActivities() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Activity> list = new ArrayList<>();
try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.*, u.username as publisher_name, u.clubname " +
                    "FROM activity a LEFT JOIN user u ON a.publisher_id = u.userid " +
                    "ORDER BY a.create_time DESC";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Activity activity = new Activity();
                setActivityFromResultSet(rs, activity);
                list.add(activity);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 获取可报名活动列表
     */
    public List<Activity> getAvailableActivities() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Activity> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.*, u.username as publisher_name, u.clubname " +
                    "FROM activity a LEFT JOIN user u ON a.publisher_id = u.userid " +
                    "WHERE a.status = '报名中' AND a.deadline > NOW() " +
                    "ORDER BY a.activity_time ASC";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Activity activity = new Activity();
                setActivityFromResultSet(rs, activity);
                list.add(activity);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 搜索活动
     */
    public List<Activity> searchActivities(String keyword, String status, String type) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Activity> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            StringBuilder sql = new StringBuilder(
                    "SELECT a.*, u.username as publisher_name, u.clubname " +
                            "FROM activity a LEFT JOIN user u ON a.publisher_id = u.userid " +
                            "WHERE 1=1"
            );

            if (keyword != null && !keyword.trim().isEmpty()) {
                sql.append(" AND (a.activity_name LIKE ? OR a.location LIKE ? OR u.clubname LIKE ?)");
            }
            if (status != null && !status.trim().isEmpty() && !status.equals("全部")) {
                sql.append(" AND a.status = ?");
            }
            if (type != null && !type.trim().isEmpty() && !type.equals("全部")) {
                sql.append(" AND a.type = ?");
}
            sql.append(" ORDER BY a.create_time DESC");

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
            if (type != null && !type.trim().isEmpty() && !type.equals("全部")) {
                pstmt.setString(paramIndex++, type);
            }

            rs = pstmt.executeQuery();
            while (rs.next()) {
                Activity activity = new Activity();
                setActivityFromResultSet(rs, activity);
                list.add(activity);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 更新活动状态
     */
    public boolean updateActivityStatus(int activityId, String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE activity SET status = ? WHERE activity_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            pstmt.setInt(2, activityId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 批量更新活动状态
     */
    public boolean batchUpdateActivityStatus(int[] activityIds, String status) {
        // 参数验证
        if (activityIds == null || activityIds.length == 0) {
            JOptionPane.showMessageDialog(null, "活动ID列表不能为空", "参数错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (status == null || status.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "状态不能为空", "参数错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE activity SET status = ? WHERE activity_id = ?";
            pstmt = conn.prepareStatement(sql);

            for (int activityId : activityIds) {
                if (activityId <= 0) {
                    JOptionPane.showMessageDialog(null, "包含无效的活动ID", "参数错误", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
                pstmt.setString(1, status);
                pstmt.setInt(2, activityId);
                pstmt.addBatch();
            }

            int[] results = pstmt.executeBatch();
            boolean allSuccess = true;
            for (int result : results) {
                if (result <= 0) {
                    allSuccess = false;
                    break;
                }
            }
            return allSuccess;
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "批量更新活动状态失败：" + e.getMessage(), "数据库错误", JOptionPane.ERROR_MESSAGE);
return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 更新活动状态及审核信息
     */
    public boolean updateActivityStatusWithAudit(int activityId, String status, String opinion, int auditorId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE activity SET status = ?, audit_opinion = ?, auditor_id = ?, audit_time = NOW() WHERE activity_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            pstmt.setString(2, opinion);
            pstmt.setInt(3, auditorId);
            pstmt.setInt(4, activityId);
            
            int result = pstmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 批量更新活动状态及审核信息
     */
    public boolean batchUpdateActivityStatusWithAudit(int[] activityIds, String status, String opinion, int auditorId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE activity SET status = ?, audit_opinion = ?, auditor_id = ?, audit_time = NOW() WHERE activity_id = ?";
            pstmt = conn.prepareStatement(sql);
            
            for (int activityId : activityIds) {
                pstmt.setString(1, status);
                pstmt.setString(2, opinion);
                pstmt.setInt(3, auditorId);
                pstmt.setInt(4, activityId);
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
     * 从ResultSet设置Activity对象属性
     */
    private void setActivityFromResultSet(ResultSet rs, Activity activity) throws SQLException {
        activity.setActivityId(rs.getInt("activity_id"));
        activity.setPublisherId(rs.getInt("publisher_id"));
        activity.setActivityName(rs.getString("activity_name"));
        activity.setActivityTime(rs.getTimestamp("activity_time"));
        activity.setLocation(rs.getString("location"));
        activity.setContent(rs.getString("content"));
        activity.setRichContent(rs.getString("rich_content"));
        activity.setStatus(rs.getString("status"));
        activity.setCreateTime(rs.getTimestamp("create_time"));
        activity.setDeadline(rs.getTimestamp("deadline"));
        activity.setMaxParticipants(rs.getInt("max_participants"));
        
        // 处理apply_count列，如果不存在则使用默认值0
        try {
            activity.setApplyCount(rs.getInt("apply_count"));
        } catch (SQLException e) {
            activity.setApplyCount(0);
        }
        
        activity.setScope(rs.getString("scope"));
        activity.setType(rs.getString("type"));

        // 处理审核相关字段
        try {
            activity.setAuditOpinion(rs.getString("audit_opinion"));
        } catch (SQLException e) {
            activity.setAuditOpinion(null);
        }
        
        try {
            activity.setAuditorId(rs.getInt("auditor_id"));
        } catch (SQLException e) {
            activity.setAuditorId(0);
        }
        
        try {
            activity.setAuditTime(rs.getTimestamp("audit_time"));
        } catch (SQLException e) {
            activity.setAuditTime(null);
        }

        // 关联信息
        activity.setPublisherName(rs.getString("publisher_name"));
        activity.setClubname(rs.getString("clubname"));
    }

    /**
     * 检查活动是否已满
     */
    public boolean isActivityFull(int activityId) {
        // 参数验证
        if (activityId <= 0) {
            return false;
        }
        
        Connection conn = null;
PreparedStatement pstmt = null;
        ResultSet rs = null;  // 添加rs变量声明
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT max_participants, apply_count FROM activity WHERE activity_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                int maxParticipants = rs.getInt("max_participants");
                int applyCount = rs.getInt("apply_count");
                return applyCount >= maxParticipants;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return false;
    }

    /**
     * 导出活动数据到Excel
     */
    public boolean exportActivitiesToExcel(String filePath) {
        // 参数验证
        if (filePath == null || filePath.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "文件路径不能为空", "参数错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // 这里可以添加Excel导出的具体实现
        // 由于Excel导出功能较复杂，这里先返回false表示功能暂未实现
        JOptionPane.showMessageDialog(null, "Excel导出功能暂未实现", "功能提示", JOptionPane.INFORMATION_MESSAGE);
        return false;
    }

    /**
     * 获取最近的活动
     */
    public List<Activity> getRecentActivities(int limit) {
        // 参数验证
        if (limit <= 0) {
            limit = 10; // 默认显示10条
        }
        
        Connection conn = null;
        PreparedStatement pstmt = null;
ResultSet rs = null;
        List<Activity> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.*, u.username as publisher_name, u.clubname " +
                    "FROM activity a LEFT JOIN user u ON a.publisher_id = u.userid " +
                    "ORDER BY a.create_time DESC LIMIT ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, limit);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Activity activity = new Activity();
                setActivityFromResultSet(rs, activity);
list.add(activity);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 获取社团待审核活动
     */
    public List<Activity> getClubPendingActivities(int clubUserId) {
        // 参数验证
        if (clubUserId <= 0) {
            throw new IllegalArgumentException("社团用户ID必须大于0");
        }
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Activity> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.*, u.username as publisher_name, u.clubname " +
                    "FROM activity a LEFT JOIN user u ON a.publisher_id = u.userid " +
                    "WHERE a.publisher_id = ? AND a.status = '待审核' " +
                    "ORDER BY a.create_time DESC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clubUserId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Activity activity = new Activity();
                setActivityFromResultSet(rs, activity);
                list.add(activity);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("获取社团待审核活动失败，社团用户ID：" + clubUserId + "，错误信息：" + e.getMessage());
        } finally {
            DBUtil.close(conn, pstmt, rs);
}
        return list;
    }

    /**
     * 获取热门活动（按报名人数）
     */
    public List<Activity> getPopularActivities(int limit) {
        // 参数验证
        if (limit <= 0) {
            limit = 10; // 默认显示10条
        }
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Activity> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.*, u.username as publisher_name, u.clubname " +
                    "FROM activity a LEFT JOIN user u ON a.publisher_id = u.userid " +
                    "ORDER BY a.apply_count DESC, a.create_time DESC LIMIT ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, limit);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Activity activity = new Activity();
                setActivityFromResultSet(rs, activity);
                list.add(activity);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 获取活动类型统计
     */
    public Map<String, Integer> getActivityTypeStatistics() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<String, Integer> statistics = new java.util.HashMap<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT type, COUNT(*) as count FROM activity GROUP BY type";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String type = rs.getString("type");
                int count = rs.getInt("count");
                statistics.put(type, count);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return statistics;
    }

    /**
     * 获取活动状态统计
     */
    public Map<String, Integer> getActivityStatusStatistics() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<String, Integer> statistics = new java.util.HashMap<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT status, COUNT(*) as count FROM activity GROUP BY status";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String status = rs.getString("status");
                int count = rs.getInt("count");
                statistics.put(status, count);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return statistics;
    }

    /**
     * 检查用户是否有权限管理活动
     */
    public boolean hasPermissionToManage(int activityId, int userId, String userType) {
        // 参数验证
        if (activityId <= 0 || userId <= 0 || userType == null) {
            return false;
        }
        
        // 管理员有所有权限
        if ("管理员".equals(userType)) {
            return true;
        }
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT publisher_id FROM activity WHERE activity_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                int publisherId = rs.getInt("publisher_id");
                // 发布者可以管理自己的活动
                return publisherId == userId;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return false;
    }

    /**
     * 获取活动总数
     */
    public int getTotalActivityCount() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) as count FROM activity";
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
     * 获取今日新增活动数
     */
    public int getTodayActivityCount() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) as count FROM activity WHERE DATE(create_time) = CURDATE()";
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
     * 根据状态获取活动数量
     */
    public int getActivityCountByStatus(String status) {
        // 参数验证
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("状态不能为空");
        }
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) as count FROM activity WHERE status = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("获取活动状态统计失败，状态：" + status + "，错误信息：" + e.getMessage());
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 0;
    }

    /**
     * 检查时间冲突
     */
    public boolean hasTimeConflict(int publisherId, java.sql.Timestamp startTime, java.sql.Timestamp endTime, Integer excludeActivityId) {
        // 参数验证
        if (publisherId <= 0 || startTime == null || endTime == null) {
            return false;
        }
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) as count FROM activity " +
                "WHERE publisher_id = ? " +
                "AND status IN ('待审核', '报名中', '进行中') " +
                "AND ((activity_time BETWEEN ? AND ?) OR " +
                "(DATE_ADD(activity_time, INTERVAL 2 HOUR) BETWEEN ? AND ?))"
            );
            
            if (excludeActivityId != null && excludeActivityId > 0) {
                sql.append(" AND activity_id != ?");
            }
            
            pstmt = conn.prepareStatement(sql.toString());
            int paramIndex = 1;
            pstmt.setInt(paramIndex++, publisherId);
            pstmt.setTimestamp(paramIndex++, startTime);
            pstmt.setTimestamp(paramIndex++, endTime);
            pstmt.setTimestamp(paramIndex++, startTime);
            pstmt.setTimestamp(paramIndex++, endTime);
            
            if (excludeActivityId != null && excludeActivityId > 0) {
                pstmt.setInt(paramIndex++, excludeActivityId);
            }
            
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return false;
    }

    /**
     * 检查地点时间冲突
     */
    public boolean hasLocationTimeConflict(String location, java.sql.Timestamp startTime, java.sql.Timestamp endTime, Integer excludeActivityId) {
        // 参数验证
        if (location == null || location.trim().isEmpty() || startTime == null || endTime == null) {
            return false;
        }
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) as count FROM activity " +
                "WHERE location = ? " +
                "AND status IN ('待审核', '报名中', '进行中') " +
                "AND ((activity_time BETWEEN ? AND ?) OR " +
                "(DATE_ADD(activity_time, INTERVAL 2 HOUR) BETWEEN ? AND ?))"
            );
            
            if (excludeActivityId != null && excludeActivityId > 0) {
                sql.append(" AND activity_id != ?");
            }
            
            pstmt = conn.prepareStatement(sql.toString());
            int paramIndex = 1;
            pstmt.setString(paramIndex++, location.trim());
            pstmt.setTimestamp(paramIndex++, startTime);
            pstmt.setTimestamp(paramIndex++, endTime);
            pstmt.setTimestamp(paramIndex++, startTime);
            pstmt.setTimestamp(paramIndex++, endTime);
            
            if (excludeActivityId != null && excludeActivityId > 0) {
                pstmt.setInt(paramIndex++, excludeActivityId);
            }
            
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return false;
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
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 获取用户参与的活动
     */
    public List<Activity> getUserParticipatedActivities(int userId) {
        // 参数验证
        if (userId <= 0) {
            throw new IllegalArgumentException("用户ID必须大于0");
        }
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Activity> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.*, u.username as publisher_name, u.clubname " +
                    "FROM activity a " +
                    "LEFT JOIN user u ON a.publisher_id = u.userid " +
                    "WHERE a.activity_id IN (SELECT activity_id FROM apply WHERE user_id = ? AND apply.status = '已通过') " +
                    "ORDER BY a.activity_time DESC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Activity activity = new Activity();
                setActivityFromResultSet(rs, activity);
                list.add(activity);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("获取用户参与活动失败，用户ID：" + userId + "，错误信息：" + e.getMessage());
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 获取活动报名人数
     */
    public int getApplyCount(int activityId) {
        // 参数验证
        if (activityId <= 0) {
            throw new IllegalArgumentException("活动ID必须大于0");
        }
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT apply_count FROM activity WHERE activity_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("apply_count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("获取活动报名人数失败，活动ID：" + activityId + "，错误信息：" + e.getMessage());
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 0;
    }

    /**
     * 增加活动报名人数
     */
    public boolean increaseApplyCount(int activityId) {
        // 参数验证
        if (activityId <= 0) {
            throw new IllegalArgumentException("活动ID必须大于0");
        }
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE activity SET apply_count = apply_count + 1 WHERE activity_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("增加活动报名人数失败，活动ID：" + activityId + "，错误信息：" + e.getMessage());
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return false;
    }

    /**
     * 减少活动报名人数
     */
    public boolean decreaseApplyCount(int activityId) {
        // 参数验证
        if (activityId <= 0) {
            throw new IllegalArgumentException("活动ID必须大于0");
        }
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE activity SET apply_count = GREATEST(apply_count - 1, 0) WHERE activity_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("减少活动报名人数失败，活动ID：" + activityId + "，错误信息：" + e.getMessage());
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return false;
    }
}