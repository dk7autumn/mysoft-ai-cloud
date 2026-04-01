package com.mysoft.ai.platform.module.oss.service;

import com.mysoft.ai.platform.module.oss.config.OssConfig;
import com.mysoft.ai.platform.module.oss.config.OssType;
import com.mysoft.platform.exception.PlatformException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * 本地文件存储服务类
 *
 * @author wgq
 * @since 2026/1/26 10:05
 */
@Service
@ConditionalOnProperty(name = "platform.oss.type", havingValue = "LOCAL")
@Slf4j
public class LocalFileService implements FileService {

    private final OssConfig config;

    public LocalFileService(OssConfig config) {
        this.config = config;
    }

    @Override
    public OssType getOssType() {
        return OssType.LOCAL;
    }

    @Override
    public void upload(InputStream stream, String fileName, String folder) {
        String path = getFilePath(folder);
        String fullPath = path + fileName;
        log.debug("Local文件上传-Stream开始：{}", fullPath);

        try (InputStream in = stream) {
            // 创建目录
            Path directoryPath = Paths.get(path);
            if (!Files.exists(directoryPath)) {
                Files.createDirectories(directoryPath);
            }

            // 保存文件
            Path filePath = Paths.get(fullPath);
            Files.copy(in, filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            log.error("Local文件上传-Stream失败：{}", e.getMessage(), e);
            throw new PlatformException("Local文件上传-Stream失败，请检查配置信息");
        }
    }

    @Override
    public void upload(byte[] bytes, String fileName, String folder) {
        String path = getFilePath(folder);
        String fullPath = path + fileName;
        log.debug("Local文件上传-Byte开始：{}", fullPath);

        try {
            // 创建目录
            Path directoryPath = Paths.get(path);
            if (!Files.exists(directoryPath)) {
                Files.createDirectories(directoryPath);
            }

            // 保存文件
            Path filePath = Paths.get(fullPath);
            Files.write(filePath, bytes);
        } catch (Exception e) {
            log.error("Local文件上传-Byte失败：{}", e.getMessage(), e);
            throw new PlatformException("Local文件上传-Byte失败，请检查配置信息");
        }
    }

    @Override
    public Boolean delete(String fileName, String folder) {
        String path = getFilePath(folder);
        String fullPath = path + fileName;
        log.debug("Local文件删除开始：{}", fullPath);

        try {
            Path filePath = Paths.get(fullPath);
            boolean deleted = Files.deleteIfExists(filePath);

            if (deleted) {
                log.debug("文件删除成功：{}", fullPath);
            } else {
                log.warn("文件不存在，无需删除：{}", fullPath);
            }

            return deleted;
        } catch (Exception e) {
            log.error("Local文件删除失败：{}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public InputStream downloadToStream(String fileName, String folder) {
        String path = getFilePath(folder);
        String fullPath = path + fileName;
        log.debug("Local文件下载-Stream开始：{}", fullPath);

        try {
            Path filePath = Paths.get(fullPath);
            if (!Files.exists(filePath)) {
                throw new PlatformException("文件不存在：" + fullPath);
            }

            return Files.newInputStream(filePath);
        } catch (Exception e) {
            log.error("Local文件下载-Stream失败：{}", e.getMessage(), e);
            throw new PlatformException("Local文件下载-Stream失败：" + e.getMessage());
        }
    }

    @Override
    public byte[] downloadToBytes(String fileName, String folder) {
        String path = getFilePath(folder);
        String fullPath = path + fileName;
        log.debug("Local文件下载-Byte失败：{}", fullPath);

        try {
            Path filePath = Paths.get(fullPath);
            if (!Files.exists(filePath)) {
                throw new PlatformException("文件不存在：" + fullPath);
            }

            return Files.readAllBytes(filePath);
        } catch (Exception e) {
            log.error("Local文件下载-Byte失败：{}", e.getMessage(), e);
            throw new PlatformException("Local文件下载-Byte失败：" + e.getMessage());
        }
    }

    private String getFilePath(String folder) {
        String localPath = config.getLocalPath();
        if (localPath == null || localPath.isBlank()) {
            throw new IllegalArgumentException("请配置本地文件上传路径");
        }

        // 统一路径分隔符
        String basePath = localPath.replace("\\", "/");
        if (!basePath.endsWith("/")) {
            basePath += "/";
        }

        if (folder == null || folder.trim().isEmpty()) {
            return basePath;
        }
        folder = folder.trim().replaceAll("/+", "/");
        if (folder.startsWith("/")) {
            folder = folder.substring(1);
        }

        if (!folder.endsWith("/")) {
            folder += "/";
        }

        return basePath + folder;
    }

}