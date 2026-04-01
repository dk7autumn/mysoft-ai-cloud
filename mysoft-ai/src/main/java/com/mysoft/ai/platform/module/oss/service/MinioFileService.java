package com.mysoft.ai.platform.module.oss.service;


import com.mysoft.ai.platform.module.oss.config.OssConfig;
import com.mysoft.ai.platform.module.oss.config.OssType;
import com.mysoft.platform.exception.PlatformException;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/**
 * MinioFileService.
 *
 * @author wgq
 * @since 2026/1/26 10:21
 */
@Service
@ConditionalOnProperty(name = "platform.oss.type", havingValue = "MINIO")
@Slf4j
public class MinioFileService implements FileService {

    private final OssConfig config;
    private final MinioClient client;

    public MinioFileService(OssConfig config) {
        this.config = config;
        client = MinioClient.builder().endpoint(config.getEndpoint()).credentials(config.getAccessKey(), config.getSecretKey()).build();
    }

    @Override
    public OssType getOssType() {
        return OssType.MINIO;
    }

    @Override
    public void upload(InputStream stream, String fileName, String folder) {
        String path = getFilePath(folder);
        String fullPath = path + fileName;
        log.debug("Minio文件上传-Stream开始：{}", fullPath);

        try {
            // 读取流到字节数组以获取准确大小
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int length;
            while ((length = stream.read(buffer)) != -1) {
                baos.write(buffer, 0, length);
            }
            byte[] bytes = baos.toByteArray();

            try (ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes)) {
                PutObjectArgs args = PutObjectArgs.builder().bucket(config.getBucketName()).object(fullPath).stream(inputStream, bytes.length, -1).build();
                client.putObject(args);
            }
        } catch (Exception e) {
            log.error("Minio文件上传-Stream失败：{}", fullPath, e);
            throw new PlatformException("Minio文件上传-Stream失败：" + e.getMessage());
        }
    }

    @Override
    public void upload(byte[] bytes, String fileName, String folder) {
        String path = getFilePath(folder);
        String fullPath = path + fileName;
        log.debug("Minio文件上传-Byte开始：{}", fullPath);

        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes)) {
            PutObjectArgs args = PutObjectArgs.builder().bucket(config.getBucketName()).object(fullPath).stream(inputStream, bytes.length, -1).build();
            client.putObject(args);
        } catch (Exception e) {
            log.error("Minio文件上传-Byte失败：{}", fullPath, e);
            throw new PlatformException("Minio文件上传-Byte失败：" + e.getMessage());
        }
    }

    @Override
    public Boolean delete(String fileName, String folder) {
        String path = getFilePath(folder);
        String fullPath = path + fileName;
        log.debug("Minio文件删除开始：{}", fullPath);

        try {
            RemoveObjectArgs args = RemoveObjectArgs.builder().bucket(config.getBucketName()).object(fullPath).build();
            client.removeObject(args);
            return true;
        } catch (Exception e) {
            log.error("Minio文件删除失败：{}", fullPath, e);
            throw new PlatformException("Minio文件删除失败：" + e.getMessage());
        }
    }

    @Override
    public InputStream downloadToStream(String fileName, String folder) {
        String path = getFilePath(folder);
        String fullPath = path + fileName;
        log.debug("Minio文件下载-Stream开始：{}", fullPath);

        try {
            GetObjectArgs args = GetObjectArgs.builder().bucket(config.getBucketName()).object(fullPath).build();
            InputStream response = client.getObject(args);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int length;
            try (InputStream originalStream = response) {
                while ((length = originalStream.read(buffer)) != -1) {
                    baos.write(buffer, 0, length);
                }
            }

            return new ByteArrayInputStream(baos.toByteArray());
        } catch (Exception e) {
            log.error("Minio文件下载-Stream失败：{}", fullPath, e);
            throw new PlatformException("Minio文件下载-Stream失败：" + e.getMessage());
        }
    }

    @Override
    public byte[] downloadToBytes(String fileName, String folder) {
        String path = getFilePath(folder);
        String fullPath = path + fileName;
        log.debug("Minio文件下载-Byte开始：{}", fullPath);

        try {
            GetObjectArgs args = GetObjectArgs.builder().bucket(config.getBucketName()).object(fullPath).build();
            try (InputStream stream = client.getObject(args); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[1024];
                int length;
                while ((length = stream.read(buffer)) != -1) {
                    out.write(buffer, 0, length);
                }
                return out.toByteArray();
            }
        } catch (Exception e) {
            log.error("Minio文件下载-Byte失败：{}", fullPath, e);
            throw new PlatformException("Minio文件下载-Byte失败：" + e.getMessage());
        }
    }

    private String getFilePath(String folder) {
        if (folder == null || folder.trim().isEmpty()) {
            return "";
        }

        folder = folder.trim().replaceAll("/+", "/");
        if (folder.startsWith("/")) {
            folder = folder.substring(1);
        }
        if (!folder.isEmpty() && !folder.endsWith("/")) {
            folder += "/";
        }

        return folder;
    }
}
