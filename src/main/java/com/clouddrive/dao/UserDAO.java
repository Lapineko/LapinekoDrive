package com.clouddrive.dao;

import com.clouddrive.model.User;
import com.clouddrive.util.SQLHelper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 用户数据访问对象
 * 处理用户相关的数据库操作
 */
public class UserDAO {

    /**
     * 添加新用户
     *
     * @param user 用户对象
     * @return 是否添加成功
     */
    public boolean addUser(User user) {
        String sql = "INSERT INTO users (username, password, email, phone_number, registration_date, last_login_time, total_space, used_space) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            int result = SQLHelper.executeUpdateParams(sql,
                    user.getUsername(),
                    user.getPassword(),
                    user.getEmail(),
                    user.getPhoneNumber(),
                    user.getRegistrationDate(),
                    user.getLastLoginTime(),
                    user.getTotalSpace(),
                    user.getUsedSpace());

            return result > 0;
        } catch (Exception e) {
            System.err.println("添加用户失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 通过ID查找用户
     *
     * @param id 用户ID
     * @return 用户对象，如果未找到则返回null
     */
    public User getUserById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";

        try {
            ResultSet rs = SQLHelper.executeQueryParams(sql, id);
            User user = null;
            if (rs.next()) {
                user = extractUserFromResultSet(rs);
            }
            rs.getStatement().getConnection().close();
            return user;
        } catch (Exception e) {
            System.err.println("查询用户失败: " + e.getMessage());
            return null;
        }
    }

    /**
     * 通过用户名查找用户
     *
     * @param username 用户名
     * @return 用户对象，如果未找到则返回null
     */
    public User getUserByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try {
            ResultSet rs = SQLHelper.executeQueryParams(sql, username);
            User user = null;
            if (rs.next()) {
                user = extractUserFromResultSet(rs);
            }
            rs.getStatement().getConnection().close();
            return user;
        } catch (Exception e) {
            System.err.println("查询用户失败: " + e.getMessage());
            return null;
        }
    }

    /**
     * 获取所有用户
     *
     * @return 用户列表
     */
    public List<User> getAllUsers() {
        String sql = "SELECT * FROM users";

        try {
            ResultSet rs = SQLHelper.executeQuery(sql);
            List<User> users = new ArrayList<>();
            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
            rs.getStatement().getConnection().close();
            return users;
        } catch (Exception e) {
            System.err.println("获取所有用户失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * 更新用户信息
     *
     * @param user 用户对象
     * @return 是否更新成功
     */
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET username = ?, password = ?, email = ?, phone_number = ?, " +
                "last_login_time = ?, total_space = ?, used_space = ? WHERE id = ?";

        try {
            int result = SQLHelper.executeUpdateParams(sql,
                    user.getUsername(),
                    user.getPassword(),
                    user.getEmail(),
                    user.getPhoneNumber(),
                    user.getLastLoginTime(),
                    user.getTotalSpace(),
                    user.getUsedSpace(),
                    user.getId());

            return result > 0;
        } catch (Exception e) {
            System.err.println("更新用户失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 更新用户已用空间
     *
     * @param userId 用户ID
     * @param usedSpace 已用空间
     * @return 是否更新成功
     */
    public boolean updateUserSpace(int userId, long usedSpace) {
        String sql = "UPDATE users SET used_space = ? WHERE id = ?";

        try {
            int result = SQLHelper.executeUpdateParams(sql, usedSpace, userId);
            return result > 0;
        } catch (Exception e) {
            System.err.println("更新用户空间失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 删除用户
     *
     * @param id 用户ID
     * @return 是否删除成功
     */
    public boolean deleteUser(int id) {
        String sql = "DELETE FROM users WHERE id = ?";

        try {
            int result = SQLHelper.executeUpdateParams(sql, id);
            return result > 0;
        } catch (Exception e) {
            System.err.println("删除用户失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 用户登录验证
     *
     * @param username 用户名
     * @param password 密码
     * @return 用户对象，如果验证失败则返回null
     */
    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try {
            ResultSet rs = SQLHelper.executeQueryParams(sql, username, password);
            User user = null;
            if (rs.next()) {
                user = extractUserFromResultSet(rs);
            }
            rs.getStatement().getConnection().close();
            return user;
        } catch (Exception e) {
            System.err.println("用户登录失败: " + e.getMessage());
            return null;
        }
    }

    /**
     * 从结果集中提取用户信息
     *
     * @param rs 结果集
     * @return 用户对象
     * @throws SQLException SQL异常
     */
    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setEmail(rs.getString("email"));
        user.setPhoneNumber(rs.getString("phone_number"));
        user.setRegistrationDate(new Date(rs.getTimestamp("registration_date").getTime()));

        if (rs.getTimestamp("last_login_time") != null) {
            user.setLastLoginTime(new Date(rs.getTimestamp("last_login_time").getTime()));
        }

        user.setTotalSpace(rs.getLong("total_space"));
        user.setUsedSpace(rs.getLong("used_space"));

        return user;
    }
}