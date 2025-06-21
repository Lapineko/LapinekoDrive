package com.clouddrive.controller;

import com.clouddrive.dao.CloudFileDAO;
import com.clouddrive.dao.UserDAO;
import com.clouddrive.model.CloudFile;
import com.clouddrive.model.User;
import com.clouddrive.util.HDFSUtil;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;

/**
 * 文件控制器类。
 * 负责处理与文件和目录相关的业务逻辑，包括上传、下载、创建、删除、重命名等操作，
 * 并与数据访问层（DAO）和HDFS工具类交互。
 */
public class FileController {
    private CloudFileDAO fileDAO;
    private UserDAO userDAO;

    /**
     * 构造函数，初始化DAO实例。
     */
    public FileController() {
        this.fileDAO = new CloudFileDAO();
        this.userDAO = new UserDAO();
    }

    /**
     * 上传文件到云盘。
     * 该方法会检查用户空间，生成唯一文件名，将文件上传到HDFS，
     * 并在数据库中记录文件信息，最后更新用户已用空间。
     *
     * @param file 本地要上传的 {@link File} 对象。
     * @param parentId 上传到的父目录ID (0 表示根目录)。
     * @param userId 执行操作的用户ID。
     * @return 上传成功后表示云文件的 {@link CloudFile} 对象。
     * @throws IOException 如果用户不存在、空间不足、HDFS操作失败或数据库操作失败。
     */
    public CloudFile uploadFile(File file, int parentId, int userId) throws IOException {
        User user = userDAO.getUserById(userId);
        if (user == null) {
            throw new IOException("用户不存在");
        }

        long fileSize = file.length();
        if (user.getUsedSpace() + fileSize > user.getTotalSpace()) {
            throw new IOException("空间不足");
        }

        String originalFileName = file.getName();
        // 为避免文件名冲突，生成唯一文件名 (实际存储名)
        String uniqueFileName = fileDAO.generateUniqueFileName(originalFileName, parentId, userId);

        String parentPath = "";
        if (parentId > 0) { // 获取父目录路径
            CloudFile parentDir = fileDAO.getFileById(parentId);
            if (parentDir != null) {
                parentPath = parentDir.getPath();
            }
        }

        // 构建文件在云盘中的逻辑路径和HDFS中的实际存储路径
        String filePath = parentPath.isEmpty() ? "/" + uniqueFileName : parentPath + "/" + uniqueFileName;
        String hdfsPath = "/user/" + user.getUsername() + filePath;

        String fileType = "未知";
        int dotIndex = originalFileName.lastIndexOf('.'); // 获取文件扩展名作为类型
        if (dotIndex > 0 && dotIndex < originalFileName.length() - 1) {
            fileType = originalFileName.substring(dotIndex + 1).toUpperCase();
        }

        HDFSUtil.uploadFile(file.getAbsolutePath(), hdfsPath); // 上传文件到HDFS

        CloudFile cloudFile = new CloudFile();
        cloudFile.setName(uniqueFileName); // 修改：文件名也使用唯一文件名
        cloudFile.setPath(filePath);        // 存储路径使用包含唯一文件名的路径
        cloudFile.setHdfsPath(hdfsPath);
        cloudFile.setSize(fileSize);
        cloudFile.setType(fileType);
        cloudFile.setUploadTime(new Date());
        cloudFile.setLastModified(new Date());
        cloudFile.setUserId(userId);
        cloudFile.setParentId(parentId);
        cloudFile.setDirectory(false);

        if (fileDAO.addFile(cloudFile)) { // 将文件信息保存到数据库
            updateUserSpaceUsage(userId); // 更新用户已用空间
            return cloudFile;
        } else {
            // 数据库操作失败，理论上应考虑删除已上传的HDFS文件以保持一致性，此处仅抛出异常
            throw new IOException("文件信息保存失败，但文件已上传到 HDFS");
        }
    }

    /**
     * 从云盘下载文件。
     *
     * @param file 要下载的 {@link CloudFile} 对象。
     * @param localPath 下载到本地的完整路径（包含文件名）。
     * @return 如果下载成功返回 {@code true}，否则 {@code false}。
     * @throws IOException 如果HDFS操作失败。
     */
    public boolean downloadFile(CloudFile file, String localPath) throws IOException {
        if (file == null || file.isDirectory()) { // 校验文件对象有效性且不能是目录
            return false;
        }
        HDFSUtil.downloadFile(file.getHdfsPath(), localPath); // 从HDFS下载文件
        return true;
    }

