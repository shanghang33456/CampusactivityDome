package service;

import entity.Apply;
import dao.ApplyDao;
import dao.ActivityDao; // 添加ActivityDao导入
import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import javax.swing.JOptionPane;

public class ApplyService {
    private ApplyDao applyDao = new ApplyDao();
    private ActivityDao activityDao = new ActivityDao(); // 添加ActivityDao实例

    /**
     * 提交报名申请
     */
    public boolean submitApply(Apply apply) {
        // 验证报名信息
        if (!validateApply(apply)) {
            return false;
        }

        // 检查是否已经报过名
        if (applyDao.hasUserApplied(apply.getUserId(), apply.getActivityId())) {
            JOptionPane.showMessageDialog(null, "您已经报名过此活动了！", "重复报名", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // 检查活动是否可报名
        if (!isActivityAvailableForApply(apply.getActivityId())) {
            JOptionPane.showMessageDialog(null, "该活动目前不可报名，可能已截止或已满！", "报名失败", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // 设置默认状态
        if (apply.getAuditStatus() == null || apply.getAuditStatus().trim().isEmpty()) {
            apply.setAuditStatus("待审核");
        }

        // 设置报名时间
        apply.setApplyTime(new Date());

        return applyDao.addApply(apply);
    }

    /**
     * 根据ID获取报名记录
     */
    public Apply getApplyById(int applyId) {
        return applyDao.getApplyById(applyId);
    }

    /**
     * 更新报名信息
     */
    public boolean updateApply(Apply apply) {
        if (!validateApply(apply)) {
            return false;
        }

        return applyDao.updateApply(apply);
    }

    /**
     * 删除报名记录
     */
    public boolean deleteApply(int applyId) {
        int result = JOptionPane.showConfirmDialog(null,
                "确定要删除此报名记录吗？此操作不可恢复！",
                "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            return applyDao.deleteApply(applyId);
        }
        return false;
    }

    /**
     * 获取用户的所有报名记录
     */
    public List<Apply> getAppliesByUser(int userId) {
        return applyDao.getAppliesByUser(userId);
    }

    /**
     * 获取活动的所有报名记录
     */
    public List<Apply> getAppliesByActivity(int activityId) {
        return applyDao.getAppliesByActivity(activityId);
    }

    /**
     * 获取所有报名记录（管理员用）
     */
    public List<Apply> getAllApplies() {
        return applyDao.getAllApplies();
    }

    /**
     * 搜索报名记录
     */
    public List<Apply> searchApplies(String keyword, String status, String activityName, String userName) {
        return applyDao.searchApplies(keyword, status, activityName, userName);
    }

    /**
     * 审核报名
     */
    public boolean auditApply(int applyId, String status, String opinion, int auditorId) {
        if (status.equals("通过") || status.equals("驳回")) {
            boolean result = applyDao.updateAuditStatus(applyId, status, opinion, auditorId);
            if (result) {
                // 如果审核通过，增加活动报名人数
                if (status.equals("通过")) {
                    Apply apply = applyDao.getApplyById(applyId);
                    if (apply != null) {
                        activityDao.increaseApplyCount(apply.getActivityId()); // 修改为activityDao
                    }
                }
                return true;
            }
        }
        return false;
    }

    /**
     * 批量审核报名（增强版）
     */
    public boolean batchAuditApplies(int[] applyIds, String status, String opinion, int auditorId) {
        if (applyIds == null || applyIds.length == 0) {
            JOptionPane.showMessageDialog(null, "请选择要审核的报名记录！", "输入错误", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    
        if (!"通过".equals(status) && !"驳回".equals(status)) {
            JOptionPane.showMessageDialog(null, "审核状态必须是'通过'或'驳回'！", "输入错误", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    
        // 设置默认审核意见
        if (opinion == null || opinion.trim().isEmpty()) {
            opinion = "批量" + status + "审核";
        }
    
        boolean result = applyDao.batchUpdateAuditStatus(applyIds, status, opinion, auditorId);
        if (result) {
            // 如果审核通过，增加活动报名人数
            if (status.equals("通过")) {
                for (int applyId : applyIds) {
                    Apply apply = applyDao.getApplyById(applyId);
                    if (apply != null) {
                        activityDao.increaseApplyCount(apply.getActivityId());
                    }
                }
            }
            
            // 记录批量审核日志
            System.out.println("批量审核完成: " + applyIds.length + " 条记录，状态: " + status);
        }
        return result;
    }

    /**
     * 获取批量审核统计信息
     */
    public Map<String, Object> getBatchAuditStatistics(int[] applyIds) {
        Map<String, Object> stats = new HashMap<>();
    
        if (applyIds == null || applyIds.length == 0) {
            return stats;
        }
        
        int total = applyIds.length;
        int validCount = 0;
        int pendingCount = 0;
        
        for (int applyId : applyIds) {
            Apply apply = applyDao.getApplyById(applyId);
            if (apply != null) {
                validCount++;
                if ("待审核".equals(apply.getAuditStatus())) {
                    pendingCount++;
                }
            }
        }
        
        stats.put("total", total);
        stats.put("validCount", validCount);
        stats.put("pendingCount", pendingCount);
        stats.put("invalidCount", total - validCount);
        
        return stats;
    }

    /**
     * 验证批量审核的报名记录
     */
    public List<Apply> validateBatchAuditApplies(int[] applyIds) {
        List<Apply> validApplies = new ArrayList<>();
    
        if (applyIds == null || applyIds.length == 0) {
            return validApplies;
        }
        
        for (int applyId : applyIds) {
            Apply apply = applyDao.getApplyById(applyId);
            if (apply != null && "待审核".equals(apply.getAuditStatus())) {
                validApplies.add(apply);
            }
        }
        
        return validApplies;
    }

    /**
     * 获取报名统计信息
     */
    public int getApplyCountByStatus(String status) {
        return applyDao.getApplyCountByStatus(status);
    }

    /**
     * 检查用户是否已报名活动
     */
    public boolean hasUserApplied(int userId, int activityId) {
        return applyDao.hasUserApplied(userId, activityId);
    }

    /**
     * 获取用户对活动的报名记录
     */
    public Apply getUserApplyForActivity(int userId, int activityId) {
        return applyDao.getUserApplyForActivity(userId, activityId);
    }

    /**
     * 获取活动的报名人数
     */
    public int getActivityApplyCount(int activityId) {
        return applyDao.getActivityApplyCount(activityId);
    }

    /**
     * 获取活动已通过审核的报名人数
     */
    public int getApprovedApplyCount(int activityId) {
        return applyDao.getApprovedApplyCount(activityId);
    }

    /**
     * 获取待审核的报名记录
     */
    public List<Apply> getPendingApplies(int activityId) {
        return applyDao.getPendingApplies(activityId);
    }
/**
     * 获取用户最近的报名记录
     */
    public List<Apply> getRecentAppliesByUser(int userId, int limit) {
        return applyDao.getRecentAppliesByUser(userId, limit);
    }

    /**
     * 导出报名数据到Excel
     */
    public boolean exportAppliesToExcel(String filePath, int activityId) {
        return applyDao.exportAppliesToExcel(filePath, activityId);
    }

    /**
     * 获取报名类型统计
     */
    public Map<String, Integer> getApplyStatusStatistics(int activityId) {
        return applyDao.getApplyStatusStatistics(activityId);
    }

    /**
     * 获取报名总数
     */
    public int getTotalApplyCount() {
        return applyDao.getTotalApplyCount();
    }

    /**
     * 获取今日新增报名数
     */
    public int getTodayApplyCount() {
        return applyDao.getTodayApplyCount();
    }

    /**
     * 获取用户报名数
     */
    public int getUserApplyCount(int userId) {
        return applyDao.getUserApplyCount(userId);
    }



    /**
     * 取消报名
     */
    public boolean cancelApply(int applyId) {
        Apply apply = applyDao.getApplyById(applyId);
        if (apply == null) {
            JOptionPane.showMessageDialog(null, "报名记录不存在！", "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        int result = JOptionPane.showConfirmDialog(null,
                "确定要取消此报名吗？",
                "确认取消", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            boolean success = applyDao.updateAuditStatus(applyId, "已取消", "用户主动取消", 0);
            if (success && "通过".equals(apply.getAuditStatus())) {
                // 如果之前是已通过状态，减少活动报名人数
                activityDao.decreaseApplyCount(apply.getActivityId()); // 修改为activityDao
            }
            return success;
        }
        return false;
    }

    /**
     * 重新报名
     */
    public boolean reapply(int applyId) {
        Apply apply = applyDao.getApplyById(applyId);
        if (apply == null) {
            JOptionPane.showMessageDialog(null, "报名记录不存在！", "错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // 检查活动是否可报名
        if (!isActivityAvailableForApply(apply.getActivityId())) {
            JOptionPane.showMessageDialog(null, "该活动目前不可报名！", "报名失败", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return applyDao.updateAuditStatus(applyId, "待审核", "重新报名", 0);
    }

    /**
     * 获取报名成功率（用户维度）
     */
    public double getApplySuccessRate(int userId) {
        int totalApplies = applyDao.getUserApplyCount(userId);
        if (totalApplies == 0) {
            return 0.0;
        }

        // 修复：使用正确的方法名，需要先获取用户的所有报名记录，然后筛选通过状态的
        List<Apply> userApplies = applyDao.getAppliesByUser(userId);
        int approvedApplies = 0;
        for (Apply apply : userApplies) {
            if ("通过".equals(apply.getAuditStatus())) {
                approvedApplies++;
            }
        }
        
        return (double) approvedApplies / totalApplies * 100;
    }

    /**
     * 获取活动的报名通过率
     */
    public double getActivityApplyPassRate(int activityId) {
        int totalApplies = applyDao.getActivityApplyCount(activityId);
        if (totalApplies == 0) {
            return 0.0;
        }

        int approvedApplies = applyDao.getApprovedApplyCount(activityId);
        return (double) approvedApplies / totalApplies * 100;
    }

    /**
     * 获取用户活跃度（基于报名次数）
     */
    public int getUserActivityLevel(int userId) {
        int applyCount = applyDao.getUserApplyCount(userId);
        if (applyCount >= 10) return 5; // 非常活跃
        else if (applyCount >= 6) return 4; // 活跃
        else if (applyCount >= 3) return 3; // 一般
        else if (applyCount >= 1) return 2; // 较少
        else return 1; // 不活跃
    }

    /**
     * 检查活动是否可报名
     */
    public boolean isActivityAvailableForApply(int activityId) {
        // 这里需要调用ActivityService来检查活动状态
        // 暂时返回true，实际应用中需要实现此逻辑
        return true;
    }

    /**
     * 获取热门活动（按报名人数）
     */
    public List<Map<String, Object>> getPopularActivities(int limit) {
        java.sql.Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Map<String, Object>> list = new java.util.ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.activity_id, a.activity_name, COUNT(ap.apply_id) as apply_count " +
                    "FROM activity a " +
                    "LEFT JOIN apply ap ON a.activity_id = ap.activity_id " +
                    "WHERE a.status = '报名中' AND a.deadline > NOW() " +
                    "GROUP BY a.activity_id, a.activity_name " +
                    "ORDER BY apply_count DESC, a.create_time DESC " +
                    "LIMIT ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, limit);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> activity = new java.util.HashMap<>();
                activity.put("activityId", rs.getInt("activity_id"));
                activity.put("activityName", rs.getString("activity_name"));
                activity.put("applyCount", rs.getInt("apply_count"));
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
     * 获取用户的报名趋势
     */
    public Map<String, Integer> getUserApplyTrend(int userId, int days) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<String, Integer> trend = new java.util.HashMap<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT DATE(apply_time) as apply_date, COUNT(*) as count " +
                    "FROM apply " +
                    "WHERE user_id = ? AND apply_time >= DATE_SUB(CURDATE(), INTERVAL ? DAY) " +
                    "GROUP BY DATE(apply_time) " +
                    "ORDER BY apply_date";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, days);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                trend.put(rs.getString("apply_date"), rs.getInt("count"));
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
        return applyDao.testConnection();
    }

    /**
     * 验证报名信息
     */
    private boolean validateApply(Apply apply) {
        if (apply.getStudentId() == null || apply.getStudentId().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "学号不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (apply.getStudentId().length() < 6 || apply.getStudentId().length() > 20) {
            JOptionPane.showMessageDialog(null, "学号长度必须在6-20个字符之间！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (apply.getStudentName() == null || apply.getStudentName().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "姓名不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (apply.getStudentName().length() < 2 || apply.getStudentName().length() > 50) {
            JOptionPane.showMessageDialog(null, "姓名长度必须在2-50个字符之间！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (apply.getPhone() != null && !apply.getPhone().trim().isEmpty()) {
            if (!apply.getPhone().matches("^1[3-9]\\d{9}$")) {
                JOptionPane.showMessageDialog(null, "手机号格式不正确！", "输入错误", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }

        if (apply.getEmail() != null && !apply.getEmail().trim().isEmpty()) {
            if (!apply.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
                JOptionPane.showMessageDialog(null, "邮箱格式不正确！", "输入错误", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }

        if (apply.getActivityId() <= 0) {
            JOptionPane.showMessageDialog(null, "活动ID不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (apply.getUserId() <= 0) {
            JOptionPane.showMessageDialog(null, "用户ID不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }


    /**
     * 获取社团的待审核报名数
     */
    public int getPendingAppliesCount(int clubUserId) {
        return applyDao.getPendingAppliesCount(clubUserId);
    }

    /**
     * 获取社团的所有待审核报名记录
     */
    public List<Apply> getPendingAppliesByClub(int clubUserId) {
        return applyDao.getPendingAppliesByClub(clubUserId);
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
     * 获取社团今日新增报名数
     */
    public int getClubTodayAppliesCount(int clubUserId) {
        return applyDao.getClubTodayAppliesCount(clubUserId);
    }

    /**
     * 获取社团的报名统计信息
     */
    public Map<String, Object> getClubApplyStatistics(int clubUserId) {
        return applyDao.getClubApplyStatistics(clubUserId);
    }

    /**
     * 获取社团热门活动（按报名人数）
     */
    public List<Map<String, Object>> getClubPopularActivities(int clubUserId, int limit) {
        return applyDao.getClubPopularActivities(clubUserId, limit);
    }


    /**
     * 获取社团报名趋势数据
     */
    public List<Map<String, Object>> getClubApplyTrend(int clubUserId, int days) {
        return applyDao.getClubApplyTrend(clubUserId, days);
    }

    /**
     * 导出社团报名数据到CSV文件
     */
    public boolean exportClubAppliesToCSV(String filePath, int clubUserId) {
        return applyDao.exportClubAppliesToCSV(filePath, clubUserId);
    }

}