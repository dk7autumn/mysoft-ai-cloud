package com.mysoft.ai.platform.module.llm.client;


import com.mysoft.ai.common.domain.LLMClientRequest;
import com.mysoft.ai.platform.module.llm.config.LLMProperties;
import com.mysoft.common.core.util.ObjectUtils;
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.core.http.StreamResponse;
import com.openai.models.chat.completions.ChatCompletionChunk;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import com.openai.models.files.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.function.Consumer;

/**
 * 千问文件客户端(配合file upload).
 *
 * @author wgq
 * @since 2026/1/23 15:13
 */
@Service
@Slf4j
public class QwenFileClient {

    private final OpenAIClient client;
    private final LLMProperties llmProperties;

    // 构造函数
    public QwenFileClient(LLMProperties llmProperties) {
        this.llmProperties = llmProperties;
        this.client = createClient();
    }

    private OpenAIClient createClient() {
        return OpenAIOkHttpClient.builder()
                .apiKey(llmProperties.getQwen().getApiKey())
                .baseUrl(llmProperties.getQwen().getBaseUrl() + "/v1")
                .build();
    }

    public Flux<String> analyse(LLMClientRequest request) {
        return Flux.create(sink -> {
            String fileMessage = "";
            if (!ObjectUtils.isEmpty(request.getFileIds())) {
                for (String fileId : request.getFileIds()) {
                    fileMessage += "fileid://" + fileId + ",";
                }
            }
            fileMessage = fileMessage.substring(0, fileMessage.length() - 1);
            ChatCompletionCreateParams chatParams = ChatCompletionCreateParams.builder()
                    .addSystemMessage(request.getSystemMessage())
                    .addSystemMessage(fileMessage)
                    .addUserMessage(request.getUserMessage())
                    .model(ObjectUtils.isBlank(request.getModelName()) ? "qwen-long" : request.getModelName())
                    .build();
            try {
                StreamResponse<ChatCompletionChunk> streamResponse = client.chat().completions().createStreaming(chatParams);
                // 将流式响应转换为 Flux
                streamResponse.stream().forEach(chunk -> {
                    String content = chunk.choices().get(0).delta().content().orElse("");
                    if (!content.isEmpty()) {
                        sink.next(content);
                    }
                });
                sink.complete();
            } catch (Exception e) {
                sink.error(e);
            }
        });
    }

    public Flux<String> analyse(LLMClientRequest request, Consumer<String> consumer) {
        StringBuilder streamData = new StringBuilder();
        return analyse(request)
                .doOnNext(chunk -> {
                    streamData.append(chunk);
                })
                .doOnComplete(() -> {
                    String allData = streamData.toString();
                    log.debug("文件分析完成：allData={}", allData);
                    // 完整消息回调
                    consumer.accept(allData);
                })
                .doFinally(signalType -> {
                    log.debug("文件分析结束：signalType={}", signalType);
                });
    }

    /**
     * 创建文件
     */
    public FileObject createFile(MultipartFile multipartFile) {
        // 验证文件
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new IllegalArgumentException("上传的文件不能为空");
        }
        // 验证文件大小（可选，例如限制为10MB）
        long maxSize = 10 * 1024 * 1024;
        if (multipartFile.getSize() > maxSize) {
            throw new IllegalArgumentException("文件大小不能超过10MB");
        }
        // 验证文件类型（可选）
        String originalFilename = multipartFile.getOriginalFilename();

        Path tempFile = null;
        try {
            // 创建临时文件
            tempFile = Files.createTempFile("qwen_upload_", getFileExtension(originalFilename));
            try (InputStream inputStream = multipartFile.getInputStream()) {
                Files.copy(inputStream, tempFile, StandardCopyOption.REPLACE_EXISTING);
            }
            if (!Files.exists(tempFile) || !Files.isReadable(tempFile)) {
                throw new Exception("临时文件创建失败");
            }
            FileCreateParams params = FileCreateParams.builder()
                    .file(tempFile)
                    .purpose(FilePurpose.of("file-extract"))
                    .build();
            FileObject fileObject = client.files().create(params);
            System.out.println("文件上传成功: " + fileObject);
            return fileObject;
        } catch (Exception e) {
            System.err.println("文件上传失败: " + e.getMessage());
            throw new RuntimeException("文件上传失败: " + e.getMessage(), e);
        } finally {
            // 清理临时文件
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                    log.info("临时文件已清理:{} ", tempFile);
                } catch (Exception e) {
                    log.info("临时文件清理失败:{} ", e.getMessage());
                }
            }
        }
    }

    /**
     * 获取文件
     */
    public FileObject getFile(String fileId) {
        try {
            // 创建文件下载参数
            FileRetrieveParams params = FileRetrieveParams.builder().fileId(fileId).build();
            FileObject fileObject = client.files().retrieve(params);
            return fileObject;
        } catch (Exception e) {
            throw new RuntimeException("获取文件失败", e);
        }
    }

    /**
     * 获取文件列表
     */
    public FileListPage listFiles() {
        try {
            FileListParams params = FileListParams.builder().limit(10).build();
            FileListPage fileListPage = client.files().list(params);
            return fileListPage;
        } catch (Exception e) {
            throw new RuntimeException("获取文件列表失败", e);
        }
    }

    /**
     * 删除文件
     */
    public void deleteFile(String fileId) {
        // 创建文件删除参数
        try {
            FileDeleteParams params = FileDeleteParams.builder().fileId(fileId).build();
            client.files().delete(params);
        } catch (Exception e) {
            throw new RuntimeException("文件删除失败", e);
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return ".tmp";
        }
        return filename.substring(filename.lastIndexOf("."));
    }
}
