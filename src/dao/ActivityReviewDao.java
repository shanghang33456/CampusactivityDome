package dao;

import entity.ActivityReview;
import util.DBUtil;
import javax.swing.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActivityReviewDao {

    /**
     * 添加活动回顾
     */
    public boolean addReview(ActivityReview review) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            // 移除rating字段
            String sql = "INSERT INTO activity_review (activity_id, publisher_id, title, content, " +
                    "rich_content, image_paths, video_path, status, upload_time) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW())";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, review.getActivityId());
            pstmt.setInt(2, review.getPublisherId());
            pstmt.setString(3, review.getTitle());
            pstmt.setString(4, review.getContent());
            pstmt.setString(5, review.getRichContent());
            // 移除rating设置
            pstmt.setString(6, review.getImagePaths());
            pstmt.setString(7, review.getVideoPath());
            pstmt.setString(8, review.getStatus());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "添加回顾失败：" + e.getMessage(), "数据库错误", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 根据ID获取回顾
     */
    public ActivityReview getReviewById(int reviewId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        ActivityReview review = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT ar.*, u.username, u.clubname, a.activity_name " +
                    "FROM activity_review ar " +
                    "LEFT JOIN user u ON ar.publisher_id = u.userid " +
                    "LEFT JOIN activity a ON ar.activity_id = a.activity_id " +
                    "WHERE ar.review_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, reviewId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                review = new ActivityReview();
                setReviewFromResultSet(rs, review);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return review;
    }

    /**
     * 更新回顾信息
     */
    public boolean updateReview(ActivityReview review) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            // 移除rating字段
            String sql = "UPDATE activity_review SET title = ?, content = ?, rich_content = ?, " +
                    "image_paths = ?, video_path = ?, status = ?, update_time = NOW() " +
                    "WHERE review_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, review.getTitle());
            pstmt.setString(2, review.getContent());
            pstmt.setString(3, review.getRichContent());
// 移除rating设置
pstmt.setString(4, review.getImagePaths());
            pstmt.setString(5, review.getVideoPath());
            pstmt.setString(6, review.getStatus());
            pstmt.setInt(7, review.getReviewId());
return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
JOptionPane.showMessageDialog(null, "更新回顾失败：" + e.getMessage(), "数据库错误", JOptionPane.ERROR_MESSAGE);
return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
}
    }

    /**
     * 删除回顾
     */
    public boolean deleteReview(int reviewId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM activity_review WHERE review_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, reviewId);

