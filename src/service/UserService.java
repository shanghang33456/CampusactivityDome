package service;

import entity.User;
import dao.UserDao;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import java.util.Date;
import java.util.regex.Pattern;

public class UserService {
    private UserDao userDao = new UserDao();

    /**
     * 注册新用户
     */
    public boolean registerUser(User user) {
        // 验证用户信息
        if (!validateUser(user)) {
            return false;
        }

        // 检查用户名是否已存在
        if (userDao.isUsernameExists(user.getUsername())) {
            JOptionPane.showMessageDialog(null, "用户名已存在，请选择其他用户名！", "注册失败", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // 设置默认状态
        if (user.getStatus() == null || user.getStatus().trim().isEmpty()) {
            user.setStatus("正常");
        }

        // 设置创建时间
        user.setCreateTime(new Date());

        return userDao.addUser(user);
    }

    /**
     * 用户登录
     */
    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }

        if (password == null || password.trim().isEmpty()) {
            return null;
        }

        User user = userDao.login(username, password);
        if (user == null) {
            return null;
        }

        if ("禁用".equals(user.getStatus())) {
            return null;
        }

        return user;
    }

    /**
     * 根据ID获取用户
     */
    public User getUserById(int userId) {
        return userDao.getUserById(userId);
    }

    /**
     * 根据用户名获取用户
     */
    public User getUserByUsername(String username) {
        return userDao.getUserByUsername(username);
    }

    /**
     * 更新用户信息
     */
    public boolean updateUser(User user) {
        if (!validateUser(user)) {
            return false;
        }

        return userDao.updateUser(user);
    }

    /**
     * 删除用户
     */
    public boolean deleteUser(int userId) {
        int result = JOptionPane.showConfirmDialog(null,
                "确定要删除此用户吗？此操作将同时删除用户相关的所有数据！",
                "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            return userDao.deleteUser(userId);
        }
        return false;
    }

    /**
     * 获取所有用户
     */
    public List<User> getAllUsers() {
        return userDao.getAllUsers();
    }

    /**
     * 搜索用户
     */
    public List<User> searchUsers(String keyword, String userType, String status) {
        return userDao.searchUsers(keyword, userType, status);
    }

    /**
     * 更新用户状态
     */
    public boolean updateUserStatus(int userId, String status) {
        return userDao.updateUserStatus(userId, status);
    }

    /**
     * 批量更新用户状态
*/
    public boolean batchUpdateUserStatus(int[] userIds, String status) {
        return userDao.batchUpdateUserStatus(userIds, status);
    }

