package entity;

import java.sql.Timestamp;
import java.util.Date;

public class ActivityReview {
    private int reviewId;
    private int activityId;
    private int userId;  // 添加缺失的userId字段
    private int publisherId;
    private String title;
    private String content;
    private String richContent;

    private String imagePaths;
    private String videoPath;
    private String status;
    private Timestamp createTime;
    private Timestamp updateTime;

    // 关联信息
    private String username;
    private String clubname;
    private String activityName;

    public ActivityReview() {}

    // 修改构造函数，移除rating参数
    public ActivityReview(int reviewId, int activityId, String activityName, int userId, String title, String content, String richContent) {
        this.reviewId = reviewId;
        this.activityId = activityId;
        this.activityName = activityName;
        this.userId = userId;
        this.title = title;
        this.content = content;
        this.richContent = richContent;
        this.status = "已发布";
        this.createTime = new Timestamp(System.currentTimeMillis());
        this.updateTime = new Timestamp(System.currentTimeMillis());
    }

    // getter和setter方法
    public int getReviewId() { return reviewId; }
    public void setReviewId(int reviewId) { this.reviewId = reviewId; }
    public int getActivityId() { return activityId; }
    public void setActivityId(int activityId) { this.activityId = activityId; }
    public int getPublisherId() { return publisherId; }
    public void setPublisherId(int publisherId) { this.publisherId = publisherId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getRichContent() { return richContent; }
    public void setRichContent(String richContent) { this.richContent = richContent; }
    // 移除getRating和setRating方法
    public String getImagePaths() { return imagePaths; }
    public void setImagePaths(String imagePaths) { this.imagePaths = imagePaths; }
    public String getVideoPath() { return videoPath; }
    public void setVideoPath(String videoPath) { this.videoPath = videoPath; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Timestamp getCreateTime() { return createTime; }
    public void setCreateTime(Timestamp createTime) { this.createTime = createTime; }
    public Timestamp getUpdateTime() { return updateTime; }
    public void setUpdateTime(Timestamp updateTime) { this.updateTime = updateTime; }

    // 关联信息getter和setter
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getClubname() { return clubname; }
    public void setClubname(String clubname) { this.clubname = clubname; }
    public String getActivityName() { return activityName; }
    public void setActivityName(String activityName) { this.activityName = activityName; }

    // 添加getPublisherName方法，返回用户名
    public String getPublisherName() { 
        return username != null ? username : "未知"; 
    }

    @Override
    public String toString() {
        return "ActivityReview{" +
                "reviewId=" + reviewId +
                ", activityId=" + activityId +
                ", publisherId=" + publisherId +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", richContent='" + richContent + '\'' +
                // 移除rating字段
                ", imagePaths='" + imagePaths + '\'' +
                ", videoPath='" + videoPath + '\'' +
                ", status='" + status + '\'' +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                '}';
    }

    // 添加userId的getter和setter方法
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
}