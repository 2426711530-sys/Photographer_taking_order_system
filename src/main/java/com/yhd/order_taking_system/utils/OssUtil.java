package com.yhd.order_taking_system.utils;


import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.PutObjectRequest;
import com.aliyun.oss.model.PutObjectResult;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Date;
import java.util.Iterator;
import java.util.UUID;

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
        assert originalFilename != null;

        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        String newFileName = UUID.randomUUID().toString().replace("-", "") + fileExtension;
        String objectName = folder + newFileName;

        // 调用压缩方法（压缩比例可自调）
        byte[] compressed = compressImage(file, 0.6f);
        ByteArrayInputStream bais = new ByteArrayInputStream(compressed);

        // 上传 OSS
        PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, objectName, bais);
        ossClient.putObject(putObjectRequest);

        return "https://" + bucketName + "." + endpoint + "/" + objectName;
    }

//图片压缩算法
public byte[] compressImage(MultipartFile file, float quality) throws IOException {
    BufferedImage image = ImageIO.read(file.getInputStream());
    if (image == null) throw new IOException("Invalid image");

    ByteArrayOutputStream baos = new ByteArrayOutputStream();

    // 使用 JPEG 有损压缩
    Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
    ImageWriter writer = writers.next();
    ImageWriteParam param = writer.getDefaultWriteParam();
    param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
    param.setCompressionQuality(quality);  // 0.0-1.0

    ImageOutputStream ios = ImageIO.createImageOutputStream(baos);
    writer.setOutput(ios);
    writer.write(null, new IIOImage(image, null, null), param);

    ios.close();
    writer.dispose();

    return baos.toByteArray();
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
        String objectName = folder + fileName;

        try (InputStream inputStream = file.getInputStream()) {
            // 调用压缩方法（压缩比例可自调）
            byte[] compressed = compressImage(file, 0.6f);
            ByteArrayInputStream bais = new ByteArrayInputStream(compressed);
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, objectName, bais);
            PutObjectResult result = ossClient.putObject(putObjectRequest);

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
