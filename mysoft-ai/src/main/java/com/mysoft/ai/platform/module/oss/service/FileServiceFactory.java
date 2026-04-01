package com.mysoft.ai.platform.module.oss.service;

import com.mysoft.ai.platform.module.oss.config.OssType;
import com.mysoft.platform.exception.PlatformException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 文件存储策略工厂.
 *
 * @author wgq
 * @since 2026/1/26 10:03
 */
@Component
@Slf4j
public class FileServiceFactory {

    private final Map<OssType, FileService> serviceMap = new ConcurrentHashMap<>();

    @Autowired
    public FileServiceFactory(List<FileService> list) {
        // 自动注册所有策略
        for (FileService service : list) {
            OssType serviceType = service.getOssType();
            serviceMap.put(serviceType, service);
            log.info("注册OSS存储策略: {}", serviceType);
        }
    }

    public FileService getFileService(OssType type) {
        FileService service = serviceMap.get(type);
        if (service == null) {
            throw new PlatformException("未找到OSS存储策略: " + type);
        }
        return service;
    }

    public void registerFileService(OssType type, FileService service) {
        serviceMap.put(type, service);
    }

}
