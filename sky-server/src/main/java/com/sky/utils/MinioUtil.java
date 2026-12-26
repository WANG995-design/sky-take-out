package com.sky.utils;

import com.sky.properties.MinioProperties;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.SetBucketPolicyArgs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;

/**
 * MinIO 文件上传工具
 */
@Component
@Slf4j
public class MinioUtil {

    @Autowired
    private MinioClient minioClient;

    @Autowired
    private MinioProperties minioProperties;

    private volatile boolean bucketReady = false;

    /**
     * 上传文件到 MinIO，返回可公开访问的 URL
     *
     * @param bytes       文件内容
     * @param objectName  对象名（文件名）
     * @param contentType 文件类型，如 image/jpeg
     * @return 图片可访问的 URL
     */
    public String upload(byte[] bytes, String objectName, String contentType) {
        try {
            String bucketName = minioProperties.getBucketName();
            if (!bucketReady) {
                ensureBucket(bucketName);
                bucketReady = true;
            }

            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .stream(new ByteArrayInputStream(bytes), bytes.length, -1)
                            .contentType(contentType == null ? "application/octet-stream" : contentType)
                            .build());

            String base = minioProperties.getPublicUrl();
            if (base == null || base.isBlank()) {
                base = minioProperties.getEndpoint();
            }
            if (base.endsWith("/")) {
                base = base.substring(0, base.length() - 1);
            }
            return base + "/" + bucketName + "/" + objectName;
        } catch (Exception e) {
            throw new RuntimeException("MinIO 上传失败：" + e.getMessage(), e);
        }
    }

    /**
     * 确保 bucket 存在，并设置为公开只读（浏览器才能通过 URL 直接访问图片）
     */
    private void ensureBucket(String bucketName) throws Exception {
        boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            log.info("已创建 MinIO bucket：{}", bucketName);
        }

        String policy = "{\"Version\":\"2012-10-17\",\"Statement\":[{\"Effect\":\"Allow\","
                + "\"Principal\":{\"AWS\":[\"*\"]},\"Action\":[\"s3:GetObject\"],"
                + "\"Resource\":[\"arn:aws:s3:::" + bucketName + "/*\"]}]}";
        minioClient.setBucketPolicy(SetBucketPolicyArgs.builder().bucket(bucketName).config(policy).build());
        log.info("MinIO bucket 已就绪：{}", bucketName);
    }

}
