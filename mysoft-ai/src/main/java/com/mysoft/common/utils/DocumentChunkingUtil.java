//package com.mysoft.common.utils;
//
//
//import com.mysoft.common.core.util.ObjectUtils;
//import org.apache.poi.xslf.usermodel.XMLSlideShow;
//import org.apache.poi.xslf.usermodel.XSLFSlide;
//import org.apache.poi.xwpf.usermodel.XWPFDocument;
//import org.apache.poi.xwpf.usermodel.XWPFParagraph;
//
//import java.io.IOException;
//import java.io.InputStream;
//import java.nio.file.Files;
//import java.nio.file.Paths;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//
///**
// * @author wgq
// * @since 2026/3/20 16:51
// */
//public class DocumentChunkingUtil {
//
//    // 配置分块参数
//    private static final int MAX_SEGMENT_SIZE = 500; // 每个块最大字符数
//    private static final int MAX_OVERLAP_SIZE = 50;  // 重叠字符数，保持上下文
//
//    private final RecursiveDocumentSplitter splitter;
//
//    public DocumentChunkingService() {
//        this.splitter = RecursiveDocumentSplitter.builder()
//                .maxSegmentSize(MAX_SEGMENT_SIZE)
//                .maxOverlapSize(MAX_OVERLAP_SIZE)
//                .build();
//    }
//
//    /**
//     * 主入口：根据文件路径自动选择策略
//     */
//    public List<TextSegment> processFile(String filePath) throws IOException {
//        String lowerPath = filePath.toLowerCase();
//
//        if (lowerPath.endsWith(".txt") || lowerPath.endsWith(".md")) {
//            return processTextFile(filePath);
//        } else if (lowerPath.endsWith(".pdf")) {
//            return processPdfFile(filePath);
//        } else if (lowerPath.endsWith(".docx") || lowerPath.endsWith(".doc")) {
//            return processWordFile(filePath);
//        } else if (lowerPath.endsWith(".pptx") || lowerPath.endsWith(".ppt")) {
//            return processPptFile(filePath);
//        } else if (lowerPath.endsWith(".xlsx") || lowerPath.endsWith(".xls")) {
//            return processExcelFile(filePath);
//        } else {
//            throw new IllegalArgumentException("不支持的文件类型: " + filePath);
//        }
//    }
//
//    // --- 1. TXT / Markdown 处理 ---
//    private List<TextSegment> processTextFile(String filePath) throws IOException {
//        String content = Files.readString(Paths.get(filePath));
//        Document document = Document.from(content, Map.of("source", filePath));
//        return splitter.split(document);
//    }
//
//    // --- 2. PDF 处理 (使用 LangChain4j 内置解析器) ---
//    private List<TextSegment> processPdfFile(String filePath) throws IOException {
//        // LangChain4j 提供的 PDFBox 解析器
//        Document document = new ApachePdfBoxDocumentParser().parse(Paths.get(filePath));
//        // 添加元数据
//        document.metadata().put("source", filePath);
//        document.metadata().put("file_type", "pdf");
//
//        return splitter.split(document);
//    }
//
//    // --- 3. Word (DOC/DOCX) 处理 (使用 Apache POI) ---
//    private List<TextSegment> processWordFile(String filePath) throws IOException {
//        List<String> paragraphs = new ArrayList<>();
//
//        try (InputStream fis = Files.newInputStream(Paths.get(filePath));
//             XWPFDocument doc = new XWPFDocument(fis)) {
//
//            for (XWPFParagraph paragraph : doc.getParagraphs()) {
//                String text = paragraph.getText();
//                if (!ObjectUtils.isBlank(text)) {
//                    paragraphs.add(text);
//                }
//            }
//        }
//
//        // 将提取出的段落合并成大文本，再交给分块器处理
//        // 注意：也可以自定义逻辑，比如每个大段落直接作为一个块，如果不超过长度限制
//        String fullText = String.join("\n\n", paragraphs);
//        Document document = Document.from(fullText, Map.of("source", filePath, "file_type", "word"));
//
//        return splitter.split(document);
//    }
//
//    // --- 4. PPT (PPTX) 处理 (按页切分策略) ---
//    private List<TextSegment> processPptFile(String filePath) throws IOException {
//        List<TextSegment> segments = new ArrayList<>();
//
//        try (InputStream fis = Files.newInputStream(Paths.get(filePath));
//             XMLSlideShow ppt = new XMLSlideShow(fis)) {
//
//            List<XSLFSlide> slides = ppt.getSlides();
//
//            for (int i = 0; i < slides.size(); i++) {
//                XSLFSlide slide = slides.get(i);
//                StringBuilder slideContent = new StringBuilder();
//
//                // 提取当前页的所有文本框内容
//                // 实际生产中建议这里也提取图片的 OCR 内容（需额外集成 OCR 库）
//                slideContent.append("[幻灯片页码: ").append(i + 1).append("]\n");
//
//                // 获取形状中的文本
//                slide.getShapes().forEach(shape -> {
//                    if (shape instanceof org.apache.poi.xslf.usermodel.XSLFTextShape) {
//                        slideContent.append(((org.apache.poi.xslf.usermodel.XSLFTextShape) shape).getText()).append("\n");
//                    }
//                });
//
//                String content = slideContent.toString().trim();
//                if (!ObjectUtils.isBlank(content)) {
//                    // PPT 策略：每一页作为一个独立的 Segment (或者如果一页太长，可以再内部切分)
//                    // 这里假设一页内容通常在 500 字以内，直接作为一个块，保留完整语义
//                    TextSegment segment = TextSegment.from(content);
//                    segment.metadata().put("source", filePath);
//                    segment.metadata().put("file_type", "ppt");
//                    segment.metadata().put("page_number", i + 1);
//                    segments.add(segment);
//                }
//            }
//        }
//        return segments;
//    }
//
//    // --- 5. Excel 处理 (按行转语义策略) ---
//    // 注意：Excel 不使用 RecursiveDocumentSplitter，因为会破坏行列关系
//    private List<TextSegment> processExcelFile(String filePath) {
//        List<TextSegment> segments = new ArrayList<>();
//
//        com.alibaba.excel.EasyExcel.read(filePath, new com.alibaba.excel.context.AnalysisContext() {
//        }).sheet().doRead();
//
//        try {
//            List<List<String>> allRows = com.alibaba.excel.EasyExcel.read(filePath)
//                    .headRowNumber(1) // 包含表头
//                    .sheet()
//                    .doReadSync(); // 读取所有数据到内存 (如果文件极大，请用 Listener 模式)
//
//            if (allRows.isEmpty()) return segments;
//
//            List<String> headers = allRows.get(0); // 第一行是表头
//
//            // 从第二行开始遍历数据
//            for (int i = 1; i < allRows.size(); i++) {
//                List<String> row = allRows.get(i);
//                StringBuilder sb = new StringBuilder();
//                sb.append("[数据记录]\n");
//
//                boolean hasData = false;
//                for (int j = 0; j < headers.size(); j++) {
//                    String header = headers.get(j);
//                    String value = (j < row.size()) ? row.get(j) : "";
//
//                    if (!ObjectUtils.isBlank(value)) {
//                        sb.append(header).append(": ").append(value).append("; ");
//                        hasData = true;
//                    }
//                }
//
//                if (hasData) {
//                    TextSegment segment = TextSegment.from(sb.toString());
//                    segment.metadata().put("source", filePath);
//                    segment.metadata().put("file_type", "excel");
//                    segment.metadata().put("row_index", i);
//                    segments.add(segment);
//                }
//            }
//        } catch (Exception e) {
//            throw new RuntimeException("Excel 解析失败", e);
//        }
//
//        return segments;
//    }
//
//
//}
