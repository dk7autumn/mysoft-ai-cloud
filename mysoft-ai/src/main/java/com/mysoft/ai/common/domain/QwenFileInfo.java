package com.mysoft.ai.common.domain;


import com.alibaba.fastjson2.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * 千问文件上传.
 *
 * @author wgq
 * @since 2026/1/29 16:01
 */
@Getter
@Setter
@AllArgsConstructor
public class QwenFileInfo {
    private String fileId;

    private String name;

    /**
     * 判断是否是图片
     */
    @JSONField(serialize = false)
    public boolean isImage() {
        if (name == null) return false;
        String lower = name.toLowerCase();
        return lower.endsWith(".jpg") || lower.endsWith(".jpeg") ||
                lower.endsWith(".png") || lower.endsWith(".webp") ||
                lower.endsWith(".bmp") || lower.endsWith(".gif");
    }

}
