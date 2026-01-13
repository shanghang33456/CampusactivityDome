package entity;

import java.util.Date;

public class User {
    private int userid;
    private String username;
    private String password;
    private String usertype;
    private String clubname;
    private String contact;
    private String status;
    private Date createTime;
    private Date lastLogin;
    private int loginCount;

    // 构造函数
    public User() {}

    public User(int userid, String username, String usertype, String clubname, String contact) {
        this.userid = userid;
        this.username = username;
        this.usertype = usertype;
        this.clubname = clubname;
        this.contact = contact;
        this.status = "正常";
        this.createTime = new Date();
    }

    // Getter和Setter方法
    public int getUserid() { return userid; }
    public void setUserid(int userid) { this.userid = userid; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getUsertype() { return usertype; }
    public void setUsertype(String usertype) { this.usertype = usertype; }

    public String getClubname() { return clubname; }
    public void setClubname(String clubname) { this.clubname = clubname; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    public Date getLastLogin() { return lastLogin; }
    public void setLastLogin(Date lastLogin) { this.lastLogin = lastLogin; }

    public int getLoginCount() { return loginCount; }
    public void setLoginCount(int loginCount) { this.loginCount = loginCount; }

    @Override
    public String toString() {
        return "User{" +
                "userid=" + userid +
                ", username='" + username + '\'' +
                ", usertype='" + usertype + '\'' +
                ", clubname='" + clubname + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}