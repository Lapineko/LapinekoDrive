package com.clouddrive.dao;

import com.clouddrive.model.CloudFile;
import com.clouddrive.util.SQLHelper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 云盘文件数据访问对象 (DAO)。
 *此类封装了所有与文件和目录相关的数据库操作，
 *通过 {@link SQLHelper} 与数据库进行交互。
 */
public class CloudFileDAO {

    /**
     * 向数据库中添加新的文件或目录记录。
     *
     * @param file 包含待添加文件或目录信息的 {@link CloudFile} 对象。
     * @return 如果添加成功返回 {@code true}，否则返回 {@code false}。
     */
    public boolean addFile(CloudFile file) {
        String sql = "INSERT INTO files (name, path, hdfs_path, size, type, upload_time, last_modified, user_id, parent_id, is_directory) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"; // 定义插入数据的SQL语句

        try {
            // 执行参数化更新操作
            int result = SQLHelper.executeUpdateParams(sql,
                    file.getName(),
                    file.getPath(),
                    file.getHdfsPath(),
                    file.getSize(),
                    file.getType(),
                    file.getUploadTime(),
                    file.getLastModified(),
                    file.getUserId(),
                    file.getParentId(),
                    file.isDirectory());

            if (result > 0) { // 如果插入成功
                // 获取数据库自动生成的ID并设置回CloudFile对象
                ResultSet rs = SQLHelper.executeQuery("SELECT LAST_INSERT_ID()"); // MySQL特定函数获取最后插入的ID
                if (rs.next()) {
                    file.setId(rs.getInt(1));
                }
                rs.getStatement().getConnection().close();
                return true;
            }
            return false; // 插入影响行数为0，添加失败
        } catch (Exception e) {
            System.err.println("添加文件失败: " + e.getMessage());
            return false; // 发生异常，添加失败
        }
    }

    /**
     * 根据文件或目录的唯一ID从数据库中检索信息。
     *
     * @param id 要查找的文件或目录的ID。
     * @return 如果找到，返回对应的 {@link CloudFile} 对象；否则返回 {@code null}。
     */
    public CloudFile getFileById(int id) {
        String sql = "SELECT * FROM files WHERE id = ?"; // 定义按ID查询的SQL语句

        try {
            ResultSet rs = SQLHelper.executeQueryParams(sql, id);
            CloudFile file = null;
            if (rs.next()) {
                file = extractFileFromResultSet(rs); // 从ResultSet中提取数据到CloudFile对象
            }
            rs.getStatement().getConnection().close();
            return file;
        } catch (Exception e) {
            System.err.println("查询文件失败: " + e.getMessage());
            return null; // 发生异常，查询失败
        }
    }

    /**
     * 获取指定用户ID下的所有文件记录（不包括目录）。
     * 结果按上传时间降序排列。
     *
     * @param userId 用户的ID。
     * @return 包含该用户所有文件的 {@link CloudFile} 对象列表；如果出错或无文件则返回空列表。
     */
    public List<CloudFile> getFilesByUserId(int userId) {
        // 查询指定用户的文件，并按上传时间降序排序
        String sql = "SELECT * FROM files WHERE user_id = ? AND is_directory = 0 ORDER BY upload_time DESC";

        try {
            ResultSet rs = SQLHelper.executeQueryParams(sql, userId);
            List<CloudFile> files = new ArrayList<>();
            while (rs.next()) {
                files.add(extractFileFromResultSet(rs)); // 提取并添加到列表
            }
            rs.getStatement().getConnection().close();
            return files;
        } catch (Exception e) {
            System.err.println("获取用户文件失败: " + e.getMessage());
            return new ArrayList<>(); // 出错时返回空列表
        }
    }

    /**
     * 获取指定用户ID下的所有目录记录。
     * 结果按目录名称升序排列。
     *
     * @param userId 用户的ID。
     * @return 包含该用户所有目录的 {@link CloudFile} 对象列表；如果出错或无目录则返回空列表。
     */
    public List<CloudFile> getDirectoriesByUserId(int userId) {
        // 查询指定用户的目录，并按名称升序排序
        String sql = "SELECT * FROM files WHERE user_id = ? AND is_directory = 1 ORDER BY name";

        try {
            ResultSet rs = SQLHelper.executeQueryParams(sql, userId);
            List<CloudFile> directories = new ArrayList<>();
            while (rs.next()) {
                directories.add(extractFileFromResultSet(rs));
            }
            rs.getStatement().getConnection().close();
            return directories;
        } catch (Exception e) {
            System.err.println("获取用户目录失败: " + e.getMessage());
            return new ArrayList<>(); // 出错时返回空列表
        }
    }

