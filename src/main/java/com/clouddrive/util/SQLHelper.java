package com.clouddrive.util;

import java.sql.*;
import java.util.Properties;
import java.io.FileInputStream;
import java.io.IOException;

/**
 * 数据库工具类
 * 提供与数据库连接和操作的基本功能
 */
public class SQLHelper {
    private static final String CONFIG_FILE = "config/database.properties";
    private static String jdbcUrl;
    private static String username;
    private static String password;
    private static Properties properties = new Properties();
    private static Connection conn = null;

    static {
        try {
            // 从配置文件读取数据库连接信息
            properties.load(new FileInputStream(CONFIG_FILE));
            jdbcUrl = properties.getProperty("jdbc.url", "jdbc:mysql://localhost:3306");
            username = properties.getProperty("jdbc.username", "root");
            password = properties.getProperty("jdbc.password", "password");

            // 加载数据库驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取数据库连接
     * 
     * @return Connection对象
     * @throws SQLException SQL异常
     */
    private static Connection getConnection() throws SQLException {
        String url = jdbcUrl + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&characterEncoding=utf8&useUnicode=true";
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * 关闭数据库连接
     */
    public static void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 执行无参数查询操作
     *
     * @param sql SQL语句
     * @return 结果集
     */
    public static ResultSet executeQuery(String sql) {
        ResultSet rs = null;
        try {
            conn = getConnection();
            Statement cmd = conn.createStatement();
            rs = cmd.executeQuery(sql);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rs;
    }

    /**
     * 执行带参数的查询操作
     *
     * @param sql SQL语句
     * @param params 参数列表
     * @return 结果集
     */
    public static ResultSet executeQueryParams(String sql, Object... params) {
        ResultSet rs = null;
        Connection conn = null;
        try {
            conn = getConnection();
            PreparedStatement cmd = conn.prepareStatement(sql);

            for (int i = 0; i < params.length; i++) {
                Object param = params[i];
                if (param instanceof String) {
                    cmd.setString(i + 1, param.toString());
                } else if (param instanceof Integer) {
                    cmd.setInt(i + 1, (Integer) param);
                } else if (param instanceof Double) {
                    cmd.setDouble(i + 1, (Double) param);
                } else if (param instanceof Float) {
                    cmd.setFloat(i + 1, (Float) param);
                } else {
                    cmd.setObject(i + 1, param);
                }
            }

            rs = cmd.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
        return rs;
    }

    /**
     * 执行无参数更新操作（INSERT, UPDATE, DELETE）
     *
     * @param sql SQL语句
     * @return 受影响的行数
     */
    public static int executeUpdate(String sql) {
        int r = 0;
        try {
            Connection conn = DriverManager.getConnection(jdbcUrl, username, password);
            Statement cmd = conn.createStatement();
            r = cmd.executeUpdate(sql);
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return r;
    }

    /**
     * 执行带参数的更新操作（INSERT, UPDATE, DELETE）
     *
     * @param sql SQL语句
     * @param params 参数列表
     * @return 受影响的行数
     */
    public static int executeUpdateParams(String sql, Object... params) {
        int r = 0;
        Connection conn = null;
        try {
            conn = getConnection();
            PreparedStatement cmd = conn.prepareStatement(sql);

            for (int i = 0; i < params.length; i++) {
                Object param = params[i];
                if (param instanceof String) {
                    cmd.setString(i + 1, param.toString());
                } else if (param instanceof Integer) {
                    cmd.setInt(i + 1, (Integer) param);
                } else if (param instanceof Double) {
                    cmd.setDouble(i + 1, (Double) param);
                } else if (param instanceof Float) {
                    cmd.setFloat(i + 1, (Float) param);
                } else {
                    cmd.setObject(i + 1, param);
                }
            }

            r = cmd.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return r;
    }

    /**
     * 结果集处理器接口（保留原有功能，便于兼容现有代码）
     *
     * @param <T> 返回类型
     */
    public interface ResultSetProcessor<T> {
        /**
         * 处理结果集
         *
         * @param resultSet 结果集
         * @return 处理后的结果
         * @throws SQLException SQL异常
         */
        T process(ResultSet resultSet) throws SQLException;
    }

    /**
     * 执行查询并处理结果集（保留原有功能，便于兼容现有代码）
     *
     * @param sql SQL语句
     * @param processor 结果处理器
     * @param params 参数列表
     * @return
     */
    public static <T> T executeQuery(String sql, ResultSetProcessor<T> processor, Object... params) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = DriverManager.getConnection(jdbcUrl, username, password);
            statement = connection.prepareStatement(sql);

            // 设置参数
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }

            resultSet = statement.executeQuery();
            T result = processor.process(resultSet);

            if (resultSet != null) resultSet.close();
            if (statement != null) statement.close();
            if (connection != null) connection.close();

            return result;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
