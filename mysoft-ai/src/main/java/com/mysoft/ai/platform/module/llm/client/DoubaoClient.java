//package com.mysoft.ai.platform.module.llm.client;
//
//
//import com.mysoft.ai.common.domain.DoubaoMultimodalRequest;
//import com.mysoft.ai.platform.module.llm.config.DoubaoConfig;
//import com.mysoft.ai.platform.module.llm.config.LLMProperties;
//import com.mysoft.ai.platform.module.llm.handler.DoubaoResponseHandler;
//import com.mysoft.common.core.util.IdUtils;
//import com.volcengine.ark.runtime.model.files.FileMeta;
//import com.volcengine.ark.runtime.model.files.UploadFileRequest;
//import com.volcengine.ark.runtime.model.responses.constant.ResponsesConstants;
//import com.volcengine.ark.runtime.model.responses.content.InputContentItemImage;
//import com.volcengine.ark.runtime.model.responses.content.InputContentItemText;
//import com.volcengine.ark.runtime.model.responses.event.outputtext.OutputTextDeltaEvent;
//import com.volcengine.ark.runtime.model.responses.event.outputtext.OutputTextDoneEvent;
//import com.volcengine.ark.runtime.model.responses.event.reasoningsummary.ReasoningSummaryTextDeltaEvent;
//import com.volcengine.ark.runtime.model.responses.event.response.ResponseCompletedEvent;
//import com.volcengine.ark.runtime.model.responses.item.ItemEasyMessage;
//import com.volcengine.ark.runtime.model.responses.item.MessageContent;
//import com.volcengine.ark.runtime.model.responses.request.CreateResponsesRequest;
//import com.volcengine.ark.runtime.model.responses.request.ResponsesInput;
//import com.volcengine.ark.runtime.service.ArkService;
//import jakarta.annotation.PostConstruct;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import org.springframework.web.multipart.MultipartFile;
//import reactor.core.publisher.Flux;
//import reactor.core.publisher.FluxSink;
//
//import java.io.File;
//import java.io.InputStream;
//import java.nio.file.Files;
//import java.nio.file.StandardCopyOption;
//import java.time.Duration;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.concurrent.TimeUnit;
//import java.util.concurrent.atomic.AtomicReference;
//import java.util.function.Consumer;
//
///**
// * DoubaoClient.
// *
// * @author wgq
// * @since 2026/1/22 11:05
// */
//@Slf4j
//@Service
//public class DoubaoClient {
//
//    private final DoubaoConfig config;
//    private volatile ArkService arkService;
//
//    public DoubaoClient(LLMProperties llmProperties) {
//        this.config = llmProperties.getDoubao();
//        validateConfig();
//    }
//
//    private void validateConfig() {
//        if (config == null) {
//            throw new IllegalStateException("豆包配置未找到");
//        }
//        if (config.getApiKey() == null || config.getApiKey().isBlank()) {
//            throw new IllegalStateException("豆包API密钥未配置");
//        }
//        if (config.getBaseUrl() == null || config.getBaseUrl().isBlank()) {
//            config.setBaseUrl("https://ark.cn-beijing.volces.com/api/v3");
//        }
//    }
//
//    @PostConstruct
//    public void init() {
//        try {
//            arkService = ArkService.builder()
//                    .apiKey(config.getApiKey())
//                    .baseUrl(config.getBaseUrl())
//                    .timeout(Duration.ofMillis(60000L))
//                    .connectTimeout(Duration.ofMillis(10000L))
//                    .build();
//            log.info("豆包多模态客户端初始化成功，模型: {}", config.getModelName());
//        } catch (Exception e) {
//            log.error("豆包多模态客户端初始化失败", e);
//        }
//    }
//
//    /**
//     * 同步分析多个
//     */
//    public String analyzeImages(List<MultipartFile> files, String prompt) {
//        validateFiles(files);
//        validatePrompt(prompt);
//        DoubaoMultimodalRequest request = DoubaoMultimodalRequest.builder().files(files).prompt(prompt).build();
//        return analyze(request);
//    }
//
//    /**
//     * 流式分析多个
//     */
//    public Flux<String> analyzeImagesStream(List<MultipartFile> files, String prompt) {
//        validateFiles(files);
//        validatePrompt(prompt);
//        DoubaoMultimodalRequest request = DoubaoMultimodalRequest.builder().files(files).prompt(prompt).build();
//        request.setStream(true);
//        return analyzeStream(request, null);
//    }
//
//    /**
//     * 流式分析多个（带回调）
//     */
//    public Flux<String> analyzeImagesStream(List<MultipartFile> files, String prompt, Consumer<String> completeCallback) {
//        validateFiles(files);
//        validatePrompt(prompt);
//        DoubaoMultimodalRequest request = DoubaoMultimodalRequest.builder().files(files).prompt(prompt).build();
//        request.setStream(true);
//        return analyzeStream(request, completeCallback);
//    }
//
//    /**
//     * 使用完整的请求对象进行分析
//     */
//    public String analyze(DoubaoMultimodalRequest request) {
//        validateRequest(request);
//
//        List<File> tempFiles = new ArrayList<>();
//        try {
//            // 上传所有文件并获取文件ID
//            List<String> fileIds = uploadFiles(request.getFiles(), tempFiles, request.getFileProcessingTimeout());
//            // 构建请求
//            CreateResponsesRequest arkRequest = buildArkRequest(request, fileIds, false);
//            // 发送请求并处理响应
//            return DoubaoResponseHandler.handleStreamEvents(arkService, arkRequest);
//        } catch (Exception e) {
//            log.error("豆包多模态分析失败", e);
//            throw new RuntimeException("豆包多模态分析失败: " + e.getMessage(), e);
//        } finally {
//            cleanupTempFiles(tempFiles);
//        }
//    }
//
//    /**
//     * 使用完整的请求对象进行流式分析
//     */
//    public Flux<String> analyzeStream(DoubaoMultimodalRequest request, Consumer<String> completeCallback) {
//        validateRequest(request);
//        return Flux.create(sink -> {
//            List<File> tempFiles = new ArrayList<>();
//            try {
//                // 上传所有文件并获取文件ID
//                List<String> fileIds = uploadFiles(request.getFiles(), tempFiles, request.getFileProcessingTimeout());
//                // 构建请求
//                CreateResponsesRequest arkRequest = buildArkRequest(request, fileIds, true);
//                // 流式处理（带回调）
//                AtomicReference<StringBuilder> contentBuilderRef = new AtomicReference<>(new StringBuilder());
//                DoubaoResponseHandler.handleStreamEventsToFlux(arkService, arkRequest, sink, contentBuilderRef, completeCallback);
//            } catch (Exception e) {
//                log.error("豆包流式多模态分析失败", e);
//                sink.error(e);
//            } finally {
//                cleanupTempFiles(tempFiles);
//            }
//        });
//    }
//
//    /**
//     * 处理流式事件
//     */
//    private void handleStreamEvent(Object event, FluxSink<String> sink, StringBuilder streamData) {
//        if (event instanceof ReasoningSummaryTextDeltaEvent) {
//            String delta = ((ReasoningSummaryTextDeltaEvent) event).getDelta();
//            sink.next(delta);
//            streamData.append(delta);
//        }
//        if (event instanceof OutputTextDeltaEvent) {
//            String delta = ((OutputTextDeltaEvent) event).getDelta();
//            sink.next(delta);
//            streamData.append(delta);
//        }
//        if (event instanceof OutputTextDoneEvent) {
//            sink.next("\n");
//        }
//        if (event instanceof ResponseCompletedEvent completedEvent) {
//            log.info("响应完成，使用情况: {}", completedEvent.getResponse().getUsage());
//            sink.complete();
//        }
//    }
//
//    /**
//     * 包装流式方法以支持回调
//     */
//    public Flux<String> analyzeStreamWithFullCallback(DoubaoMultimodalRequest request, Consumer<String> completeCallback) {
//        Flux<String> stream = analyzeStream(request, completeCallback);
//        StringBuilder streamData = new StringBuilder();
//
//        return stream.doOnNext(streamData::append)
//                .doOnComplete(() -> {
//                    if (completeCallback != null) {
//                        String allData = streamData.toString();
//                        log.info("流式分析完成，完整响应: {}", allData);
//                        try {
//                            completeCallback.accept(allData);
//                        } catch (Exception e) {
//                            log.error("回调执行失败", e);
//                        }
//                    }
//                })
//                .doOnError(error ->
//                        log.error("流式分析错误", error)
//                )
//                .doFinally(signalType ->
//                        log.info("流式分析结束: {}", signalType)
//                );
//    }
//
//    /**
//     * 上传文件并返回文件ID列表
//     */
//    private List<String> uploadFiles(List<MultipartFile> files, List<File> tempFiles, Integer timeoutSeconds) {
//        List<String> fileIds = new ArrayList<>();
//
//        for (MultipartFile multipartFile : files) {
//            File tempFile;
//            try {
//                // 创建临时文件
//                tempFile = createTempFile(multipartFile);
//                tempFiles.add(tempFile);
//                // 上传文件
//                FileMeta fileMeta = arkService.uploadFile(
//                        UploadFileRequest.builder()
//                                .file(tempFile)
//                                .purpose("user_data")
//                                .build());
//                // 等待文件处理完成
//                waitForFileProcessing(fileMeta, timeoutSeconds);
//                fileIds.add(fileMeta.getId());
//                log.info("文件上传成功: {} -> {}", multipartFile.getOriginalFilename(), fileMeta.getId());
//            } catch (Exception e) {
//                throw new RuntimeException("上传文件失败: " + multipartFile.getOriginalFilename(), e);
//            }
//        }
//        return fileIds;
//    }
//
//    /**
//     * 构建豆包SDK请求
//     */
//    private CreateResponsesRequest buildArkRequest(DoubaoMultimodalRequest request, List<String> fileIds, boolean stream) {
//        MessageContent.Builder contentBuilder = MessageContent.builder();
//        // 添加系统提示词（如果有）
//        if (request.getSystemPrompt() != null && !request.getSystemPrompt().isBlank()) {
//            contentBuilder.addListItem(
//                    InputContentItemText.builder()
//                            .text(request.getSystemPrompt())
//                            .build()
//            );
//        }
//        // 添加所有图片
//        for (String fileId : fileIds) {
//            contentBuilder.addListItem(InputContentItemImage.builder()
//                    .fileId(fileId)
//                    .build()
//            );
//        }
//        // 添加用户提示词
//        contentBuilder.addListItem(InputContentItemText.builder()
//                .text(request.getPrompt())
//                .build()
//        );
//        // 构建请求
//        return CreateResponsesRequest.builder()
//                .model(getModelName(request))
//                .stream(stream)
//                .input(ResponsesInput.builder()
//                        .addListItem(ItemEasyMessage.builder()
//                                .role(ResponsesConstants.MESSAGE_ROLE_USER)
//                                .content(contentBuilder.build())
//                                .build())
//                        .build())
//                .build();
//    }
//
//    /**
//     * 创建临时文件
//     */
//    private File createTempFile(MultipartFile multipartFile) throws Exception {
//        String originalFilename = multipartFile.getOriginalFilename();
//        String fileName = originalFilename != null ? originalFilename : "temp_file";
//        String suffix = fileName.contains(".") ? fileName.substring(fileName.lastIndexOf(".")) : ".tmp";
//        String prefix = fileName.contains(".") ? fileName.substring(0, fileName.lastIndexOf(".")) : "file";
//        if (prefix.length() < 3) {
//            prefix = prefix + "_" + IdUtils.randomUUID().substring(0, 4);
//        }
//        File tempFile = File.createTempFile(prefix, suffix);
//        // 复制文件内容
//        try (InputStream inputStream = multipartFile.getInputStream()) {
//            Files.copy(inputStream, tempFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
//        }
//        log.info("创建临时文件: {}", tempFile.getAbsolutePath());
//        return tempFile;
//    }
//
//    /**
//     * 等待文件处理完成
//     */
//    private void waitForFileProcessing(FileMeta fileMeta, Integer timeoutSeconds)
//            throws Exception {
//        int timeout = timeoutSeconds != null ? timeoutSeconds : config.getFileProcessingTimeout();
//        int maxRetries = Math.max(timeout / 2, 1);
//        int retryCount = 0;
//        while ("processing".equals(fileMeta.getStatus()) && retryCount < maxRetries) {
//            TimeUnit.SECONDS.sleep(2);
//            fileMeta = arkService.retrieveFile(fileMeta.getId());
//            retryCount++;
//        }
//        if ("processing".equals(fileMeta.getStatus())) {
//            throw new RuntimeException("文件处理超时: " + fileMeta.getId());
//        }
//        if ("failed".equals(fileMeta.getStatus())) {
//            throw new RuntimeException("文件处理失败: " + fileMeta.getId());
//        }
//        log.info("文件处理完成，状态: {}", fileMeta.getStatus());
//    }
//
//    /**
//     * 清理临时文件
//     */
//    private void cleanupTempFiles(List<File> tempFiles) {
//        if (tempFiles == null) {
//            return;
//        }
//        for (File tempFile : tempFiles) {
//            if (tempFile != null && tempFile.exists()) {
//                try {
//                    Files.deleteIfExists(tempFile.toPath());
//                    log.info("已删除临时文件: {}", tempFile.getAbsolutePath());
//                } catch (Exception e) {
//                    log.warn("临时文件删除失败: {}", tempFile.getAbsolutePath(), e);
//                    tempFile.deleteOnExit();
//                }
//            }
//        }
//    }
//
//    /**
//     * 获取模型名称
//     */
//    private String getModelName(DoubaoMultimodalRequest request) {
//        return request.getModelName() != null && !request.getModelName().isBlank() ? request.getModelName() : config.getModelName();
//    }
//
//    /**
//     * 验证请求
//     */
//    private void validateRequest(DoubaoMultimodalRequest request) {
//        if (request == null) {
//            throw new IllegalArgumentException("请求不能为空");
//        }
//        validatePrompt(request.getPrompt());
//        validateFiles(request.getFiles());
//    }
//
//    /**
//     * 验证提示词
//     */
//    private void validatePrompt(String prompt) {
//        if (prompt == null || prompt.isBlank()) {
//            throw new IllegalArgumentException("提示词不能为空");
//        }
//        if (prompt.length() > 1000) {
//            throw new IllegalArgumentException("提示词过长，最大1000字符");
//        }
//    }
//
//    /**
//     * 验证单个文件
//     */
//    private void validateFile(MultipartFile file) {
//        if (file == null || file.isEmpty()) {
//            throw new IllegalArgumentException("文件不能为空");
//        }
//        // 检查文件大小
//        long maxSize = 20 * 1024L * 1024L;
//        if (file.getSize() > maxSize) {
//            throw new IllegalArgumentException(String.format("文件 %s 超过大小限制（最大 %dMB）", file.getOriginalFilename(), 20));
//        }
////        // 检查文件类型
////        String contentType = file.getContentType();
////        if (contentType == null || !config.getSupportedImageTypes().contains(contentType.toLowerCase())) {
////            throw new IllegalArgumentException(
////                    String.format("不支持的文件类型: %s，支持的类型: %s",
////                            contentType, String.join(", ", config.getSupportedImageTypes()))
////            );
////        }
//    }
//
//    /**
//     * 验证文件列表
//     */
//    private void validateFiles(List<MultipartFile> files) {
//        if (files == null || files.isEmpty()) {
//            throw new IllegalArgumentException("文件列表不能为空");
//        }
//        if (files.size() > 5) {
//            throw new IllegalArgumentException(
//                    String.format("最多支持 %d 个文件", 5)
//            );
//        }
//        for (MultipartFile file : files) {
//            validateFile(file);
//        }
//    }
//}
