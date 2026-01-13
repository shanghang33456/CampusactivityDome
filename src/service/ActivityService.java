package service;

import entity.Activity;
import dao.ActivityDao;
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

public class ActivityService {
    private ActivityDao activityDao = new ActivityDao();

    /**
     * 发布新活动
     */
    public boolean publishActivity(Activity activity) {
        // 验证活动信息
        if (!validateActivity(activity)) {
            return false;
        }

        // 检查时间冲突
        if (hasTimeConflict(activity.getPublisherId(), activity.getActivityTime(), activity.getActivityId())) {
            JOptionPane.showMessageDialog(null, "该时间段已有其他活动安排，请选择其他时间！",
                    "时间冲突", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // 检查地点时间冲突
        if (hasLocationTimeConflict(activity.getLocation(), activity.getActivityTime(), activity.getActivityId())) {
            JOptionPane.showMessageDialog(null, "该地点在该时间段已被其他活动占用，请选择其他地点或时间！",
                    "地点冲突", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // 检查报名截止时间是否合理
        if (activity.getDeadline().after(activity.getActivityTime())) {
            JOptionPane.showMessageDialog(null, "报名截止时间不能晚于活动开始时间！",
                    "时间设置错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // 设置默认状态
        if (activity.getStatus() == null || activity.getStatus().trim().isEmpty()) {
            activity.setStatus("待审核");
        }

        return activityDao.addActivity(activity);
    }

    /**
     * 根据ID获取活动
     */
    public Activity getActivityById(int activityId) {
        return activityDao.getActivityById(activityId);
    }

    /**
     * 更新活动信息
     */
    public boolean updateActivity(Activity activity) {
        if (!validateActivity(activity)) {
            return false;
        }

        // 检查时间冲突（排除当前活动）
        if (hasTimeConflict(activity.getPublisherId(), activity.getActivityTime(), activity.getActivityId())) {
            JOptionPane.showMessageDialog(null, "该时间段已有其他活动安排，请选择其他时间！",
                    "时间冲突", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // 检查地点时间冲突（排除当前活动）
        if (hasLocationTimeConflict(activity.getLocation(), activity.getActivityTime(), activity.getActivityId())) {
            JOptionPane.showMessageDialog(null, "该地点在该时间段已被其他活动占用，请选择其他地点或时间！",
                    "地点冲突", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return activityDao.updateActivity(activity);
    }

    /**
     * 删除活动
     */
    public boolean deleteActivity(int activityId) {
        int result = JOptionPane.showConfirmDialog(null,
                "确定要删除此活动吗？此操作将同时删除相关的报名、签到和回顾数据！",
                "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
return activityDao.deleteActivity(activityId);
        }
        return false;
    }

    /**
     * 获取用户发布的活动列表
     */
    public List<Activity> getActivitiesByUser(int userId, String status) {
        return activityDao.getActivitiesByUser(userId, status);
    }

    /**
     * 搜索用户活动
     */
    public List<Activity> searchUserActivities(int userId, String keyword, String status) {
        return activityDao.searchUserActivities(userId, keyword, status);
    }

    /**
     * 获取所有活动（管理员用）
     */
    public List<Activity> getAllActivities() {
        return activityDao.getAllActivities();
    }

    /**
     * 获取可报名活动列表
     */
    public List<Activity> getAvailableActivities() {
        return activityDao.getAvailableActivities();
    }

    /**
     * 搜索活动
     */
    public List<Activity> searchActivities(String keyword, String status, String type) {
        return activityDao.searchActivities(keyword, status, type);
    }

    /**
     * 更新活动状态
     */
    public boolean updateActivityStatus(int activityId, String status) {
        return activityDao.updateActivityStatus(activityId, status);
    }

    /**
     * 批量更新活动状态
     */
public boolean batchUpdateActivityStatus(int[] activityIds, String status) {
        return activityDao.batchUpdateActivityStatus(activityIds, status);
    }

    /**
     * 获取活动统计信息
     */
    public int getActivityCountByStatus(String status) {
        return activityDao.getActivityCountByStatus(status);
    }

    /**
     * 获取用户参与的活动
     */
    public List<Activity> getUserParticipatedActivities(int userId) {
        return activityDao.getUserParticipatedActivities(userId);
    }

    /**
     * 获取社团待审核活动
     */
    public List<Activity> getClubPendingActivities(int clubUserId) {
        return activityDao.getClubPendingActivities(clubUserId);
    }

    /**
     * 增加活动报名人数
     */
    public boolean increaseApplyCount(int activityId) {
        return activityDao.increaseApplyCount(activityId);
    }

    /**
     * 减少活动报名人数
     */
    public boolean decreaseApplyCount(int activityId) {
        return activityDao.decreaseApplyCount(activityId);
    }

    /**
     * 获取活动报名人数
     */
    public int getApplyCount(int activityId) {
        return activityDao.getApplyCount(activityId);
    }

    /**
     * 检查活动是否已满
     */
    public boolean isActivityFull(int activityId) {
        return activityDao.isActivityFull(activityId);
    }

    /**
     * 导出活动数据到Excel
     */
    public boolean exportActivitiesToExcel(String filePath) {
        return activityDao.exportActivitiesToExcel(filePath);
    }

    /**
     * 获取最近的活动
     */
    public List<Activity> getRecentActivities(int limit) {
        return activityDao.getRecentActivities(limit);
    }

    /**
     * 获取热门活动（按报名人数）
     */
    public List<Activity> getPopularActivities(int limit) {
        return activityDao.getPopularActivities(limit);
    }

    /**
     * 获取活动类型统计
     */
    public Map<String, Integer> getActivityTypeStatistics() {
        return activityDao.getActivityTypeStatistics();
    }

    /**
     * 获取活动状态统计
     */
    public Map<String, Integer> getActivityStatusStatistics() {
        return activityDao.getActivityStatusStatistics();
    }

    /**
     * 检查用户是否有权限管理活动
     */
    public boolean hasPermissionToManage(int activityId, int userId, String userType) {
        return activityDao.hasPermissionToManage(activityId, userId, userType);
    }

    /**
     * 获取活动总数
     */
    public int getTotalActivityCount() {
        return activityDao.getTotalActivityCount();
    }

    /**
     * 获取今日新增活动数
     */
    public int getTodayActivityCount() {
        return activityDao.getTodayActivityCount();
    }

    /**
     * 审核活动
     */
    public boolean auditActivity(int activityId, String status, String opinion, int auditorId) {
        if (status.equals("报名中") || status.equals("已驳回")) {
            // 设置默认审核意见
            if (opinion == null || opinion.trim().isEmpty()) {
                if (status.equals("报名中")) {
                    opinion = "审核通过";
                } else {
                    opinion = "审核驳回";
                }
            }
            return activityDao.updateActivityStatusWithAudit(activityId, status, opinion, auditorId);
        }
        return false;
    }

    /**
     * 批量审核活动
     */
    public boolean batchAuditActivities(int[] activityIds, String status, String opinion, int auditorId) {
        if (status.equals("报名中") || status.equals("已驳回")) {
            // 设置默认审核意见
            if (opinion == null || opinion.trim().isEmpty()) {
                if (status.equals("报名中")) {
                    opinion = "批量审核通过";
                } else {
                    opinion = "批量审核驳回";
                }
            }
            return activityDao.batchUpdateActivityStatusWithAudit(activityIds, status, opinion, auditorId);
        }
        return false;
    }

    /**
     * 检查活动是否可报名
     */
    public boolean isActivityAvailableForApply(int activityId) {
        Activity activity = activityDao.getActivityById(activityId);
        if (activity == null) {
            return false;
        }

        // 检查活动状态
        if (!"报名中".equals(activity.getStatus())) {
            return false;
        }

        // 检查报名截止时间
        if (activity.getDeadline().before(new Date())) {
            return false;
        }

        // 检查是否已满
        if (activityDao.isActivityFull(activityId)) {
            return false;
        }

        return true;
    }

    /**
* 获取活动报名率
     */
    public double getActivityApplyRate(int activityId) {
        Activity activity = activityDao.getActivityById(activityId);
        if (activity == null || activity.getMaxParticipants() <= 0) {
            return 0.0;
        }

        int applyCount = activity.getApplyCount();
        return (double) applyCount / activity.getMaxParticipants() * 100;
    }

    /**
     * 获取即将开始的活动
     */
    public List<Activity> getUpcomingActivities(int limit) {
        java.sql.Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Activity> list = new java.util.ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.*, u.username as publisher_name, u.clubname " +
                    "FROM activity a LEFT JOIN user u ON a.publisher_id = u.userid " +
                    "WHERE a.status = '报名中' AND a.activity_time > NOW() " +
                    "ORDER BY a.activity_time ASC LIMIT ?";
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
     * 获取已结束的活动
     */
    public List<Activity> getFinishedActivities(int limit) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Activity> list = new java.util.ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.*, u.username as publisher_name, u.clubname " +
                    "FROM activity a LEFT JOIN user u ON a.publisher_id = u.userid " +
                    "WHERE a.status = '已结束' " +
                    "ORDER BY a.activity_time DESC LIMIT ?";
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
     * 获取活动时间冲突检查
     */
    public boolean hasTimeConflict(int publisherId, Date activityTime, Integer excludeActivityId) {
        return activityDao.hasTimeConflict(publisherId,
                new java.sql.Timestamp(activityTime.getTime()),
                new java.sql.Timestamp(activityTime.getTime() + 2 * 60 * 60 * 1000), // 假设活动持续2小时
                excludeActivityId);
    }

    /**
     * 获取活动地点时间冲突检查
     */
    public boolean hasLocationTimeConflict(String location, Date activityTime, Integer excludeActivityId) {
        return activityDao.hasLocationTimeConflict(location,
                new java.sql.Timestamp(activityTime.getTime()),
                new java.sql.Timestamp(activityTime.getTime() + 2 * 60 * 60 * 1000), // 假设活动持续2小时
                excludeActivityId);
    }

    /**
     * 获取活动提醒（即将开始的活动）
     */
    public List<Activity> getActivityReminders(int userId, int daysBefore) {
        java.sql.Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Activity> list = new java.util.ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT DISTINCT a.*, u.username as publisher_name, u.clubname " +
                    "FROM activity a " +
                    "LEFT JOIN user u ON a.publisher_id = u.userid " +
                    "LEFT JOIN apply ap ON a.activity_id = ap.activity_id " +
                    "WHERE (a.publisher_id = ? OR ap.user_id = ?) " +
                    "AND a.status = '报名中' " +
                    "AND a.activity_time BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL ? DAY) " +
                    "AND ap.audit_status = '通过' " +
                    "ORDER BY a.activity_time ASC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, userId);
            pstmt.setInt(3, daysBefore);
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
     * 获取社团用户发布的活动数量
     */
    public int getActivityCountByClub(int clubUserId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM activity WHERE publisher_id = ?";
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
     * 获取社团用户发布的活动数量
     */
    public int getMyActivitiesCount(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM activity WHERE publisher_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "获取活动数量失败：" + e.getMessage(), 
                    "数据库错误", JOptionPane.ERROR_MESSAGE);
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 0;
    }

    /**
     * 测试数据库连接
     */
    public boolean testConnection() {
        return activityDao.testConnection();
    }

    /**
     * 验证活动信息
     */
    private boolean validateActivity(Activity activity) {
        if (activity.getActivityName() == null || activity.getActivityName().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "活动名称不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (activity.getActivityName().length() < 2 || activity.getActivityName().length() > 100) {
            JOptionPane.showMessageDialog(null, "活动名称长度必须在2-100个字符之间！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (activity.getActivityTime() == null) {
            JOptionPane.showMessageDialog(null, "活动时间不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (activity.getActivityTime().before(new Date())) {
            JOptionPane.showMessageDialog(null, "活动时间不能早于当前时间！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (activity.getLocation() == null || activity.getLocation().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "活动地点不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (activity.getMaxParticipants() <= 0) {
            JOptionPane.showMessageDialog(null, "活动人数上限必须大于0！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (activity.getDeadline() == null) {
            JOptionPane.showMessageDialog(null, "报名截止时间不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (activity.getDeadline().after(activity.getActivityTime())) {
            JOptionPane.showMessageDialog(null, "报名截止时间不能晚于活动开始时间！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (activity.getContent() == null || activity.getContent().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "活动内容不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (activity.getType() == null || activity.getType().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "活动类型不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (activity.getScope() == null || activity.getScope().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "活动范围不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    /**
     * 获取社团总报名人数
     */
    public int getApplyCountByClub(int clubUserId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM apply a " +
                    "JOIN activity act ON a.activity_id = act.activity_id " +
                    "WHERE act.publisher_id = ? AND a.audit_status = '通过'";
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
     * 从ResultSet设置Activity对象
     */
    private void setActivityFromResultSet(java.sql.ResultSet rs, Activity activity) throws java.sql.SQLException {
        activity.setActivityId(rs.getInt("activity_id"));
        activity.setPublisherId(rs.getInt("publisher_id"));
        activity.setActivityName(rs.getString("activity_name"));
        activity.setActivityTime(rs.getTimestamp("activity_time"));
        activity.setLocation(rs.getString("location"));
        activity.setContent(rs.getString("content"));
        activity.setRichContent(rs.getString("rich_content"));
        
        // 新增图片字段设置
        try {
            activity.setImagePath(rs.getString("image_path"));
        } catch (SQLException e) {
            // 如果image_path列不存在，使用默认值null
            activity.setImagePath(null);
        }
        
        try {
            activity.setImageName(rs.getString("image_name"));
        } catch (SQLException e) {
            // 如果image_name列不存在，使用默认值null
            activity.setImageName(null);
        }
        
        try {
            activity.setImageSize(rs.getLong("image_size"));
        } catch (SQLException e) {
            // 如果image_size列不存在，使用默认值0
            activity.setImageSize(0);
        }
        
        activity.setStatus(rs.getString("status"));
        activity.setCreateTime(rs.getTimestamp("create_time"));
        activity.setDeadline(rs.getTimestamp("deadline"));
        activity.setMaxParticipants(rs.getInt("max_participants"));
        
        // 处理apply_count列，如果不存在则使用默认值0
        try {
            activity.setApplyCount(rs.getInt("apply_count"));
        } catch (SQLException e) {
            // 如果apply_count列不存在，使用默认值0
            activity.setApplyCount(0);
        }
        
        activity.setScope(rs.getString("scope"));
        activity.setType(rs.getString("type"));

        // 处理审核相关字段
        try {
            activity.setAuditOpinion(rs.getString("audit_opinion"));
        } catch (SQLException e) {
            // 如果audit_opinion列不存在，使用默认值null
            activity.setAuditOpinion(null);
        }
        
        try {
            activity.setAuditorId(rs.getInt("auditor_id"));
        } catch (SQLException e) {
            // 如果auditor_id列不存在，使用默认值0
            activity.setAuditorId(0);
        }
        
        try {
            activity.setAuditTime(rs.getTimestamp("audit_time"));
        } catch (SQLException e) {
            // 如果audit_time列不存在，使用默认值null
            activity.setAuditTime(null);
        }

        // 关联信息
        activity.setPublisherName(rs.getString("publisher_name"));
        activity.setClubname(rs.getString("clubname"));
    }

    /**
     * 获取简单活动统计信息
     */
    public Map<String, Object> getSimpleActivityStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 获取基本统计信息
        stats.put("totalActivities", getTotalActivityCount());
        stats.put("todayActivities", getTodayActivityCount());
        stats.put("pendingActivities", getActivityCountByStatus("待审核"));
        stats.put("approvedActivities", getActivityCountByStatus("报名中"));
        stats.put("finishedActivities", getActivityCountByStatus("已结束"));
        
        // 获取活动类型分布
        Map<String, Integer> typeStats = getActivityTypeStatistics();
        stats.put("typeDistribution", typeStats);
        
        // 获取活动状态分布
        Map<String, Integer> statusStats = getActivityStatusStatistics();
        stats.put("statusDistribution", statusStats);
        
        return stats;
    }
}