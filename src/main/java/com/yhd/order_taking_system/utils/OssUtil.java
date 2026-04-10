package com.yhd.order_taking_system.utils;


import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.PutObjectRequest;
import com.yhd.order_taking_system.pojo.entity.FileUploadTask;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 阿里云OSS工具类
 */
@Component
public class OssUtil {

    @Value("${aliyun.oss.endpoint}")
    private String endpoint;

    @Value("${aliyun.oss.accessKeyId}")
    private String accessKeyId;

    @Value("${aliyun.oss.accessKeySecret}")
    private String accessKeySecret;

    @Value("${aliyun.oss.bucketName}")
    private String bucketName;

    private OSS ossClient;

    @Autowired
    private ThreadPoolExecutor threadPool;

    @Autowired
    private com.yhd.order_taking_system.mapper.FileUploadTaskMapper fileUploadTaskMapper;

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_SUCCESS = "SUCCESS";
    private static final String STATUS_FAILED = "FAILED";

    private final ConcurrentHashMap<Long, Object> taskLocks = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        // 创建OSSClient实例
        ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
    }

    /**
     * 上传文件
     *
     * @param file 文件
     * @param folder 文件夹路径，例如 "images/" 或 "documents/"
     * @return 文件访问URL
     * @throws IOException IO异常
     */
    public String uploadFile(MultipartFile file, String folder) throws IOException {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new IOException("originalFilename is empty");
        }

        String normalizedFolder = normalizeFolder(folder);
        String fileExtension = extractExtension(originalFilename);
        String baseName = UUID.randomUUID().toString().replace("-", "");
        String localFileName = baseName + fileExtension;
        String objectFileName = baseName + fileExtension;
        String objectName = normalizedFolder + objectFileName;
        //保存图片进入本地
        Path tempDir = Paths.get(System.getProperty("user.dir"), "src", "main", "resources", "temporary_storage");
        Files.createDirectories(tempDir);
        Path localPath = tempDir.resolve(localFileName);
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, localPath, StandardCopyOption.REPLACE_EXISTING);
        }
        //持久化数据库任务
        FileUploadTask task = new FileUploadTask();
        task.setLocalPath(localPath.toString());
        task.setObjectName(objectName);
        task.setOriginalName(originalFilename);
        task.setStatus(STATUS_PENDING);
        task.setRetryCount(0);
        task.setErrorMessage(null);
        fileUploadTaskMapper.insert(task);

        try {
            //获取当前taskId
            triggerUploadTask(task.getId());
        } catch (Exception ignored) {

        }

        return "https://" + bucketName + "." + endpoint + "/" + objectName;
    }

    public void triggerUploadTask(Long taskId) {
        if (taskId == null) {
            return;
        }
        try {
            //多线程进行处理
            threadPool.execute(() -> uploadByTaskId(taskId));
        } catch (Exception ignored) {
        }
    }

    private void uploadByTaskId(Long taskId) {
        Object lock = taskLocks.computeIfAbsent(taskId, k -> new Object());
        synchronized (lock) {
            try {
                //根据当前的任务Id去上锁执行
                FileUploadTask task = fileUploadTaskMapper.selectById(taskId);
                if (task == null) {
                    return;
                }
                if (STATUS_SUCCESS.equals(task.getStatus())) {
                    return;
                }
                if (!STATUS_PENDING.equals(task.getStatus()) && !STATUS_FAILED.equals(task.getStatus())) {
                    return;
                }
                if (task.getLocalPath() == null || task.getLocalPath().isBlank()) {
                    fileUploadTaskMapper.markFailed(taskId, "localPath is empty");
                    return;
                }

                Path localPath = Paths.get(task.getLocalPath());
                if (!Files.exists(localPath)) {
                    fileUploadTaskMapper.markFailed(taskId, "local file not found");
                    return;
                }
                try (InputStream inputStream = Files.newInputStream(localPath)) {
                    PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, task.getObjectName(), inputStream);
                    ossClient.putObject(putObjectRequest);
                }

                fileUploadTaskMapper.markSuccess(taskId);
                try {
                    Files.deleteIfExists(localPath);
                } catch (IOException ignored) {
                }
            } catch (Exception e) {
                String msg = e.getMessage();
                if (msg != null && msg.length() > 900) {
                    msg = msg.substring(0, 900);
                }
                fileUploadTaskMapper.markFailed(taskId, msg);
            } finally {
                taskLocks.remove(taskId, lock);
            }
        }
    }

    private String normalizeFolder(String folder) {
        if (folder == null || folder.isBlank()) {
            return "";
        }
        return folder.endsWith("/") ? folder : folder + "/";
    }

    private String extractExtension(String originalFilename) {
        int dotIndex = originalFilename.lastIndexOf(".");
        if (dotIndex < 0 || dotIndex == originalFilename.length() - 1) {
            return "";
        }
        return originalFilename.substring(dotIndex).toLowerCase();
    }

    /**
     * 上传文件（指定文件名）
     *
     * @param file 文件
     * @param folder 文件夹路径
     * @param fileName 文件名
     * @return 文件访问URL
     * @throws IOException IO异常
     */
    public String uploadFile(MultipartFile file, String folder, String fileName) throws IOException {
        String objectName = normalizeFolder(folder) + fileName;

        try (InputStream inputStream = file.getInputStream()) {
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, objectName, inputStream);
            ossClient.putObject(putObjectRequest);

            return "https://" + bucketName + "." + endpoint + "/" + objectName;
        }
    }

/**
 * 删除文件
 *
 * @param fileIdentifier 文件完整路径或URL，如 "images/2023/10/01/test.jpg" 或 "https://bucket-name.oss-cn-hangzhou.aliyuncs.com/images/2023/10/01/test.jpg"
 */
public void deleteFile(String fileIdentifier) {
    String objectName;

    // 如果传入的是完整URL，则提取objectName
    if (fileIdentifier != null && fileIdentifier.startsWith("https://")) {
        objectName = extractObjectNameFromUrl(fileIdentifier);
    } else {
        // 否则直接使用传入的值作为objectName
        objectName = fileIdentifier;
    }

    // 只有当objectName有效时才执行删除操作
    if (objectName != null && !objectName.isEmpty()) {
        ossClient.deleteObject(bucketName, objectName);
    }
}

/**
 * 从完整URL中提取OSS对象名称
 *
 * @param url 完整的文件访问URL
 * @return OSS对象名称，如果无法提取则返回null
 */
private String extractObjectNameFromUrl(String url) {
    if (url == null) {
        return null;
    }

    // 构造预期的URL前缀
    String prefix = "https://" + bucketName + "." + endpoint + "/";

    // 检查URL是否以预期前缀开始
    if (url.startsWith(prefix)) {
        // 提取objectName部分（去掉前缀）
        return url.substring(prefix.length());
    }

    return null;
}


    /**
     * 生成文件签名URL（用于私有文件访问）
     *
     * @param objectName 文件完整路径
     * @param expiration 过期时间（毫秒）
     * @return 签名URL
     */
    public String generatePresignedUrl(String objectName, long expiration) {
        Date expirationDate = new Date(System.currentTimeMillis() + expiration);
        URL url = ossClient.generatePresignedUrl(bucketName, objectName, expirationDate);
        return url.toString();
    }

    /**
     * 关闭OSSClient
     */
    public void shutdown() {
        if (ossClient != null) {
            ossClient.shutdown();
        }
    }
}
