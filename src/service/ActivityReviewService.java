package service;
// 活动回顾服务类
import entity.ActivityReview;
import dao.ActivityReviewDao;
import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;

public class ActivityReviewService {
    private ActivityReviewDao reviewDao = new ActivityReviewDao();

    /**
     * 提交活动回顾
     */
    public boolean submitReview(ActivityReview review) {
        if (!validateReview(review)) {
            return false;
        }

        // 检查是否已存在该用户对该活动的回顾
        ActivityReview existingReview = reviewDao.getUserActivityReview(review.getPublisherId(), review.getActivityId());  // 修改：使用getPublisherId
        if (existingReview != null) {
            JOptionPane.showMessageDialog(null, "您已经对该活动发表过回顾！", "提交失败", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return reviewDao.addReview(review);
    }

    /**
     * 根据ID获取回顾
     */
    public ActivityReview getReviewById(int reviewId) {
        return reviewDao.getReviewById(reviewId);
    }

    /**
     * 更新回顾信息
     */
    public boolean updateReview(ActivityReview review) {
        if (!validateReview(review)) {
            return false;
        }

        return reviewDao.updateReview(review);
    }

    /**
     * 删除回顾
     */
    public boolean deleteReview(int reviewId) {
        int result = JOptionPane.showConfirmDialog(null,
                "确定要删除这条回顾吗？此操作不可恢复！",
                "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            return reviewDao.deleteReview(reviewId);
        }
        return false;
    }

    /**
     * 获取用户的所有回顾
     */
    public List<ActivityReview> getReviewsByUser(int userId) {
        return reviewDao.getReviewsByUser(userId);
    }

    /**
     * 获取活动的所有回顾
     */
    public List<ActivityReview> getReviewsByActivity(int activityId) {
        return reviewDao.getReviewsByActivity(activityId);
    }

    /**
     * 获取所有回顾（管理员用）
     */
    public List<ActivityReview> getAllReviews() {
        return reviewDao.getAllReviews();
    }

    /**
     * 搜索回顾
     */
    public List<ActivityReview> searchReviews(String keyword, String status, String activityName, String userName) {
        return reviewDao.searchReviews(keyword, status, activityName, userName);
    }

    /**
     * 更新回顾状态
     */
    public boolean updateReviewStatus(int reviewId, String status) {
        return reviewDao.updateReviewStatus(reviewId, status);
    }

    /**
     * 批量更新回顾状态
     */
    public boolean batchUpdateReviewStatus(int[] reviewIds, String status) {
        return reviewDao.batchUpdateReviewStatus(reviewIds, status);
    }

    /**
     * 获取回顾统计信息
     */
    public int getReviewCountByStatus(String status) {
        return reviewDao.getReviewCountByStatus(status);
    }



    /**
     * 获取用户对活动的回顾
     */
    public ActivityReview getUserActivityReview(int userId, int activityId) {
        return reviewDao.getUserActivityReview(userId, activityId);
    }

    /**
     * 获取热门回顾
     */
    public List<ActivityReview> getPopularReviews(int limit) {
        return reviewDao.getPopularReviews(limit);
    }

    /**
     * 导出回顾数据到Excel
     */
    public boolean exportReviewsToExcel(String filePath) {
        return reviewDao.exportReviewsToExcel(filePath);
    }

    /**
     * 获取回顾总数
     */
    public int getTotalReviewCount() {
        return reviewDao.getTotalReviewCount();
    }

    /**
     * 获取今日新增回顾数
     */
    public int getTodayReviewCount() {
        return reviewDao.getTodayReviewCount();
    }

    /**
     * 获取用户回顾数
     */
    public int getUserReviewCount(int userId) {
        return reviewDao.getUserReviewCount(userId);
    }

    /**
     * 获取我的活动回顾数量
     */
    public int getMyReviewsCount(int publisherId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            // 查询该发布者发布的活动回顾数量
            String sql = "SELECT COUNT(*) FROM activity_review WHERE publisher_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, publisherId);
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
     * 获取活动回顾数
     */
    public int getActivityReviewCount(int activityId) {
        return reviewDao.getActivityReviewCount(activityId);
    }

    /**
     * 获取社团发布活动的回顾
     */
    public List<ActivityReview> getReviewsByClubPublisher(int publisherId) {
        return reviewDao.getReviewsByClubPublisher(publisherId);
    }

    /**
     * 审核回顾
     */
    public boolean auditReview(int reviewId, String status, String opinion) {
        if (status.equals("已发布") || status.equals("已驳回")) {
            return reviewDao.updateReviewStatus(reviewId, status);
        }
        return false;
    }

    /**
     * 批量审核回顾
     */
    public boolean batchAuditReviews(int[] reviewIds, String status) {
        if (status.equals("已发布") || status.equals("已驳回")) {
            return reviewDao.batchUpdateReviewStatus(reviewIds, status);
        }
        return false;
    }

    /**
     * 获取回顾评分分布
     */
    public Map<Integer, Integer> getRatingDistribution(int activityId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<Integer, Integer> distribution = new java.util.HashMap<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT rating, COUNT(*) as count FROM activity_review " +
                    "WHERE activity_id = ? AND status = '已发布' GROUP BY rating ORDER BY rating";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                distribution.put(rs.getInt("rating"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }

        // 确保所有评分等级都有值
        for (int i = 1; i <= 5; i++) {
            distribution.putIfAbsent(i, 0);
        }

        return distribution;
    }

    /**
     * 获取用户最近的活动回顾
     */
    public List<ActivityReview> getRecentReviewsByUser(int userId, int limit) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<ActivityReview> list = new java.util.ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT ar.*, u.username, u.clubname, a.activity_name " +
                    "FROM activity_review ar " +
                    "LEFT JOIN user u ON ar.user_id = u.userid " +
                    "LEFT JOIN activity a ON ar.activity_id = a.activity_id " +
                    "WHERE ar.user_id = ? " +
                    "ORDER BY ar.create_time DESC LIMIT ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setInt(2, limit);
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
     * 获取高质量回顾（按发布时间）
     */
    public List<ActivityReview> getHighQualityReviews(int limit) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<ActivityReview> list = new java.util.ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            // 移除评分筛选和排序，只按发布时间排序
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
     * 验证回顾信息
     */
    private boolean validateReview(ActivityReview review) {
        // 如果标题为空，自动生成标题
        if (review.getTitle() == null || review.getTitle().trim().isEmpty()) {
            String autoTitle = "活动" + review.getActivityId() + "回顾";
            if (review.getContent() != null && review.getContent().length() > 0) {
                if (review.getContent().length() > 20) {
                    autoTitle += " - " + review.getContent().substring(0, 20) + "...";
                } else {
                    autoTitle += " - " + review.getContent();
                }
            }
            review.setTitle(autoTitle);
        }

        if (review.getTitle().length() < 2 || review.getTitle().length() > 200) {
            JOptionPane.showMessageDialog(null, "回顾标题长度必须在2-200个字符之间！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (review.getContent() == null || review.getContent().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "回顾内容不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (review.getContent().length() < 10) {
            JOptionPane.showMessageDialog(null, "回顾内容至少需要10个字符！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (review.getActivityId() <= 0) {
            JOptionPane.showMessageDialog(null, "活动ID不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (review.getPublisherId() <= 0) {
            JOptionPane.showMessageDialog(null, "发布者ID不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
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
        review.setCreateTime(rs.getTimestamp("upload_time"));
        review.setUpdateTime(rs.getTimestamp("update_time"));

        // 关联信息
        review.setUsername(rs.getString("username"));
        review.setClubname(rs.getString("clubname"));
        review.setActivityName(rs.getString("activity_name"));
    }

    /**
     * 获取回顾统计信息
     */
    public Map<String, Object> getReviewStatistics() {
        Map<String, Object> stats = new java.util.HashMap<>();

        // 基本统计信息
        stats.put("totalReviews", getTotalReviewCount());
        stats.put("todayReviews", getTodayReviewCount());
        stats.put("publishedReviews", getReviewCountByStatus("已发布"));
        stats.put("pendingReviews", getReviewCountByStatus("待审核"));
        stats.put("rejectedReviews", getReviewCountByStatus("已驳回"));
        // 热门回顾
        stats.put("popularReviews", getPopularReviews(5));

        // 高质量回顾
        stats.put("highQualityReviews", getHighQualityReviews(5));

        return stats;
    }


    /**
     * 获取整体平均评分
     */
    public double getOverallAverageRating() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT AVG(rating) as avg_rating FROM activity_review WHERE status = '已发布'";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("avg_rating");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 0.0;
    }

    /**
     * 获取整体评分分布
     */
    public Map<Integer, Integer> getOverallRatingDistribution() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Map<Integer, Integer> distribution = new java.util.HashMap<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT rating, COUNT(*) as count FROM activity_review " +
                    "WHERE status = '已发布' GROUP BY rating ORDER BY rating";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                distribution.put(rs.getInt("rating"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }

        // 确保所有评分等级都有值
        for (int i = 1; i <= 5; i++) {
            distribution.putIfAbsent(i, 0);
        }

        return distribution;
    }


    /**
     * 获取用户回顾统计
     */
    public Map<String, Object> getUserReviewStats(int userId) {
        Map<String, Object> stats = new java.util.HashMap<>();

        stats.put("userReviewCount", getUserReviewCount(userId));
        stats.put("userAverageRating", getUserAverageRating(userId));
        stats.put("userRecentReviews", getRecentReviewsByUser(userId, 5));

        return stats;
    }

    /**
     * 获取用户平均评分
     */
    public double getUserAverageRating(int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT AVG(rating) as avg_rating FROM activity_review " +
                    "WHERE publisher_id = ? AND status = '已发布'";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("avg_rating");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 0.0;
    }

    /**
     * 获取社团回顾统计信息
     */
    public Map<String, Integer> getClubReviewStats(int publisherId) {
        return reviewDao.getClubReviewStats(publisherId);
    }
}