return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
e.printStackTrace();
            JOptionPane.showMessageDialog(null, "删除回顾失败：" + e.getMessage(), "数据库错误", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 获取用户的所有回顾
     */
    public List<ActivityReview> getReviewsByUser(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<ActivityReview> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT ar.*, u.username, u.clubname, a.activity_name " +
                    "FROM activity_review ar " +
                    "LEFT JOIN user u ON ar.publisher_id = u.userid " +
                    "LEFT JOIN activity a ON ar.activity_id = a.activity_id " +
                    "WHERE ar.publisher_id = ? " +
                    "ORDER BY ar.upload_time DESC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
while (rs.next()) {
                ActivityReview review = new ActivityReview();
                setReviewFromResultSet(rs, review);
                list.add(review);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 获取活动的所有回顾
     */
    public List<ActivityReview> getReviewsByActivity(int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<ActivityReview> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT ar.*, u.username, u.clubname, a.activity_name " +
                    "FROM activity_review ar " +
                    "LEFT JOIN user u ON ar.publisher_id = u.userid " +
                    "LEFT JOIN activity a ON ar.activity_id = a.activity_id " +
                    "WHERE ar.activity_id = ? AND ar.status = '已发布' " +
                    "ORDER BY ar.upload_time DESC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                ActivityReview review = new ActivityReview();
                setReviewFromResultSet(rs, review);
                list.add(review);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 获取社团发布活动的回顾
     */
    public List<ActivityReview> getReviewsByClubPublisher(int publisherId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<ActivityReview> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT ar.*, u.username, u.clubname, a.activity_name " +
                    "FROM activity_review ar " +
                    "LEFT JOIN user u ON ar.publisher_id = u.userid " +
"LEFT JOIN activity a ON ar.activity_id = a.activity_id " +
                    "WHERE a.publisher_id = ? " +
                    "ORDER BY ar.upload_time DESC";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, publisherId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                ActivityReview review = new ActivityReview();
                setReviewFromResultSet(rs, review);
                list.add(review);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 获取所有回顾（管理员用）
     */
    public List<ActivityReview> getAllReviews() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<ActivityReview> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT ar.*, u.username, u.clubname, a.activity_name " +
                    "FROM activity_review ar " +
                    "LEFT JOIN user u ON ar.publisher_id = u.userid " +
                    "LEFT JOIN activity a ON ar.activity_id = a.activity_id " +
                    "ORDER BY ar.upload_time DESC";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                ActivityReview review = new ActivityReview();
                setReviewFromResultSet(rs, review);
                list.add(review);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 搜索回顾
     */
    public List<ActivityReview> searchReviews(String keyword, String status, String activityName, String userName) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<ActivityReview> list = new ArrayList<>();
try {
            conn = DBUtil.getConnection();
            StringBuilder sql = new StringBuilder(
                    "SELECT ar.*, u.username, u.clubname, a.activity_name " +
                            "FROM activity_review ar " +
                            "LEFT JOIN user u ON ar.publisher_id = u.userid " +
                            "LEFT JOIN activity a ON ar.activity_id = a.activity_id " +
                            "WHERE 1=1"
            );

            if (keyword != null && !keyword.trim().isEmpty()) {
                sql.append(" AND (ar.title LIKE ? OR ar.content LIKE ?)");
            }
            if (status != null && !status.trim().isEmpty() && !status.equals("全部")) {
                sql.append(" AND ar.status = ?");
            }
            if (activityName != null && !activityName.trim().isEmpty()) {
                sql.append(" AND a.activity_name LIKE ?");
            }
            if (userName != null && !userName.trim().isEmpty()) {
                sql.append(" AND u.username LIKE ?");
            }
            sql.append(" ORDER BY ar.upload_time DESC");

            pstmt = conn.prepareStatement(sql.toString());
            int paramIndex = 1;

            if (keyword != null && !keyword.trim().isEmpty()) {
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
                ActivityReview review = new ActivityReview();
                setReviewFromResultSet(rs, review);
                list.add(review);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 更新回顾状态
     */
    public boolean updateReviewStatus(int reviewId, String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE activity_review SET status = ?, update_time = NOW() WHERE review_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            pstmt.setInt(2, reviewId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    /**
     * 批量更新回顾状态
     */
    public boolean batchUpdateReviewStatus(int[] reviewIds, String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE activity_review SET status = ?, update_time = NOW() WHERE review_id = ?";
            pstmt = conn.prepareStatement(sql);

            for (int reviewId : reviewIds) {
                pstmt.setString(1, status);
                pstmt.setInt(2, reviewId);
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
     * 获取回顾统计信息
     */
    public int getReviewCountByStatus(String status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM activity_review";
            if (status != null && !status.trim().isEmpty()) {
                sql += " WHERE status = ?";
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
     * 从ResultSet设置ActivityReview对象
     */
    private void setReviewFromResultSet(ResultSet rs, ActivityReview review) throws SQLException {
        review.setReviewId(rs.getInt("review_id"));
        review.setActivityId(rs.getInt("activity_id"));
        review.setPublisherId(rs.getInt("publisher_id"));
        review.setTitle(rs.getString("title"));
        review.setContent(rs.getString("content"));
        review.setRichContent(rs.getString("rich_content"));
        
        // 移除rating字段处理
        review.setImagePaths(rs.getString("image_paths"));
        review.setVideoPath(rs.getString("video_path"));
        review.setStatus(rs.getString("status"));
        
        // 修复：使用正确的数据库字段upload_time映射到createTime
        java.sql.Timestamp uploadTime = rs.getTimestamp("upload_time");
        if (uploadTime != null) {
            review.setCreateTime(uploadTime);
        } else {
            review.setCreateTime(null);
        }
        
        // 修复：使用正确的数据库字段update_time
        java.sql.Timestamp updateTime = rs.getTimestamp("update_time");
        if (updateTime != null) {
            review.setUpdateTime(updateTime);
        } else {
            review.setUpdateTime(null);
        }

        // 关联信息
        review.setUsername(rs.getString("username"));
        review.setClubname(rs.getString("clubname"));
        review.setActivityName(rs.getString("activity_name"));
    }

    /**
     * 获取用户对活动的回顾
     */
    public ActivityReview getUserActivityReview(int userId, int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        ActivityReview review = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT ar.*, u.username, u.clubname, a.activity_name " +
                    "FROM activity_review ar " +
                    "LEFT JOIN user u ON ar.publisher_id = u.userid " +
                    "LEFT JOIN activity a ON ar.activity_id = a.activity_id " +
                    "WHERE ar.publisher_id = ? AND ar.activity_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, activityId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                review = new ActivityReview();
                setReviewFromResultSet(rs, review);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return review;
    }

    /**
     * 获取热门回顾（按发布时间）
     */
    public List<ActivityReview> getPopularReviews(int limit) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<ActivityReview> list = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            // 移除rating排序，只按发布时间排序
            String sql = "SELECT ar.*, u.username, u.clubname, a.activity_name " +
                    "FROM activity_review ar " +
                    "LEFT JOIN user u ON ar.publisher_id = u.userid " +
                    "LEFT JOIN activity a ON ar.activity_id = a.activity_id " +
                    "WHERE ar.status = '已发布' " +
                    "ORDER BY ar.upload_time DESC " +
                    "LIMIT ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, limit);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                ActivityReview review = new ActivityReview();
                setReviewFromResultSet(rs, review);
                list.add(review);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 导出回顾数据到Excel
     */
    public boolean exportReviewsToExcel(String filePath) {
        // 这里实现导出逻辑，可以使用Apache POI库
        // 暂时返回true表示功能待实现
        JOptionPane.showMessageDialog(null, "导出功能待实现", "提示", JOptionPane.INFORMATION_MESSAGE);
        return true;
    }

    /**
     * 获取回顾总数
     */
    public int getTotalReviewCount() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM activity_review";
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
     * 获取今日新增回顾数
     */
    public int getTodayReviewCount() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM activity_review WHERE DATE(upload_time) = CURDATE()";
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
     * 获取用户发布的回顾数
     */
    public int getUserReviewCount(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM activity_review WHERE publisher_id = ?";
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
     * 获取活动的回顾数
     */
    public int getActivityReviewCount(int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM activity_review WHERE activity_id = ? AND status = '已发布'";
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
     * 获取社团发布活动的回顾统计信息
     */
    public Map<String, Integer> getClubReviewStats(int publisherId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<String, Integer> stats = new HashMap<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT " +
                    "COUNT(*) as total_reviews, " +
                    "COUNT(CASE WHEN ar.status = '已发布' THEN 1 END) as published_reviews, " +
                    "COUNT(CASE WHEN ar.status = '待审核' THEN 1 END) as pending_reviews, " +
                    "COUNT(CASE WHEN ar.status = '已驳回' THEN 1 END) as rejected_reviews " +
                    "FROM activity_review ar " +
                    "LEFT JOIN activity a ON ar.activity_id = a.activity_id " +
                    "WHERE a.publisher_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, publisherId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                stats.put("total_reviews", rs.getInt("total_reviews"));
                stats.put("published_reviews", rs.getInt("published_reviews"));
                stats.put("pending_reviews", rs.getInt("pending_reviews"));
                stats.put("rejected_reviews", rs.getInt("rejected_reviews"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return stats;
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