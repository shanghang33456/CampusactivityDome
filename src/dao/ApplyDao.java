package dao;

import entity.Apply;
import util.DBUtil;
import javax.swing.*;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class ApplyDao {

    /**
     * 添加报名记录
     */
    public boolean addApply(Apply apply) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO apply (activity_id, user_id, student_id, student_name, " +
                    "phone, email, additional_info, apply_time, audit_status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), ?)";
pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, apply.getActivityId());
            pstmt.setInt(2, apply.getUserId());
            pstmt.setString(3, apply.getStudentId());
            pstmt.setString(4, apply.getStudentName());
            pstmt.setString(5, apply.getPhone());
            pstmt.setString(6, apply.getEmail());
            pstmt.setString(7, apply.getAdditionalInfo());
            pstmt.setString(8, apply.getAuditStatus());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "报名失败：" + e.getMessage(), "数据库错误", JOptionPane.ERROR_MESSAGE);
            return false;
} finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 根据ID获取报名记录
     */
    public Apply getApplyById(int applyId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Apply apply = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.*, u.username, u.clubname, act.activity_name, act.activity_time, act.location " +
                    "FROM apply a " +
                    "LEFT JOIN user u ON a.user_id = u.userid " +
                    "LEFT JOIN activity act ON a.activity_id = act.activity_id " +
                    "WHERE a.apply_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, applyId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                apply = new Apply();
                setApplyFromResultSet(rs, apply);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return apply;
    }

    /**
     * 更新报名信息
     */
    public boolean updateApply(Apply apply) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE apply SET student_id = ?, student_name = ?, phone = ?, " +
                    "email = ?, additional_info = ?, audit_status = ?, audit_time = NOW(), " +
                    "audit_opinion = ?, auditor_id = ? WHERE apply_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, apply.getStudentId());
            pstmt.setString(2, apply.getStudentName());
            pstmt.setString(3, apply.getPhone());
            pstmt.setString(4, apply.getEmail());
            pstmt.setString(5, apply.getAdditionalInfo());
            pstmt.setString(6, apply.getAuditStatus());
            pstmt.setString(7, apply.getAuditOpinion());
            pstmt.setInt(8, apply.getAuditorId());
            pstmt.setInt(9, apply.getApplyId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "更新报名信息失败：" + e.getMessage(), "数据库错误", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 删除报名记录
     */
    public boolean deleteApply(int applyId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM apply WHERE apply_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, applyId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "删除报名记录失败：" + e.getMessage(), "数据库错误", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 获取用户的所有报名记录
     */
    public List<Apply> getAppliesByUser(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Apply> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.*, u.username, u.clubname, act.activity_name, act.activity_time, act.location " +
                    "FROM apply a " +
                    "LEFT JOIN user u ON a.user_id = u.userid " +
                    "LEFT JOIN activity act ON a.activity_id = act.activity_id " +
                    "WHERE a.user_id = ? " +
                    "ORDER BY a.apply_time DESC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Apply apply = new Apply();
                setApplyFromResultSet(rs, apply);
                list.add(apply);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 获取活动的所有报名记录
     */
    public List<Apply> getAppliesByActivity(int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Apply> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.*, u.username, u.clubname, act.activity_name, act.activity_time, act.location " +
                    "FROM apply a " +
                    "LEFT JOIN user u ON a.user_id = u.userid " +
                    "LEFT JOIN activity act ON a.activity_id = act.activity_id " +
                    "WHERE a.activity_id = ? " +
                    "ORDER BY a.apply_time DESC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Apply apply = new Apply();
                setApplyFromResultSet(rs, apply);
                list.add(apply);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 获取所有报名记录（管理员用）
*/
    public List<Apply> getAllApplies() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Apply> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.*, u.username, u.clubname, act.activity_name, act.activity_time, act.location " +
                    "FROM apply a " +
                    "LEFT JOIN user u ON a.user_id = u.userid " +
                    "LEFT JOIN activity act ON a.activity_id = act.activity_id " +
                    "ORDER BY a.apply_time DESC";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Apply apply = new Apply();
                setApplyFromResultSet(rs, apply);
                list.add(apply);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }
    /**
     * 搜索报名记录
     */
    public List<Apply> searchApplies(String keyword, String status, String activityName, String userName) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Apply> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            StringBuilder sql = new StringBuilder(
                    "SELECT a.*, u.username, u.clubname, act.activity_name, act.activity_time, act.location " +
                            "FROM apply a " +
                            "LEFT JOIN user u ON a.user_id = u.userid " +
                            "LEFT JOIN activity act ON a.activity_id = act.activity_id " +
                            "WHERE 1=1"
            );

            if (keyword != null && !keyword.trim().isEmpty()) {
                sql.append(" AND (a.student_id LIKE ? OR a.student_name LIKE ? OR a.phone LIKE ?)");
            }
            if (status != null && !status.trim().isEmpty() && !status.equals("全部")) {
                sql.append(" AND a.audit_status = ?");
            }
            if (activityName != null && !activityName.trim().isEmpty()) {
                sql.append(" AND act.activity_name LIKE ?");
            }
            if (userName != null && !userName.trim().isEmpty()) {
                sql.append(" AND u.username LIKE ?");
            }
            sql.append(" ORDER BY a.apply_time DESC");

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
                Apply apply = new Apply();
                setApplyFromResultSet(rs, apply);
                list.add(apply);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 更新审核状态
     */
    public boolean updateAuditStatus(int applyId, String status, String opinion, int auditorId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE apply SET audit_status = ?, audit_opinion = ?, auditor_id = ?, audit_time = NOW() " +
                    "WHERE apply_id = ?";
            pstmt = conn.prepareStatement(sql);
pstmt.setString(1, status);
            pstmt.setString(2, opinion);
            pstmt.setInt(3, auditorId);
            pstmt.setInt(4, applyId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 批量更新审核状态（增强版）
     */
    public boolean batchUpdateAuditStatus(int[] applyIds, String status, String opinion, int auditorId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false); // 开启事务
            
            // 验证输入参数
            if (applyIds == null || applyIds.length == 0) {
                throw new IllegalArgumentException("报名ID列表不能为空");
            }
            
            if (!"通过".equals(status) && !"驳回".equals(status)) {
                throw new IllegalArgumentException("审核状态必须是'通过'或'驳回'");
            }
            
            String sql = "UPDATE apply SET audit_status = ?, audit_opinion = ?, auditor_id = ?, audit_time = NOW() " +
                    "WHERE apply_id = ? AND audit_status = '待审核'"; // 只更新待审核的记录
            
            pstmt = conn.prepareStatement(sql);
            
            int successCount = 0;
            for (int applyId : applyIds) {
                if (applyId <= 0) {
                    continue; // 跳过无效的ID
                }
                
                pstmt.setString(1, status);
                pstmt.setString(2, opinion);
                pstmt.setInt(3, auditorId);
                pstmt.setInt(4, applyId);
                pstmt.addBatch();
            }
            
            int[] results = pstmt.executeBatch();
            for (int result : results) {
                if (result > 0) {
                    successCount++;
                }
            }
            
            conn.commit(); // 提交事务
            
            // 记录批量审核日志
            System.out.println("批量审核完成: " + successCount + "/" + applyIds.length + " 条记录处理成功");
            
            return successCount > 0; // 只要有一条成功就返回true
            
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback(); // 回滚事务
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true); // 恢复自动提交
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 获取报名统计信息
     */
    public int getApplyCountByStatus(String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM apply";
            if (status != null && !status.trim().isEmpty()) {
                sql += " WHERE audit_status = ?";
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
     * 检查用户是否已报名活动
     */
    public boolean hasUserApplied(int userId, int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM apply WHERE user_id = ? AND activity_id = ?";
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
     * 获取用户对活动的报名记录
     */
    public Apply getUserApplyForActivity(int userId, int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Apply apply = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.*, u.username, u.clubname, act.activity_name, act.activity_time, act.location " +
                    "FROM apply a " +
                    "LEFT JOIN user u ON a.user_id = u.userid " +
                    "LEFT JOIN activity act ON a.activity_id = act.activity_id " +
                    "WHERE a.user_id = ? AND a.activity_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, activityId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                apply = new Apply();
                setApplyFromResultSet(rs, apply);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return apply;
    }

    /**
     * 获取活动的报名人数
     */
    public int getActivityApplyCount(int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM apply WHERE activity_id = ?";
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
     * 获取活动已通过审核的报名人数
     */
    public int getApprovedApplyCount(int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM apply WHERE activity_id = ? AND audit_status = '通过'";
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
     * 获取待审核的报名记录
     */
    public List<Apply> getPendingApplies(int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Apply> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.*, u.username, u.clubname, act.activity_name, act.activity_time, act.location " +
                    "FROM apply a " +
                    "LEFT JOIN user u ON a.user_id = u.userid " +
                    "LEFT JOIN activity act ON a.activity_id = act.activity_id " +
                    "WHERE a.activity_id = ? AND a.audit_status = '待审核' " +
                    "ORDER BY a.apply_time ASC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Apply apply = new Apply();
                setApplyFromResultSet(rs, apply);
                list.add(apply);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 获取用户最近的报名记录
     */
    public List<Apply> getRecentAppliesByUser(int userId, int limit) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Apply> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.*, u.username, u.clubname, act.activity_name, act.activity_time, act.location " +
                    "FROM apply a " +
                    "LEFT JOIN user u ON a.user_id = u.userid " +
                    "LEFT JOIN activity act ON a.activity_id = act.activity_id " +
                    "WHERE a.user_id = ? " +
                    "ORDER BY a.apply_time DESC LIMIT ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, limit);
            rs = pstmt.executeQuery();

while (rs.next()) {
                Apply apply = new Apply();
                setApplyFromResultSet(rs, apply);
list.add(apply);
}
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 导出报名数据到Excel
     */
    public boolean exportAppliesToExcel(String filePath, int activityId) {
        // 这里实现导出逻辑，使用CSV格式导出
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), java.nio.charset.StandardCharsets.UTF_8))) {
            
// 获取报名数据
            List<Apply> applies;
            if (activityId > 0) {
                applies = getAppliesByActivity(activityId);
            } else {
                applies = getAllApplies();
            }
            
            // 写入CSV表头
            writer.write("报名ID,活动ID,活动名称,用户ID,用户名,学号,学生姓名,手机号,邮箱,附加信息,报名时间,审核状态,审核时间,审核意见,审核人ID,社团名称,活动时间,活动地点");
            writer.newLine();
            
            // 写入数据行
            java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (Apply apply : applies) {
                StringBuilder row = new StringBuilder();
                
                // 报名ID
                row.append(apply.getApplyId()).append(",");
                
                // 活动ID
                row.append(apply.getActivityId()).append(",");
                
                // 活动名称（处理逗号）
                String activityName = apply.getActivityName() != null ? 
                    "\"" + apply.getActivityName().replace("\"", "\"\"") + "\"" : "";
                row.append(activityName).append(",");
                
                // 用户ID
                row.append(apply.getUserId()).append(",");
                
                // 用户名（处理逗号）
                String username = apply.getUsername() != null ? 
                    "\"" + apply.getUsername().replace("\"", "\"\"") + "\"" : "";
                row.append(username).append(",");
// 学号
                row.append(apply.getStudentId() != null ? apply.getStudentId() : "").append(",");
                
                // 学生姓名（处理逗号）
                String studentName = apply.getStudentName() != null ? 
                    "\"" + apply.getStudentName().replace("\"", "\"\"") + "\"" : "";
                row.append(studentName).append(",");
                
                // 手机号
                row.append(apply.getPhone() != null ? apply.getPhone() : "").append(",");
                
                // 邮箱
                row.append(apply.getEmail() != null ? apply.getEmail() : "").append(",");
                
                // 附加信息（处理逗号）
                String additionalInfo = apply.getAdditionalInfo() != null ? 
                    "\"" + apply.getAdditionalInfo().replace("\"", "\"\"") + "\"" : "";
                row.append(additionalInfo).append(",");
                
                // 报名时间
                row.append(apply.getApplyTime() != null ? 
                    dateFormat.format(apply.getApplyTime()) : "").append(",");
                
                // 审核状态
                row.append(apply.getAuditStatus() != null ? apply.getAuditStatus() : "").append(",");
                
                // 审核时间
                row.append(apply.getAuditTime() != null ? 
                    dateFormat.format(apply.getAuditTime()) : "").append(",");
                
                // 审核意见（处理逗号）
                String auditOpinion = apply.getAuditOpinion() != null ? 
                    "\"" + apply.getAuditOpinion().replace("\"", "\"\"") + "\"" : "";
                row.append(auditOpinion).append(",");
                
                // 审核人ID
                row.append(apply.getAuditorId()).append(",");
                
                // 社团名称（处理逗号）
                String clubname = apply.getClubname() != null ? 
                    "\"" + apply.getClubname().replace("\"", "\"\"") + "\"" : "";
                
                // 活动时间
                row.append(apply.getActivityTime() != null ? 
                    dateFormat.format(apply.getActivityTime()) : "").append(",");
                
                // 活动地点（处理逗号）
                String location = apply.getLocation() != null ? 
                    "\"" + apply.getLocation().replace("\"", "\"\"") + "\"" : "";
                row.append(location);
                
                writer.write(row.toString());
                writer.newLine();
            }
            
            return true;
            
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }

    /**
     * 获取报名类型统计
     */
    public Map<String, Integer> getApplyStatusStatistics(int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<String, Integer> statistics = new HashMap<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT audit_status, COUNT(*) as count FROM apply WHERE activity_id = ? GROUP BY audit_status";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                statistics.put(rs.getString("audit_status"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return statistics;
    }

    /**
     * 从ResultSet设置Apply对象
     */
    private void setApplyFromResultSet(ResultSet rs, Apply apply) throws SQLException {
        apply.setApplyId(rs.getInt("apply_id"));
        apply.setActivityId(rs.getInt("activity_id"));
        apply.setUserId(rs.getInt("user_id"));
        apply.setStudentId(rs.getString("student_id"));
        apply.setStudentName(rs.getString("student_name"));
        apply.setPhone(rs.getString("phone"));
        apply.setEmail(rs.getString("email"));
        apply.setAdditionalInfo(rs.getString("additional_info"));
        apply.setApplyTime(rs.getTimestamp("apply_time"));
        apply.setAuditStatus(rs.getString("audit_status"));
        apply.setAuditTime(rs.getTimestamp("audit_time"));
        apply.setAuditOpinion(rs.getString("audit_opinion"));
        apply.setAuditorId(rs.getInt("auditor_id"));

        // 关联信息
        apply.setUsername(rs.getString("username"));
        apply.setClubname(rs.getString("clubname"));
        apply.setActivityName(rs.getString("activity_name"));
        apply.setActivityTime(rs.getTimestamp("activity_time"));
        apply.setLocation(rs.getString("location"));
    }

    /**
     * 获取报名总数
     */
    public int getTotalApplyCount() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM apply";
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
     * 获取今日新增报名数
     */
    public int getTodayApplyCount() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM apply WHERE DATE(apply_time) = CURDATE()";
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
     * 获取用户报名数
     */
    public int getUserApplyCount(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM apply WHERE user_id = ?";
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

    /**
     * 获取社团的待审核报名数
     */
    public int getPendingAppliesCount(int clubUserId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM apply a " +
                    "JOIN activity act ON a.activity_id = act.activity_id " +
                    "WHERE act.publisher_id = ? AND a.audit_status = '待审核'";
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
     * 获取社团的所有待审核报名记录
     */
    public List<Apply> getPendingAppliesByClub(int clubUserId) {
        List<Apply> applies = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.*, act.activity_name, u.username as student_name " +
                    "FROM apply a " +
                    "JOIN activity act ON a.activity_id = act.activity_id " +
                    "JOIN user u ON a.user_id = u.userid " +
                    "WHERE act.publisher_id = ? AND a.audit_status = '待审核' " +
                    "ORDER BY a.apply_time DESC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clubUserId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Apply apply = new Apply();
                apply.setApplyId(rs.getInt("apply_id"));
                apply.setActivityId(rs.getInt("activity_id"));
                apply.setUserId(rs.getInt("user_id"));
                apply.setApplyTime(rs.getTimestamp("apply_time"));
                apply.setAuditStatus(rs.getString("audit_status"));
                apply.setAuditOpinion(rs.getString("audit_opinion"));
                apply.setAuditorId(rs.getInt("auditor_id"));
                apply.setAuditTime(rs.getTimestamp("audit_time"));
                
                // 设置额外信息
apply.setActivityName(rs.getString("activity_name"));
                apply.setStudentName(rs.getString("student_name"));
                
                applies.add(apply);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return applies;
    }

    /**
     * 获取社团的总报名数
     */
    public int getClubTotalAppliesCount(int clubUserId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM apply a " +
                    "JOIN activity act ON a.activity_id = act.activity_id " +
                    "WHERE act.publisher_id = ?";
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
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM apply a " +
                    "JOIN activity act ON a.activity_id = act.activity_id " +
                    "WHERE act.publisher_id = ? AND DATE(a.apply_time) = CURDATE()";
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
     * 获取社团的报名统计信息
     */
    public Map<String, Object> getClubApplyStatistics(int clubUserId) {
        Map<String, Object> stats = new HashMap<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT " +
                    "COUNT(*) as total, " +
                    "SUM(CASE WHEN a.audit_status = '待审核' THEN 1 ELSE 0 END) as pending, " +
                    "SUM(CASE WHEN a.audit_status = '通过' THEN 1 ELSE 0 END) as approved, " +
                    "SUM(CASE WHEN a.audit_status = '驳回' THEN 1 ELSE 0 END) as rejected, " +
                    "SUM(CASE WHEN DATE(a.apply_time) = CURDATE() THEN 1 ELSE 0 END) as today " +
                    "FROM apply a " +
                    "JOIN activity act ON a.activity_id = act.activity_id " +
                    "WHERE act.publisher_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clubUserId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                stats.put("total", rs.getInt("total"));
                stats.put("pending", rs.getInt("pending"));
                stats.put("approved", rs.getInt("approved"));
                stats.put("rejected", rs.getInt("rejected"));
                stats.put("today", rs.getInt("today"));

                // 计算通过率
                int total = rs.getInt("total");
                int approved = rs.getInt("approved");
                double approvalRate = total > 0 ? (double) approved / total * 100 : 0;
                stats.put("approvalRate", approvalRate);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return stats;
    }

    /**
     * 获取社团热门活动（按报名人数）
     */
    public List<Map<String, Object>> getClubPopularActivities(int clubUserId, int limit) {
        List<Map<String, Object>> activities = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT act.activity_id, act.activity_name, COUNT(a.apply_id) as apply_count " +
                    "FROM activity act " +
                    "LEFT JOIN apply a ON act.activity_id = a.activity_id " +
                    "WHERE act.publisher_id = ? " +
                    "GROUP BY act.activity_id, act.activity_name " +
                    "ORDER BY apply_count DESC " +
                    "LIMIT ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clubUserId);
            pstmt.setInt(2, limit);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> activity = new HashMap<>();
                activity.put("activityId", rs.getInt("activity_id"));
                activity.put("activityName", rs.getString("activity_name"));
                activity.put("applyCount", rs.getInt("apply_count"));
                activities.add(activity);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return activities;
    }

    /**
     * 获取社团报名趋势数据
     */
    public List<Map<String, Object>> getClubApplyTrend(int clubUserId, int days) {
        List<Map<String, Object>> trend = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT DATE(a.apply_time) as apply_date, COUNT(*) as count " +
                    "FROM apply a " +
                    "JOIN activity act ON a.activity_id = act.activity_id " +
                    "WHERE act.publisher_id = ? AND a.apply_time >= DATE_SUB(CURDATE(), INTERVAL ? DAY) " +
                    "GROUP BY DATE(a.apply_time) " +
                    "ORDER BY apply_date ASC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clubUserId);
            pstmt.setInt(2, days);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> dayData = new HashMap<>();
                dayData.put("date", rs.getDate("apply_date"));
                dayData.put("count", rs.getInt("count"));
                trend.add(dayData);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return trend;
    }


    /**
     * 导出社团报名数据到CSV文件
     */
    public boolean exportClubAppliesToCSV(String filePath, int clubUserId) {
        // 这里实现导出逻辑，使用CSV格式导出
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), java.nio.charset.StandardCharsets.UTF_8))) {

            // 获取社团的报名数据
            List<Apply> applies = getClubAllApplies(clubUserId);

            // 写入CSV表头
            writer.write("报名ID,活动ID,活动名称,用户ID,用户名,学号,学生姓名,手机号,邮箱,附加信息,报名时间,审核状态,审核时间,审核意见,审核人ID,社团名称,活动时间,活动地点");
            writer.newLine();

            // 写入数据行
            java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            for (Apply apply : applies) {
                StringBuilder row = new StringBuilder();

                // 报名ID
                row.append(apply.getApplyId()).append(",");

                // 活动ID
                row.append(apply.getActivityId()).append(",");

                // 活动名称（处理逗号）
                String activityName = apply.getActivityName() != null ?
                        "\"" + apply.getActivityName().replace("\"", "\"\"") + "\"" : "";
                row.append(activityName).append(",");

                // 用户ID
                row.append(apply.getUserId()).append(",");

                // 用户名（处理逗号）
                String username = apply.getUsername() != null ?
                        "\"" + apply.getUsername().replace("\"", "\"\"") + "\"" : "";
                row.append(username).append(",");

                // 学号
                row.append(apply.getStudentId() != null ? apply.getStudentId() : "").append(",");

                // 学生姓名（处理逗号）
                String studentName = apply.getStudentName() != null ?
                        "\"" + apply.getStudentName().replace("\"", "\"\"") + "\"" : "";
                row.append(studentName).append(",");

                // 手机号
                row.append(apply.getPhone() != null ? apply.getPhone() : "").append(",");

                // 邮箱
                row.append(apply.getEmail() != null ? apply.getEmail() : "").append(",");

                // 附加信息（处理逗号）
                String additionalInfo = apply.getAdditionalInfo() != null ?
                        "\"" + apply.getAdditionalInfo().replace("\"", "\"\"") + "\"" : "";
                row.append(additionalInfo).append(",");

                // 报名时间
                row.append(apply.getApplyTime() != null ?
                        dateFormat.format(apply.getApplyTime()) : "").append(",");

                // 审核状态
                row.append(apply.getAuditStatus() != null ? apply.getAuditStatus() : "").append(",");

                // 审核时间
                row.append(apply.getAuditTime() != null ?
                        dateFormat.format(apply.getAuditTime()) : "").append(",");

                // 审核意见（处理逗号）
                String auditOpinion = apply.getAuditOpinion() != null ?
                        "\"" + apply.getAuditOpinion().replace("\"", "\"\"") + "\"" : "";
                row.append(auditOpinion).append(",");

                // 审核人ID
                row.append(apply.getAuditorId()).append(",");

                // 社团名称（处理逗号）
                String clubname = apply.getClubname() != null ?
                        "\"" + apply.getClubname().replace("\"", "\"\"") + "\"" : "";
                row.append(clubname).append(",");

                // 活动时间
                row.append(apply.getActivityTime() != null ?
                        dateFormat.format(apply.getActivityTime()) : "").append(",");

                // 活动地点（处理逗号）
                String location = apply.getLocation() != null ?
                        "\"" + apply.getLocation().replace("\"", "\"\"") + "\"" : "";
                row.append(location);

                writer.write(row.toString());
                writer.newLine();
            }
            return true;

        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }

    /**
     * 获取社团的所有报名记录
     */
    public List<Apply> getClubAllApplies(int clubUserId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Apply> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT a.*, u.username, u.clubname, act.activity_name, act.activity_time, act.location " +
                    "FROM apply a " +
                    "LEFT JOIN user u ON a.user_id = u.userid " +
                    "LEFT JOIN activity act ON a.activity_id = act.activity_id " +
                    "WHERE act.publisher_id = ? " +
                    "ORDER BY a.apply_time DESC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clubUserId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Apply apply = new Apply();
                setApplyFromResultSet(rs, apply);
                list.add(apply);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

}