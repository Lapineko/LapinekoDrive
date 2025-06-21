package com.clouddrive.controller;

import com.clouddrive.dao.UserDAO;
import com.clouddrive.model.User;

import java.util.Date;
import java.util.List;

/**
 * 用户控制器类。
 * 负责处理用户账户相关的业务逻辑，如注册、登录、信息查询与修改、密码更改及用户删除等。
 * 此类通过 {@link UserDAO} 与数据库进行交互。
 */
public class UserController {
    private UserDAO userDAO;

    /**
     * 默认构造函数。
     * 初始化用户数据访问对象 ({@link UserDAO})。
     */
    public UserController() {
        userDAO = new UserDAO();
    }

    /**
     * 处理用户注册逻辑。
     *
     * @param username 用户名，必须唯一。
     * @param password 用户密码。
     * @param email 用户邮箱。
     * @param phone 用户手机号码。
     * @return 如果注册成功，返回包含新用户信息的 {@link User} 对象 (包含数据库生成的ID)；
     * 如果用户名已存在或注册失败，则返回 {@code null}。
     */
    public User register(String username, String password, String email, String phone) {
        // 检查用户名是否已存在
        if (userDAO.getUserByUsername(username) != null) {
            return null; // 用户名已存在，注册失败
        }

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(password);
        newUser.setEmail(email);
        newUser.setPhoneNumber(phone);
        newUser.setRegistrationDate(new Date());
        newUser.setLastLoginTime(null);
        newUser.setTotalSpace(1024 * 1024 * 1024 * 5L); // 为新用户分配默认5GB存储空间
        newUser.setUsedSpace(0L);                     // 初始已用空间为0

        boolean success = userDAO.addUser(newUser); // 将新用户信息添加到数据库
        if (success) {
            return userDAO.getUserByUsername(username); // 注册成功，返回包含ID的用户信息
        } else {
            return null; // 数据库添加失败
        }
    }

    /**
     * 处理用户登录逻辑。
     * 验证用户名和密码，如果成功，则更新用户的最后登录时间。
     *
     * @param username 用户名。
     * @param password 用户密码。
     * @return 如果登录成功，返回对应的 {@link User} 对象；否则返回 {@code null}。
     */
    public User login(String username, String password) {
        User user = userDAO.login(username, password);
        if (user != null) {
            // 更新最后登录时间
            user.setLastLoginTime(new Date());
            userDAO.updateUser(user);
        }
        return user;
    }

    /**
     * 根据用户ID获取用户信息。
     *
     * @param userId 用户的唯一ID。
     * @return 返回对应的 {@link User} 对象；如果未找到指定用户，则返回 {@code null}。
     */
    public User getUserInfo(int userId) {
        return userDAO.getUserById(userId);
    }

    /**
     * 根据用户名获取用户信息。
     *
     * @param username 用户名。
     * @return 返回对应的 {@link User} 对象；如果未找到指定用户，则返回 {@code null}。
     */
    public User getUserByUsername(String username) {
        return userDAO.getUserByUsername(username);
    }

    /**
     * 获取所有已注册的用户列表。
     *
     * @return 包含所有 {@link User} 对象的列表；如果没有任何用户，则返回空列表。
     */
    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    /**
     * 更新用户信息。
     * 调用此方法前，应确保传入的 {@link User} 对象包含有效的用户ID和需要更新的字段。
     *
     * @param user 包含待更新信息的用户对象。其ID必须有效。
     * @return 如果更新成功返回 {@code true}；否则返回 {@code false}。
     */
    public boolean updateUserInfo(User user) {
        return userDAO.updateUser(user);
    }

    /**
     * 更新指定用户的已用存储空间。
     *
     * @param userId 用户的唯一ID。
     * @param usedSpace 用户当前已使用的存储空间大小（以字节为单位）。
     * @return 如果更新成功返回 {@code true}；否则返回 {@code false}。
     */
    public boolean updateUserSpace(int userId, long usedSpace) {
        return userDAO.updateUserSpace(userId, usedSpace);
    }

    /**
     * 修改用户密码。
     * 在修改前会验证旧密码是否正确。
     *
     * @param userId 用户的唯一ID。
     * @param oldPassword 用户的当前密码。
     * @param newPassword 用户希望设置的新密码。
     * @return 如果旧密码正确且新密码更新成功，返回 {@code true}；否则返回 {@code false}。
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        User user = userDAO.getUserById(userId); // 根据ID获取用户信息
        // 检查用户是否存在且旧密码是否匹配
        if (user != null && user.getPassword().equals(oldPassword)) { // 注意：此处密码比较也应考虑加密后的情况
            user.setPassword(newPassword); // 设置新密码 (同样，生产环境应加密)
            return userDAO.updateUser(user); // 更新数据库中的用户信息
        }
        return false; // 用户不存在或旧密码错误
    }

    /**
     * 根据用户ID删除用户。
     *
     * @param userId 要删除用户的唯一ID。
     * @return 如果删除成功返回 {@code true}；否则返回 {@code false}。
     */
    public boolean deleteUser(int userId) {
        return userDAO.deleteUser(userId);
    }
}