package entity;

import java.util.Date;

public class Apply {
    private int applyId;
    private int activityId;
    private int userId;
    private String studentId;
    private String studentName;
    private String phone;
    private String email;
    private String additionalInfo;
    private Date applyTime;
    private String auditStatus;
    private Date auditTime;
    private String auditOpinion;
    private int auditorId;

    // 关联字段
    private String username;
    private String clubname;
    private String activityName;
    private Date activityTime;
    private String location;

    // 构造函数
    public Apply() {}

    public Apply(int activityId, int userId, String studentId, String studentName, String auditStatus) {
        this.activityId = activityId;
        this.userId = userId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.auditStatus = auditStatus;
        this.applyTime = new Date();
    }

    // Getter和Setter方法
    public int getApplyId() { return applyId; }
    public void setApplyId(int applyId) { this.applyId = applyId; }

    public int getActivityId() { return activityId; }
    public void setActivityId(int activityId) { this.activityId = activityId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAdditionalInfo() { return additionalInfo; }
    public void setAdditionalInfo(String additionalInfo) { this.additionalInfo = additionalInfo; }

    public Date getApplyTime() { return applyTime; }
    public void setApplyTime(Date applyTime) { this.applyTime = applyTime; }

    public String getAuditStatus() { return auditStatus; }
    public void setAuditStatus(String auditStatus) { this.auditStatus = auditStatus; }

    public Date getAuditTime() { return auditTime; }
    public void setAuditTime(Date auditTime) { this.auditTime = auditTime; }

    public String getAuditOpinion() { return auditOpinion; }
    public void setAuditOpinion(String auditOpinion) { this.auditOpinion = auditOpinion; }

    public int getAuditorId() { return auditorId; }
    public void setAuditorId(int auditorId) { this.auditorId = auditorId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getClubname() { return clubname; }
    public void setClubname(String clubname) { this.clubname = clubname; }

    public String getActivityName() { return activityName; }
    public void setActivityName(String activityName) { this.activityName = activityName; }

    public Date getActivityTime() { return activityTime; }
    public void setActivityTime(Date activityTime) { this.activityTime = activityTime; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    @Override
    public String toString() {
        return "Apply{" +
                "applyId=" + applyId +
                ", activityId=" + activityId +
                ", userId=" + userId +
                ", studentId='" + studentId + '\'' +
                ", studentName='" + studentName + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", auditStatus='" + auditStatus + '\'' +
                ", applyTime=" + applyTime +
                '}';
    }
}