package com.mysoft.ai.platform.module.oss.service.api;

import java.io.InputStream;

/**
 * OssService.
 * @author wgq
 * @since 2026/1/26 10:05
 */
public interface OssService {

    /**
     * 上传文件（InputStream方式）
     *
     * @param stream   文件流
     * @param fileName 文件名称含后缀
     * @param folder   存储的文件夹名称
     */
    String upload(InputStream stream, String fileName, String folder);

    /**
     * 上传文件（byte[]方式）
     *
     * @param bytes    文件字节数组
     * @param fileName 文件名称含后缀
     * @param folder   存储的文件夹名称
     */
    String upload(byte[] bytes, String fileName, String folder);

    /**
     * 删除文件
     *
     * @param fileName 文件名称含后缀
     * @param folder   文件目录
     * @return 是否删除成功
     */
    Boolean delete(String fileName, String folder);

    /**
     * 下载文件（InputStream方式）
     *
     * @param fileName 文件名称含后缀
     * @param folder   文件目录
     * @return 文件流
     */
    InputStream downloadToStream(String fileName, String folder);

    /**
     * 下载文件（byte[]方式）
     *
     * @param fileName 文件名称含后缀
     * @param folder   文件目录
     * @return 文件字节数组
     */
    byte[] downloadToBytes(String fileName, String folder);

}
