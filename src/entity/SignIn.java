package entity;

import java.util.Date;

public class SignIn {
    private int signId;
    private int activityId;
    private int userId;
    private Date signTime;
    private String signStatus;
    private String signMethod;
    private String signLocation;
    private String signIp;
    private String deviceInfo;
    private int operatorId;
    private Date createTime;

    // 关联字段
    private String username;
    private String clubname;
    private String activityName;
    private Date activityTime;
    private String location;

    // 构造函数
    public SignIn() {}

    public SignIn(int activityId, int userId, String signStatus, String signMethod) {
        this.activityId = activityId;
        this.userId = userId;
        this.signStatus = signStatus;
        this.signMethod = signMethod;
        this.signTime = new Date();
        this.createTime = new Date();
    }

    // Getter和Setter方法
    public int getSignId() { return signId; }
    public void setSignId(int signId) { this.signId = signId; }

    public int getActivityId() { return activityId; }
    public void setActivityId(int activityId) { this.activityId = activityId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public Date getSignTime() { return signTime; }
    public void setSignTime(Date signTime) { this.signTime = signTime; }

    public String getSignStatus() { return signStatus; }
    public void setSignStatus(String signStatus) { this.signStatus = signStatus; }

    public String getSignMethod() { return signMethod; }
    public void setSignMethod(String signMethod) { this.signMethod = signMethod; }

    public String getSignLocation() { return signLocation; }
    public void setSignLocation(String signLocation) { this.signLocation = signLocation; }

    public String getSignIp() { return signIp; }
    public void setSignIp(String signIp) { this.signIp = signIp; }

    public String getDeviceInfo() { return deviceInfo; }
    public void setDeviceInfo(String deviceInfo) { this.deviceInfo = deviceInfo; }

    public int getOperatorId() { return operatorId; }
    public void setOperatorId(int operatorId) { this.operatorId = operatorId; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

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
        return "SignIn{" +
                "signId=" + signId +
                ", activityId=" + activityId +
                ", userId=" + userId +
                ", signTime=" + signTime +
                ", signStatus='" + signStatus + '\'' +
                ", signMethod='" + signMethod + '\'' +
                '}';
    }
}