    /**
     * 在云盘中创建新目录。
     *
     * @param dirName 要创建的目录名称。
     * @param parentId 新目录所在的父目录ID (0 表示根目录)。
     * @param userId 执行操作的用户ID。
     * @return 创建成功后表示云目录的 {@link CloudFile} 对象。
     * @throws IOException 如果HDFS操作失败或数据库操作失败。
     */
    public CloudFile createDirectory(String dirName, int parentId, int userId) throws IOException {
        String uniqueDirName = fileDAO.generateUniqueFileName(dirName, parentId, userId); // 生成唯一的目录名

        String parentPath = "";
        if (parentId > 0) { // 获取父目录路径
            CloudFile parentDir = fileDAO.getFileById(parentId);
            if (parentDir != null) {
                parentPath = parentDir.getPath();
            }
        }

        // 构建目录在云盘中的逻辑路径和HDFS中的实际存储路径
        String dirPath = parentPath.isEmpty() ? "/" + uniqueDirName : parentPath + "/" + uniqueDirName;
        String hdfsPath = "/user/" + userDAO.getUserById(userId).getUsername() + dirPath;

        HDFSUtil.createDirectory(hdfsPath); // 在HDFS上创建目录

        CloudFile directory = new CloudFile();
        directory.setName(uniqueDirName); // 目录名使用唯一名
        directory.setPath(dirPath);
        directory.setHdfsPath(hdfsPath);
        directory.setSize(0L);
        directory.setType("DIR");
        directory.setUploadTime(new Date());
        directory.setLastModified(new Date());
        directory.setUserId(userId);
        directory.setParentId(parentId);
        directory.setDirectory(true);

        if (fileDAO.addFile(directory)) { // 将目录信息保存到数据库
            return directory;
        } else {
            HDFSUtil.deleteFileOrDirectory(hdfsPath, true); // 数据库保存失败，回滚HDFS操作
            throw new IOException("目录信息保存失败");
        }
    }

    /**
     * 删除云盘上的文件或目录。
     * 如果是目录，会递归删除其所有内容。
     *
     * @param file 要删除的 {@link CloudFile} 对象。
     * @return 如果删除成功返回 {@code true}，否则 {@code false}。
     * @throws IOException 如果HDFS操作失败。
     */
    public boolean deleteFile(CloudFile file) throws IOException {
        if (file == null) {
            return false;
        }

        if (file.isDirectory()) { // 如果是目录，递归删除其子项
            List<CloudFile> children = fileDAO.getFilesByParentId(file.getId(), file.getUserId());
            for (CloudFile child : children) {
                deleteFile(child); // 递归调用删除
            }
        }

        HDFSUtil.deleteFileOrDirectory(file.getHdfsPath(), file.isDirectory()); // 从HDFS删除文件或目录

        boolean result = fileDAO.deleteFile(file.getId()); // 从数据库删除记录
        if (result) {
            updateUserSpaceUsage(file.getUserId()); // 更新用户已用空间
        }
        return result;
    }

    /**
     * 获取指定父目录下属于特定用户的文件和目录列表。
     *
     * @param parentId 父目录ID (0 表示根目录)。
     * @param userId 用户ID。
     * @return 包含 {@link CloudFile} 对象的列表。
     */
    public List<CloudFile> getFilesByParentId(int parentId, int userId) {
        return fileDAO.getFilesByParentId(parentId, userId);
    }

    /**
     * 获取指定用户的所有目录。
     *
     * @param userId 用户ID。
     * @return 包含表示目录的 {@link CloudFile} 对象的列表。
     */
    public List<CloudFile> getAllDirectories(int userId) {
        return fileDAO.getDirectoriesByUserId(userId);
    }

    /**
     * 获取指定用户的所有文件（不包括目录）。
     *
     * @param userId 用户ID。
     * @return 包含表示文件的 {@link CloudFile} 对象的列表。
     */
    public List<CloudFile> getAllFiles(int userId) {
        return fileDAO.getFilesByUserId(userId);
    }

    /**
     * 根据关键字搜索指定用户的文件和目录。
     *
     * @param keyword 搜索关键字。
     * @param userId 用户ID。
     * @return 包含匹配到的 {@link CloudFile} 对象的列表。
     */
    public List<CloudFile> searchFiles(String keyword, int userId) {
        return fileDAO.searchFiles(keyword, userId);
    }

