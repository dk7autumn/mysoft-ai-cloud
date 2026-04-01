package com.mysoft.ai.platform.module.oss.controller;


import com.mysoft.ai.platform.base.PlatformBaseController;
import com.mysoft.ai.platform.module.attachment.domain.model.BizAttachmentModel;
import com.mysoft.common.core.assist.Assert;
import com.mysoft.common.core.util.IdUtils;
import com.mysoft.common.log.annotation.MethodLog;
import com.mysoft.platform.web.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * OSS附件接口.
 *
 * @author wgq
 * @since 2026/1/26 10:08
 */
@Tag(name = "平台-OSS附件接口", description = "平台-OSS附件接口")
@RestController
@RequestMapping(value = "/ai/oss")
@Slf4j
@MethodLog
public class OssController extends PlatformBaseController {

    // 可以预览的文件类型
    private static final Set<String> PREVIEW_FILE_TYPES = new HashSet<>(Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "webp", "svg", "ico",
            "pdf",
            "txt", "json"
    ));

    private static final Map<String, String> CONTENTTYPE_MAP = new HashMap<>();

    static {
        // 图片类型
        CONTENTTYPE_MAP.put("jpg", "image/jpeg");
        CONTENTTYPE_MAP.put("jpeg", "image/jpeg");
        CONTENTTYPE_MAP.put("png", "image/png");
        CONTENTTYPE_MAP.put("gif", "image/gif");
        CONTENTTYPE_MAP.put("bmp", "image/bmp");
        CONTENTTYPE_MAP.put("webp", "image/webp");
        CONTENTTYPE_MAP.put("svg", "image/svg+xml");
        CONTENTTYPE_MAP.put("ico", "image/x-icon");
        // PDF
        CONTENTTYPE_MAP.put("pdf", "application/pdf");
        // 文本类型
        CONTENTTYPE_MAP.put("txt", "text/plain;charset=UTF-8");
        CONTENTTYPE_MAP.put("json", "application/json;charset=UTF-8");
        CONTENTTYPE_MAP.put("xml", "application/xml;charset=UTF-8");
        CONTENTTYPE_MAP.put("csv", "text/csv;charset=UTF-8");
        CONTENTTYPE_MAP.put("html", "text/html;charset=UTF-8");
        CONTENTTYPE_MAP.put("htm", "text/html;charset=UTF-8");
        CONTENTTYPE_MAP.put("css", "text/css;charset=UTF-8");
        CONTENTTYPE_MAP.put("js", "application/javascript;charset=UTF-8");
        // Office文档
        CONTENTTYPE_MAP.put("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        CONTENTTYPE_MAP.put("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        CONTENTTYPE_MAP.put("pptx", "application/vnd.openxmlformats-officedocument.presentationml.presentation");
    }

    @Operation(summary = "上传文件", description = "上传文件")
    @PostMapping(value = "/upload")
    public Result<BizAttachmentModel> upload(@RequestParam("file") MultipartFile file,
                                             @RequestParam(value = "folder", defaultValue = "") String folder) {
        Assert.notNull(file, "file is null");

        String originalFileName = file.getOriginalFilename();
        String suffix = "";
        if (originalFileName != null && !originalFileName.isEmpty()) {
            int dotIndex = originalFileName.lastIndexOf('.');
            suffix = (dotIndex == -1) ? "" : originalFileName.substring(dotIndex);
        }

        Assert.notNull(file, "file is null");

        String fileId = IdUtils.simpleUUID();
        String fileName = fileId + suffix;

        try (InputStream inputStream = file.getInputStream()) {
            // 上传文件到OSS
            this.platformServiceFacade.getOssService().upload(inputStream, fileName, folder);

            // 保存附件元数据
            BizAttachmentModel model = new BizAttachmentModel();
            model.setFileId(fileId);
            model.setName(originalFileName);
            model.setSize(file.getSize());
            model.setSuffix(suffix);
            model.setFolder(folder);

            this.platformServiceFacade.getBizAttachmentService().save(model);

            return Result.ok(model);
        } catch (Exception e) {
            log.error("文件上传失败: {}", originalFileName, e);
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }

    @Operation(summary = "删除文件", description = "删除文件")
    @GetMapping(value = "/delete")
    public Result<Void> delete(@RequestParam("fileId") String fileId) {
        try {
            Assert.notNull(fileId, "fileId is null");

            BizAttachmentModel attachment = this.platformServiceFacade.getBizAttachmentService().getInfoByFileId(fileId);
            if (attachment == null) {
                log.warn("文件不存在: {}", fileId);
                return Result.ok(null);
            }

            String suffix = attachment.getSuffix();
            String folder = attachment.getFolder();

            // 先删除元数据，再删除物理文件
            this.platformServiceFacade.getBizAttachmentService().deleteByFileId(fileId);

            // 删除物理文件
            String fullFileName = attachment.getFileId() + suffix;
            platformServiceFacade.getOssService().delete(fullFileName, folder);

            return Result.ok(null);
        } catch (Exception e) {
            log.error("文件删除失败: fileId={}, msg={}", fileId, e.getMessage(), e);
            return Result.error("文件删除失败: " + e.getMessage());
        }
    }

    @Operation(summary = "附件预览", description = "附件预览")
    @GetMapping("/preview")
    public ResponseEntity<byte[]> preview(@RequestParam("fileId") String fileId) {
        try {
            Assert.notNull(fileId, "fileId is null");

            BizAttachmentModel attachment = this.platformServiceFacade.getBizAttachmentService().getInfoByFileId(fileId);
            if (attachment == null) {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.parseMediaType("text/plain;charset=UTF-8"));
                return ResponseEntity.ok()
                        .headers(headers)
                        .body("文件不存在".getBytes(StandardCharsets.UTF_8));
            }

            String suffix = attachment.getSuffix();
            String folder = attachment.getFolder();
            String fileName = attachment.getName();

            if (!isPreviewableFileType(suffix)) {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.parseMediaType("text/plain;charset=UTF-8"));
                return ResponseEntity.ok()
                        .headers(headers)
                        .body("当前文件类型不支持预览".getBytes(StandardCharsets.UTF_8));
            }

            byte[] fileBytes = platformServiceFacade.getOssService().downloadToBytes(fileId + suffix, folder);

            // 构建预览响应
            String contentType = getContentType(attachment.getSuffix());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(contentType));
            headers.setContentDisposition(ContentDisposition.inline()
                    .filename(fileName, StandardCharsets.UTF_8)
                    .build());
            headers.setCacheControl(CacheControl.maxAge(1, TimeUnit.HOURS));
            headers.set("X-Content-Type-Options", "nosniff");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(fileBytes);
        } catch (Exception e) {
            log.error("获取文件预览失败: fileId={}, msg={}", fileId, e.getMessage(), e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(("获取文件预览失败: " + e.getMessage()).getBytes(StandardCharsets.UTF_8));
        }
    }

    @Operation(summary = "文件下载", description = "文件下载")
    @GetMapping(value = "/download")
    public ResponseEntity<InputStreamResource> download(@RequestParam("fileId") String fileId) {
        Assert.notNull(fileId, "fileId is null");

        try {
            BizAttachmentModel attachment = this.platformServiceFacade.getBizAttachmentService().getInfoByFileId(fileId);
            if (null == attachment) {
                ByteArrayInputStream msg = new ByteArrayInputStream("文件元数据不存在".getBytes(StandardCharsets.UTF_8));
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .contentType(MediaType.TEXT_PLAIN)
                        .body(new InputStreamResource(msg));
            }

            String suffix = attachment.getSuffix();
            String folder = attachment.getFolder();
            String fileName = attachment.getName();

            InputStream fileStream = this.platformServiceFacade.getOssService().downloadToStream(fileId + suffix, folder);

            // 构建下载响应头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentDisposition(ContentDisposition.attachment()
                    .filename(fileName, StandardCharsets.UTF_8)
                    .build());
            headers.add("Cache-Control", "no-cache, no-store, must-revalidate");
            headers.add("Pragma", "no-cache");
            headers.add("Expires", "0");
            headers.add("Access-Control-Expose-Headers", "Content-Disposition");

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(attachment.getSize())
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(new InputStreamResource(fileStream));
        } catch (Exception e) {
            log.error("文件下载失败: fileId={}, msg={}", fileId, e.getMessage(), e);
            ByteArrayInputStream msg = new ByteArrayInputStream("文件下载失败".getBytes(StandardCharsets.UTF_8));
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(new InputStreamResource(msg));
        }
    }


    private boolean isPreviewableFileType(String suffix) {
        if (suffix == null || suffix.trim().isEmpty()) {
            return false;
        }
        String lowerSuffix = suffix.toLowerCase().replace(".", "");
        return PREVIEW_FILE_TYPES.contains(lowerSuffix);
    }

    private String getContentType(String suffix) {
        if (suffix == null || suffix.trim().isEmpty()) {
            return MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }
        String lowerSuffix = suffix.toLowerCase().replace(".", "");
        return CONTENTTYPE_MAP.getOrDefault(lowerSuffix, MediaType.APPLICATION_OCTET_STREAM_VALUE);
    }

}
