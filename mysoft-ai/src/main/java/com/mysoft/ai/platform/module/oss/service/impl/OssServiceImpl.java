package com.mysoft.ai.platform.module.oss.service.impl;

import com.mysoft.ai.platform.module.oss.config.OssConfig;
import com.mysoft.ai.platform.module.oss.service.FileService;
import com.mysoft.ai.platform.module.oss.service.FileServiceFactory;
import com.mysoft.ai.platform.module.oss.service.api.OssService;
import org.springframework.stereotype.Service;

import java.io.InputStream;

/**
 * OSS服务实现类.
 *
 * @author wgq
 * @since 2026/1/26 10:05
 */

@Service
public class OssServiceImpl implements OssService {

    private final FileService fileService;

    public OssServiceImpl(OssConfig config, FileServiceFactory factory) {
        fileService = factory.getFileService(config.getType());
    }

    @Override
    public String upload(InputStream stream, String fileName, String folder) {
        fileService.upload(stream, fileName, folder);
        return fileName;
    }

    @Override
    public String upload(byte[] bytes, String fileName, String folder) {
        fileService.upload(bytes, fileName, folder);
        return fileName;
    }

    @Override
    public Boolean delete(String fileName, String folder) {
        return fileService.delete(fileName, folder);
    }

    @Override
    public InputStream downloadToStream(String fileName, String folder) {
        return fileService.downloadToStream(fileName, folder);
    }

    @Override
    public byte[] downloadToBytes(String fileName, String folder) {
        return fileService.downloadToBytes(fileName, folder);
    }
}