    /**
     * 重置密码
     */
    public boolean resetPassword(int userId, String newPassword) {
        if (newPassword == null || newPassword.trim().isEmpty() || newPassword.length() < 6) {
            JOptionPane.showMessageDialog(null, "新密码不能少于6个字符！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return userDao.resetPassword(userId, newPassword);
    }

    /**
     * 批量重置密码
     */
    public boolean batchResetPassword(int[] userIds, String newPassword) {
        if (newPassword == null || newPassword.trim().isEmpty() || newPassword.length() < 6) {
            JOptionPane.showMessageDialog(null, "新密码不能少于6个字符！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return userDao.batchResetPassword(userIds, newPassword);
    }

    /**
     * 修改密码
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        if (oldPassword == null || oldPassword.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "旧密码不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (newPassword == null || newPassword.trim().isEmpty() || newPassword.length() < 6) {
            JOptionPane.showMessageDialog(null, "新密码不能少于6个字符！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (oldPassword.equals(newPassword)) {
            JOptionPane.showMessageDialog(null, "新密码不能与旧密码相同！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return userDao.changePassword(userId, oldPassword, newPassword);
    }

    /**
     * 更新最后登录时间
     */
    public boolean updateLastLogin(int userId) {
        return userDao.updateLastLogin(userId);
    }

    /**
     * 获取用户统计信息
     */
    public int getUserCountByStatus(String status) {
        return userDao.getUserCountByStatus(status);
    }

    /**
     * 获取用户类型统计
     */
    public Map<String, Integer> getUserTypeStatistics() {
        // 修复：调用正确的方法名getUserTypeDistribution
        return userDao.getUserTypeDistribution();
    }

    /**
     * 获取用户状态统计
     */
    public Map<String, Integer> getUserStatusStatistics() {

        return userDao.getUserStatusStatistics();
    }

    /**
     * 批量删除用户
     */
    public boolean batchDeleteUsers(int[] userIds) {
        int result = JOptionPane.showConfirmDialog(null,
                "确定要批量删除这些用户吗？此操作将同时删除用户相关的所有数据！",
                "确认批量删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            return userDao.batchDeleteUsers(userIds);
        }
        return false;
    }

    /**
     * 导出用户数据到Excel
     */
    public boolean exportUsersToExcel(String filePath) {
        return userDao.exportUsersToExcel(filePath);
    }

    /**
     * 获取用户总数
     */
    public int getTotalUserCount() {
        return userDao.getTotalUserCount();
    }

    /**
     * 获取今日新增用户数
     */
    public int getTodayUserCount() {
        return userDao.getTodayUserCount();
    }

    /**
     * 获取用户数量（根据用户ID检查是否存在）
     */
    public int getUserCount(int userId) {
        // 修复错误：应该检查用户是否存在，而不是根据状态统计
        return userDao.getUserById(userId) != null ? 1 : 0;
    }

    /**
     * 获取最近登录的用户
     */
    public List<User> getRecentUsers(int limit) {
        return userDao.getRecentUsers(limit);
    }

    /**
     * 检查用户名是否存在
     */
    public boolean isUsernameExists(String username) {
        return userDao.isUsernameExists(username);
    }

    /**
     * 获取社团用户
     */
    public List<User> getClubUsers() {
        return userDao.getClubUsers();
    }

/**
     * 获取管理员用户
     */
    public List<User> getAdminUsers() {
        return userDao.getAdminUsers();
    }

    /**
     * 获取普通用户
     */
    public List<User> getNormalUsers() {
        return userDao.getNormalUsers();
    }

    /**
     * 更新用户社团信息
     */
    public boolean updateUserClub(int userId, String clubname) {
        if (clubname == null || clubname.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "社团名称不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return userDao.updateUserClub(userId, clubname);
    }

    /**
     * 更新用户联系方式
     */
    public boolean updateUserContact(int userId, String contact) {
        if (contact != null && !contact.trim().isEmpty()) {
            if (!contact.matches("^1[3-9]\\d{9}$")) {
                JOptionPane.showMessageDialog(null, "手机号格式不正确！", "输入错误", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }

        return userDao.updateUserContact(userId, contact);
    }

    /**
     * 更新用户类型
     */
    public boolean updateUserType(int userId, String userType) {
        if (userType == null || userType.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "用户类型不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return userDao.updateUserType(userId, userType);
    }

    /**
     * 检查用户权限
     */
    public boolean checkPermission(int userId, String permission) {
        return userDao.checkPermission(userId, permission);
    }

    /**
     * 获取用户活跃度排名
     */
    public List<User> getUserActivityRanking(int limit) {
        return userDao.getUserActivityRanking(limit);
    }

    /**
     * 获取用户注册趋势
     */
    public Map<String, Integer> getUserRegisterTrend() {
        return userDao.getUserRegisterTrend();
    }

    /**
     * 启用用户
     */
    public boolean enableUser(int userId) {
        return userDao.updateUserStatus(userId, "正常");
    }

    /**
     * 禁用用户
     */
    public boolean disableUser(int userId) {
        int result = JOptionPane.showConfirmDialog(null,
                "确定要禁用此用户吗？",
                "确认禁用", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            return userDao.updateUserStatus(userId, "禁用");
        }
        return false;
    }

    /**
     * 批量启用用户
     */
    public boolean batchEnableUsers(int[] userIds) {
        return userDao.batchUpdateUserStatus(userIds, "正常");
    }

    /**
     * 批量禁用用户
     */
    public boolean batchDisableUsers(int[] userIds) {
        int result = JOptionPane.showConfirmDialog(null,
                "确定要批量禁用这些用户吗？",
                "确认批量禁用", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            return userDao.batchUpdateUserStatus(userIds, "禁用");
        }
        return false;
    }

    /**
     * 审核用户
     */
    public boolean auditUser(int userId, String status, String opinion) {
        if ("正常".equals(status) || "驳回".equals(status)) {
            return userDao.updateUserStatus(userId, status);
        }
        return false;
    }

    /**
     * 批量审核用户
     */
    public boolean batchAuditUsers(int[] userIds, String status) {
        if ("正常".equals(status) || "驳回".equals(status)) {
            return userDao.batchUpdateUserStatus(userIds, status);
        }
        return false;
    }

    /**
     * 获取用户详细信息
     */
    public Map<String, Object> getUserDetail(int userId) {
        User user = userDao.getUserById(userId);
        if (user == null) {
            return null;
        }

        Map<String, Object> detail = new java.util.HashMap<>();
        detail.put("user", user);

        // 获取用户统计信息
        detail.put("applyCount", getUserApplyCount(userId));
        detail.put("signInCount", getUserSignInCount(userId));
        detail.put("reviewCount", getUserReviewCount(userId));

        return detail;
    }

    /**
     * 获取用户报名数
     */
    public int getUserApplyCount(int userId) {
        // 这里需要调用ApplyDao来获取用户的报名数量
        // 暂时返回0，实际应用中需要实现此逻辑
        return 0;
    }

    /**
     * 获取用户签到数
     */
    public int getUserSignInCount(int userId) {
        // 这里需要调用SignInDao来获取用户的签到数量
        // 暂时返回0，实际应用中需要实现此逻辑
        return 0;
    }

    /**
     * 获取用户回顾数
     */
    public int getUserReviewCount(int userId) {
        // 这里需要调用ReviewDao来获取用户的回顾数量
        // 暂时返回0，实际应用中需要实现此逻辑
        return 0;
    }

    /**
     * 验证用户权限
     */
    public boolean hasPermission(int userId, String requiredPermission) {
        User user = userDao.getUserById(userId);
        if (user == null) {
            return false;
        }

        // 管理员拥有所有权限
        if ("管理员".equals(user.getUsertype())) {
            return true;
        }

        // 根据用户类型和所需权限进行验证
        switch (user.getUsertype()) {
            case "社团":
                return hasClubPermission(requiredPermission);
            case "普通用户":
                return hasNormalUserPermission(requiredPermission);
            default:
                return false;
        }
    }

    /**
     * 社团用户权限验证
     */
    private boolean hasClubPermission(String permission) {
        String[] clubPermissions = {
                "activity.create", "activity.manage", "apply.audit",
                "signin.manage", "review.manage", "user.view"
        };

        for (String p : clubPermissions) {
            if (p.equals(permission)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 普通用户权限验证
     */
// 在UserService类中添加以下方法

/**
 * 获取用户统计信息
 */
public Map<String, Object> getUserStatistics() {
    return userDao.getUserStatistics();
}

/**
 * 获取用户类型分布
 */
public Map<String, Integer> getUserTypeDistribution() {
    return userDao.getUserTypeDistribution();
}

/**
 * 获取用户注册趋势（最近30天）
 */
public Map<String, Integer> getRegistrationTrend() {
    return userDao.getRegistrationTrend();
}



    /**
     * 普通用户权限验证
     */
    private boolean hasNormalUserPermission(String permission) {
        String[] normalPermissions = {
                "activity.view", "activity.apply", "signin.self",
                "review.create", "user.self"
        };

        for (String p : normalPermissions) {
            if (p.equals(permission)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 测试数据库连接
     */
    public boolean testConnection() {
        return userDao.testConnection();
    }

    /**
     * 验证用户信息
     */
    private boolean validateUser(User user) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "用户名不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (user.getUsername().length() < 3 || user.getUsername().length() > 20) {
            JOptionPane.showMessageDialog(null, "用户名长度必须在3-20个字符之间！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!Pattern.matches("^[a-zA-Z0-9_]+$", user.getUsername())) {
            JOptionPane.showMessageDialog(null, "用户名只能包含字母、数字和下划线！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "密码不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (user.getPassword().length() < 6) {
            JOptionPane.showMessageDialog(null, "密码长度不能少于6个字符！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (user.getUsertype() == null || user.getUsertype().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "用户类型不能为空！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        String[] allowedTypes = {"管理员", "社团", "普通用户"};
        boolean validType = false;
        for (String type : allowedTypes) {
            if (type.equals(user.getUsertype())) {
                validType = true;
                break;
            }
        }

        if (!validType) {
            JOptionPane.showMessageDialog(null, "用户类型不正确！", "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // 修复：社团信息验证与角色类型关联
        if ("社团".equals(user.getUsertype())) {
            // 社团用户必须填写社团名称
            if (user.getClubname() == null || user.getClubname().trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "社团用户必须填写社团名称！", "输入错误", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            if (user.getClubname().length() > 100) {
                JOptionPane.showMessageDialog(null, "社团名称长度不能超过100个字符！", "输入错误", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } else {
            // 非社团用户，清除社团信息
            user.setClubname(null);
        }

        if (user.getContact() != null && !user.getContact().trim().isEmpty()) {
            if (!user.getContact().matches("^1[3-9]\\d{9}$")) {
                JOptionPane.showMessageDialog(null, "手机号格式不正确！", "输入错误", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }

        return true;
    }

    /**
     * 注册用户
     */
    public boolean register(User user) {
        // 验证用户信息
        if (!validateUser(user)) {
            return false;
        }

        // 检查用户名是否已存在
        if (userDao.isUsernameExists(user.getUsername())) {
            JOptionPane.showMessageDialog(null, "用户名已存在，请选择其他用户名！", "注册失败", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // 设置默认状态
        if (user.getStatus() == null || user.getStatus().trim().isEmpty()) {
            user.setStatus("待审核");
        }

        // 设置创建时间
        user.setCreateTime(new Date());

        return userDao.addUser(user);
    }
}