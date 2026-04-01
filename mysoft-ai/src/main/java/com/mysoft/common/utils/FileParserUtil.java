package com.mysoft.common.utils;


import lombok.extern.slf4j.Slf4j;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.apache.tika.sax.BodyContentHandler;

import java.io.IOException;
import java.io.InputStream;

/**
 * 各种文档解析.
 *
 * @author wgq
 * @since 2026/3/19 16:45
 */
@Slf4j
public class FileParserUtil {

    public static String parseFromStream(InputStream inputStream, String fileName) {
        try {
            Parser parser = new AutoDetectParser();

            Metadata metadata = new Metadata();
            metadata.set(TikaCoreProperties.RESOURCE_NAME_KEY, fileName);

            BodyContentHandler handler = new BodyContentHandler(-1);

            ParseContext context = new ParseContext();

            parser.parse(inputStream, handler, metadata, context);
            return handler.toString();
        } catch (Exception e) {
            throw new RuntimeException("文件解析失败: " + e.getMessage(), e);
        } finally {
            try {
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException e) {
                log.error("关闭流失败:{}", e.getMessage());
            }
        }
    }
}
