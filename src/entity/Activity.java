package entity;

import java.util.Date;

public class Activity {
    private int activityId;
    private int publisherId;
    private String activityName;
    private Date activityTime;
    private String location;
    private String content;
    private String richContent;
    // 新增图片字段
    private String imagePath;    // 图片文件路径
    private String imageName;    // 图片文件名
    private long imageSize;      // 图片文件大小
    
    private String status;
    private Date createTime;
    private Date deadline;
    private int maxParticipants;
    private int applyCount;
    private String scope;
    private String type;

    // 审核相关字段
    private String auditOpinion;
    private Integer auditorId;
    private Date auditTime;

    // 关联字段
    private String publisherName;
    private String clubname;

    // 构造函数
    public Activity() {}

    public Activity(int activityId, String activityName, Date activityTime, String location,
                    String status, int maxParticipants) {
        this.activityId = activityId;
        this.activityName = activityName;
        this.activityTime = activityTime;
        this.location = location;
        this.status = status;
        this.maxParticipants = maxParticipants;
    }

    // Getter和Setter方法
    public int getActivityId() { return activityId; }
    public void setActivityId(int activityId) { this.activityId = activityId; }

    public int getPublisherId() { return publisherId; }
    public void setPublisherId(int publisherId) { this.publisherId = publisherId; }

    public String getActivityName() { return activityName; }
    public void setActivityName(String activityName) { this.activityName = activityName; }

    public Date getActivityTime() { return activityTime; }
    public void setActivityTime(Date activityTime) { this.activityTime = activityTime; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getRichContent() { return richContent; }
    public void setRichContent(String richContent) { this.richContent = richContent; }

    // 新增图片字段的Getter和Setter
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getImageName() { return imageName; }
    public void setImageName(String imageName) { this.imageName = imageName; }

    public long getImageSize() { return imageSize; }
    public void setImageSize(long imageSize) { this.imageSize = imageSize; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    public Date getDeadline() { return deadline; }
    public void setDeadline(Date deadline) { this.deadline = deadline; }

    public int getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(int maxParticipants) { this.maxParticipants = maxParticipants; }

    public int getApplyCount() { return applyCount; }
    public void setApplyCount(int applyCount) { this.applyCount = applyCount; }

    public String getScope() { return scope; }
    public void setScope(String scope) { this.scope = scope; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    // 审核相关字段的Getter和Setter
    public String getAuditOpinion() { return auditOpinion; }
    public void setAuditOpinion(String auditOpinion) { this.auditOpinion = auditOpinion; }

    public Integer getAuditorId() { return auditorId; }
    public void setAuditorId(Integer auditorId) { this.auditorId = auditorId; }

    public Date getAuditTime() { return auditTime; }
    public void setAuditTime(Date auditTime) { this.auditTime = auditTime; }

    public String getPublisherName() { return publisherName; }
    public void setPublisherName(String publisherName) { this.publisherName = publisherName; }

    public String getClubname() { return clubname; }
    public void setClubname(String clubname) { this.clubname = clubname; }

    @Override
    public String toString() {
        return "Activity{" +
                "activityId=" + activityId +
                ", activityName='" + activityName + '\'' +
                ", activityTime=" + activityTime +
                ", location='" + location + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}