    /**
     * 更新指定用户的已用空间信息。
     * 该方法会重新计算用户所有文件的总大小并更新到数据库。
     *
     * @param userId 用户ID。
     * @return 如果更新成功返回 {@code true}，否则 {@code false}。
     */
    public boolean updateUserSpaceUsage(int userId) {
        try {
            long usedSpace = fileDAO.calculateUserUsedSpace(userId); // 计算用户当前已使用的总空间
            return userDAO.updateUserSpace(userId, usedSpace);     // 更新数据库中的用户空间信息
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 根据用户ID获取用户信息。
     *
     * @param userId 用户ID。
     * @return {@link User} 对象，如果未找到则返回 {@code null}。
     */
    public User getUserById(int userId) {
        return userDAO.getUserById(userId);
    }

    /**
     * 重命名云盘上的文件或目录。
     * 如果是目录，其子项的路径也会相应更新。
     *
     * @param file 要重命名的 {@link CloudFile} 对象。
     * @param newName 新的文件或目录名称（不含路径）。
     * @return 重命名成功后更新了信息的 {@link CloudFile} 对象。
     * @throws IOException 如果文件不存在、HDFS操作失败或数据库操作失败。
     */
    public CloudFile renameFile(CloudFile file, String newName) throws IOException {
        if (file == null) {
            throw new IOException("文件不存在");
        }

        // 生成不冲突的新文件名/目录名 (用于实际存储和路径构建)
        String uniqueNewName = fileDAO.generateUniqueFileName(newName, file.getParentId(), file.getUserId());

        String oldPath = file.getPath();
        String parentPath = "";
        int lastSlashIndex = oldPath.lastIndexOf('/');
        if (lastSlashIndex >= 0) { // 注意根目录下文件路径为 "/filename"，lastSlashIndex 为 0
            parentPath = oldPath.substring(0, lastSlashIndex); // 获取父路径
        }

        // 构建新的逻辑路径和HDFS路径
        String newPath = parentPath.isEmpty() && !uniqueNewName.startsWith("/") ? "/" + uniqueNewName : parentPath + "/" + uniqueNewName;
        if (parentPath.equals("/") && !uniqueNewName.startsWith("/")) { // 处理父路径为根目录的情况
            newPath = "/" + uniqueNewName;
        } else if (!parentPath.isEmpty() && !uniqueNewName.startsWith("/")) {
            newPath = parentPath + "/" + uniqueNewName;
        } else { // 根目录下的文件，或者uniqueNewName已经是绝对路径 (虽然不太可能由generateUniqueFileName产生)
            newPath = uniqueNewName;
        }


        String newHdfsPath = "/user/" + userDAO.getUserById(file.getUserId()).getUsername() + newPath;

        boolean hdfsResult = HDFSUtil.rename(file.getHdfsPath(), newHdfsPath); // 在HDFS上执行重命名
        if (!hdfsResult) {
            throw new IOException("HDFS重命名失败");
        }

        // 更新CloudFile对象的属性
        file.setName(newName); // 文件显示名称更新为用户提供的新名称
        file.setPath(newPath); // 路径更新为包含唯一新名称的路径
        file.setHdfsPath(newHdfsPath);
        file.setLastModified(new Date());

        if (fileDAO.updateFile(file)) { // 更新数据库中的文件信息
            if (file.isDirectory()) {
                updateChildrenPaths(file.getId(), oldPath, newPath, file.getUserId()); // 如果是目录，递归更新所有子项路径
            }
            return file;
        } else {
            HDFSUtil.rename(newHdfsPath, file.getHdfsPath()); // 数据库更新失败，回滚HDFS重命名操作
            throw new IOException("文件信息更新失败");
        }
    }

    /**
     * 递归更新指定目录下所有子文件和子目录的路径信息。
     * 此方法在父目录被重命名或移动时调用。
     *
     * @param parentId 父目录的ID。
     * @param oldParentPath 父目录旧的完整逻辑路径。
     * @param newParentPath 父目录新的完整逻辑路径。
     * @param userId 记录所属的用户ID，用于查询子项。
     * @throws IOException 如果数据库更新失败。
     */
    private void updateChildrenPaths(int parentId, String oldParentPath, String newParentPath, int userId) throws IOException {
        // 获取指定用户和父目录下的所有子项
        List<CloudFile> children = fileDAO.getFilesByParentId(parentId, userId);

        for (CloudFile child : children) {
            String oldChildPath = child.getPath();
            // 精确替换路径前缀，确保只替换父路径部分
            String newChildPath = newParentPath + oldChildPath.substring(oldParentPath.length());

            String oldChildHdfsPath = child.getHdfsPath();
            // HDFS路径的父路径部分通常是 /user/username + 逻辑父路径
            // 假设HDFS路径与逻辑路径有相同的后缀结构
            String hdfsUserBasePath = oldChildHdfsPath.substring(0, oldChildHdfsPath.indexOf(oldParentPath));
            String newChildHdfsPath = hdfsUserBasePath + newChildPath;


            child.setPath(newChildPath);
            child.setHdfsPath(newChildHdfsPath);
            child.setLastModified(new Date());

            if (!fileDAO.updateFile(child)) { // 更新数据库中的子项信息
                // 此处可以考虑更复杂的错误处理或事务回滚
                throw new IOException("更新子文件 '" + child.getName() + "' 的路径失败");
            }

            if (child.isDirectory()) {
                updateChildrenPaths(child.getId(), oldChildPath, newChildPath, userId); // 递归更新子目录的子项
            }
        }
    }
}