    /**
     * 获取指定父目录下所有文件和目录的记录。
     * 可以选择是否限制用户ID。结果首先按是否为目录降序（目录在前），然后按名称升序排列。
     *
     * @param parentId 父目录的ID。
     * @param userId 用户的ID；如果为 -1，则不限制用户ID，查询该父ID下的所有项目。
     * @return 包含文件和目录的 {@link CloudFile} 对象列表；如果出错或无内容则返回空列表。
     */
    public List<CloudFile> getFilesByParentId(int parentId, int userId) {
        String sql;
        Object[] params;

        // 根据userId是否为-1，构造不同的SQL和参数
        if (userId == -1) { // 不限制用户ID的情况
            sql = "SELECT * FROM files WHERE parent_id = ? ORDER BY is_directory DESC, name";
            params = new Object[]{parentId};
        } else { // 限制用户ID的情况
            sql = "SELECT * FROM files WHERE parent_id = ? AND user_id = ? ORDER BY is_directory DESC, name";
            params = new Object[]{parentId, userId};
        }
        // "ORDER BY is_directory DESC, name" 确保目录显示在文件前面，然后按名称排序

        try {
            ResultSet rs = SQLHelper.executeQueryParams(sql, params);
            List<CloudFile> files = new ArrayList<>();
            while (rs.next()) {
                files.add(extractFileFromResultSet(rs));
            }
            rs.getStatement().getConnection().close();
            return files;
        } catch (Exception e) {
            System.err.println("获取目录文件失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * 更新数据库中已存在的文件或目录信息。
     *
     * @param file 包含更新后信息的 {@link CloudFile} 对象。其ID必须有效。
     * @return 如果更新成功返回 {@code true}，否则返回 {@code false}。
     */
    public boolean updateFile(CloudFile file) {
        String sql = "UPDATE files SET name = ?, path = ?, hdfs_path = ?, size = ?, type = ?, " +
                "last_modified = ?, parent_id = ? WHERE id = ?"; // 定义更新操作的SQL语句

        try {
            // 执行参数化更新
            int result = SQLHelper.executeUpdateParams(sql,
                    file.getName(),
                    file.getPath(),
                    file.getHdfsPath(),
                    file.getSize(),
                    file.getType(),
                    file.getLastModified(),
                    file.getParentId(),
                    file.getId());

            return result > 0; // 更新影响行数大于0表示成功
        } catch (Exception e) {
            System.err.println("更新文件失败: " + e.getMessage());
            return false; // 发生异常，更新失败
        }
    }

    /**
     * 根据文件或目录的ID从数据库中删除记录。
     *
     * @param id 要删除的文件或目录的ID。
     * @return 如果删除成功返回 {@code true}，否则返回 {@code false}。
     */
    public boolean deleteFile(int id) {
        String sql = "DELETE FROM files WHERE id = ?"; // 定义删除操作的SQL语句

        try {
            int result = SQLHelper.executeUpdateParams(sql, id); // 执行参数化删除
            return result > 0; // 删除影响行数大于0表示成功
        } catch (Exception e) {
            System.err.println("删除文件失败: " + e.getMessage());
            return false; // 发生异常，删除失败
        }
    }

    /**
     * 根据关键字在指定用户的记录中搜索文件和目录。
     * 搜索是基于名称的模糊匹配 (LIKE '%keyword%')。
     * 结果首先按是否为目录降序（目录在前），然后按名称升序排列。
     *
     * @param keyword 搜索关键字。
     * @param userId 用户的ID。
     * @return 包含匹配到的文件和目录的 {@link CloudFile} 对象列表；如果出错或无匹配则返回空列表。
     */
    public List<CloudFile> searchFiles(String keyword, int userId) {
        // SQL查询，使用LIKE进行模糊搜索，并按目录优先、名称排序
        String sql = "SELECT * FROM files WHERE user_id = ? AND name LIKE ? ORDER BY is_directory DESC, name";
        String searchKey = "%" + keyword + "%"; // 为关键字添加SQL通配符

        try {
            ResultSet rs = SQLHelper.executeQueryParams(sql, userId, searchKey);
            List<CloudFile> files = new ArrayList<>();
            while (rs.next()) {
                files.add(extractFileFromResultSet(rs));
            }
            rs.getStatement().getConnection().close();
            return files;
        } catch (Exception e) {
            System.err.println("搜索文件失败: " + e.getMessage());
            return new ArrayList<>(); // 出错时返回空列表
        }
    }

    /**
     * 计算并获取指定用户所有文件（不包括目录）的总大小。
     *
     * @param userId 用户的ID。
     * @return 用户所有文件的总大小（以字节为单位）；如果出错或用户无文件则返回 0。
     */
    public long getTotalFileSize(int userId) {
        // SQL查询，使用SUM聚合函数计算文件总大小，仅计算文件(is_directory = 0)
        String sql = "SELECT SUM(size) FROM files WHERE user_id = ? AND is_directory = 0";

        try {
            ResultSet rs = SQLHelper.executeQueryParams(sql, userId);
            long size = 0;
            if (rs.next()) {
                size = rs.getLong(1); // 获取SUM(size)的结果
            }
            rs.getStatement().getConnection().close(); // 关闭资源
            return size;
        } catch (Exception e) {
            System.err.println("获取用户文件总大小失败: " + e.getMessage());
            return 0; // 出错时返回0
        }
    }

    /**
     * 从 {@link ResultSet} 对象中提取数据，并填充到一个新的 {@link CloudFile} 对象中。
     * 这是一个辅助方法，用于将数据库查询结果转换为模型对象。
     *
     * @param rs 包含单行文件或目录数据的 {@link ResultSet}。
     * @return 根据ResultSet当前行数据创建的 {@link CloudFile} 对象。
     * @throws SQLException 如果从ResultSet中读取数据时发生SQL错误。
     */
    private CloudFile extractFileFromResultSet(ResultSet rs) throws SQLException {
        CloudFile file = new CloudFile();
        file.setId(rs.getInt("id"));
        file.setName(rs.getString("name"));
        file.setPath(rs.getString("path"));
        file.setHdfsPath(rs.getString("hdfs_path"));
        file.setSize(rs.getLong("size"));
        file.setType(rs.getString("type"));
        // 将Timestamp转换为java.util.Date
        file.setUploadTime(new Date(rs.getTimestamp("upload_time").getTime()));
        file.setLastModified(new Date(rs.getTimestamp("last_modified").getTime()));
        file.setUserId(rs.getInt("user_id"));
        file.setParentId(rs.getInt("parent_id"));
        file.setDirectory(rs.getBoolean("is_directory"));

        return file;
    }

    /**
     * 计算指定用户的总已用存储空间。
     * 此方法当前直接调用 {@link #getTotalFileSize(int)} 实现。
     *
     * @param userId 用户的ID。
     * @return 用户已使用的总空间大小（以字节为单位）。
     */
    public long calculateUserUsedSpace(int userId) {
        return getTotalFileSize(userId); // 调用getTotalFileSize获取用户文件总大小
    }

    /**
     * 检查在指定用户的特定父目录下是否存在同名的文件或目录。
     *
     * @param name 要检查的名称。
     * @param parentId 父目录的ID。
     * @param userId 用户的ID。
     * @return 如果存在同名项则返回 {@code true}，否则返回 {@code false}。
     */
    public boolean isFileNameExists(String name, int parentId, int userId) {
        // SQL查询，计算匹配名称、父ID和用户ID的记录数量
        String sql = "SELECT COUNT(*) FROM files WHERE name = ? AND parent_id = ? AND user_id = ?";

        try {
            ResultSet rs = SQLHelper.executeQueryParams(sql, name, parentId, userId);
            boolean exists = false;
            if (rs.next()) {
                exists = rs.getInt(1) > 0; // 如果计数大于0，则表示存在
            }
            rs.getStatement().getConnection().close(); // 关闭资源
            return exists;
        } catch (Exception e) {
            System.err.println("检查文件名是否存在失败: " + e.getMessage());
        }
        return false; // 出错时默认认为不存在 (或可抛出异常)
    }

    /**
     * 为给定的原始文件名在特定用户和父目录下生成一个不冲突的唯一名称。
     * 如果原始名称已存在，则会在名称后附加 "(数字)" 后缀，例如 "file(1).txt"。
     *
     * @param originalName 原始文件或目录名称。
     * @param parentId 父目录的ID。
     * @param userId 用户的ID。
     * @return 保证在指定位置唯一的名称。
     */
    public String generateUniqueFileName(String originalName, int parentId, int userId) {
        // 首先检查原始文件名是否已存在
        if (!isFileNameExists(originalName, parentId, userId)) {
            return originalName; // 如果不存在，直接使用原始文件名
        }

        String baseName;
        String extension = "";

        // 分离文件名主体和扩展名
        int lastDotIndex = originalName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < originalName.length() - 1) { // 确保'.'不是第一个或最后一个字符
            baseName = originalName.substring(0, lastDotIndex);
            extension = originalName.substring(lastDotIndex);
        } else {
            baseName = originalName; // 没有有效扩展名
        }

        int counter = 1;
        String newName;
        // 循环生成 "basename(counter).extension" 格式的新文件名，直到找到一个不存在的
        do {
            newName = baseName + "(" + counter + ")" + extension;
            counter++;
        } while (isFileNameExists(newName, parentId, userId));

        return newName;
    }
}