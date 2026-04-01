//package com.mysoft.ai.platform.module.qdrant.service;
//
//
//import com.mysoft.ai.platform.module.qdrant.config.QdrantProperties;
//import com.mysoft.ai.platform.module.qdrant.vo.VectorSearchResult;
//import com.mysoft.common.core.util.ObjectUtils;
//import com.mysoft.platform.exception.PlatformException;
//import io.qdrant.client.*;
//import io.qdrant.client.grpc.Collections;
//import io.qdrant.client.grpc.JsonWithInt;
//import io.qdrant.client.grpc.Points;
//import io.qdrant.client.grpc.Points.PointStruct;
//import io.qdrant.client.grpc.Points.ScoredPoint;
//import io.qdrant.client.grpc.Points.SearchPoints;
//import jakarta.annotation.PostConstruct;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.ai.embedding.EmbeddingModel;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.stereotype.Service;
//
//import java.time.Duration;
//import java.util.*;
//import java.util.concurrent.TimeUnit;
//import java.util.stream.Collectors;
//
///**
// * qdrant 服务.
// *
// * @author wgq
// * @since 2026/3/3 9:19
// */
//@Service
//@Slf4j
//public class QdrantService {
//
//    private static final int VECTOR_SIZE = 1024;
//    private static final int CHUNK_SIZE = 700;
//    private static final int OVERLAP_SIZE = 50;
//
//    private static final Collections.Distance DISTANCE = Collections.Distance.Cosine;
//
//    private final QdrantClient qdrantClient;
//    private final QdrantProperties qdrantProperties;
//    private final EmbeddingModel embeddingModel;
//
//    public QdrantService(QdrantClient qdrantClient, QdrantProperties properties, @Qualifier("embeddingModel") EmbeddingModel embeddingModel) {
//        this.qdrantClient = qdrantClient;
//        this.qdrantProperties = properties;
//        this.embeddingModel = embeddingModel;
//    }
//
//    /**
//     * 创建集合.
//     */
//    public boolean createCollection(String collectionName) {
//        try {
//            List<String> existingCollections = listAllCollections();
//
//            if (existingCollections.contains(collectionName)) {
//                log.info("集合 [{}] 已存在于Qdrant服务器，无需创建", collectionName);
//                return true;
//            }
//
//            log.info("集合 [{}] 不存在，开始创建...", collectionName);
//
//            Collections.CreateCollection request = Collections.CreateCollection.newBuilder()
//                    .setCollectionName(collectionName)
//                    .setVectorsConfig(Collections.VectorsConfig.newBuilder()
//                            .setParams(Collections.VectorParams.newBuilder()
//                                    .setSize(VECTOR_SIZE)
//                                    .setDistance(DISTANCE)
//                                    .build())
//                            .build())
//                    .build();
//
//            boolean success = qdrantClient.createCollectionAsync(request)
//                    .get(30, TimeUnit.SECONDS)
//                    .getResult();
//            if (!success) {
//                log.error("创建集合失败: {}", collectionName);
//            } else {
//                log.info("成功创建集合: {}", collectionName);
//            }
//            return success;
//        } catch (Exception e) {
//            log.error("创建集合时发生异常: {}", collectionName, e);
//            throw new RuntimeException("创建集合失败: " + e.getMessage(), e);
//        }
//    }
//
//    /**
//     * 获取服务器上所有集合列表
//     */
//    @PostConstruct
//    public List<String> listAllCollections() {
//        try {
//            List<String> collections = qdrantClient.listCollectionsAsync()
//                    .get(10, TimeUnit.SECONDS);
//            log.debug("Qdrant服务器上现有集合: {}", collections);
//            return collections;
//        } catch (Exception e) {
//            log.error("获取集合列表失败", e);
//            throw new RuntimeException("获取集合列表失败", e);
//        }
//    }
//
//    /**
//     * 检查指定集合是否存在
//     */
//    public boolean collectionExists(String collectionName) {
//        try {
//            List<String> collections = listAllCollections();
//            return collections.contains(collectionName);
//        } catch (Exception e) {
//            log.error("检查集合 [{}] 是否存在时发生异常", collectionName, e);
//            return false;
//        }
//    }
//
//    /**
//     * 列出所有集合信息.
//     */
//    public void listCollectionsWithDetails() {
//        try {
//            List<String> collectionNames = listAllCollections();
//            log.info("Qdrant服务器上共有 {} 个集合:", collectionNames.size());
//
//            for (String name : collectionNames) {
//                try {
//                    Collections.CollectionInfo info = getCollectionInfo(name);
//                    Collections.VectorParams vectorParams = info.getConfig()
//                            .getParams()
//                            .getVectorsConfig()
//                            .getParams();
//                    log.info("  - 集合: {}, 向量维度: {}, 距离算法: {}, 点数: {}", name, vectorParams.getSize(), vectorParams.getDistance(), info.getPointsCount());
//                } catch (Exception e) {
//                    log.warn("  获取集合 [{}] 详细信息失败: {}", name, e.getMessage());
//                }
//            }
//        } catch (Exception e) {
//            log.error("列出集合失败", e);
//        }
//    }
//
//    /**
//     * 获取集合详细信息.
//     *
//     * @param collectionName 集合名称
//     * @return 集合信息
//     */
//    public Collections.CollectionInfo getCollectionInfo(String collectionName) {
//        try {
//            return qdrantClient.getCollectionInfoAsync(collectionName)
//                    .get(30, TimeUnit.SECONDS);
//        } catch (Exception e) {
//            log.error("获取集合 [{}] 信息失败", collectionName, e);
//            throw new RuntimeException("获取集合信息失败: " + e.getMessage(), e);
//        }
//    }
//
//    /**
//     * 删除集合.
//     */
//    public boolean deleteCollection(String collectionName) {
//        try {
//            if (!collectionExists(collectionName)) {
//                log.warn("集合 [{}] 不存在，无需删除", collectionName);
//                return true;
//            }
//            boolean success = qdrantClient.deleteCollectionAsync(collectionName)
//                    .get(30, TimeUnit.SECONDS)
//                    .getResult();
//            if (success) {
//                log.info("成功删除集合: {}", collectionName);
//            } else {
//                log.error("删除集合失败: {}", collectionName);
//            }
//            return success;
//        } catch (Exception e) {
//            log.error("删除集合 [{}] 时发生异常", collectionName, e);
//            throw new RuntimeException("删除集合失败: " + e.getMessage(), e);
//        }
//    }
//
//
//    /**
//     * 插入单条向量 (Upsert: 存在则更新，不存在则插入)
//     */
//    public void insertVector(String collectionName, List<Float> vector, Map<String, Object> payload) {
//        PointStruct point = buildPointStruct(vector, payload);
//        upsertToQdrant(collectionName, List.of(point));
//    }
//
//    /**
//     * 批量插入向量.
//     */
//    public void insertVectorsBatch(String collectionName, List<List<Float>> vectors, List<Map<String, Object>> payloads) {
//        if (vectors.size() != payloads.size()) {
//            throw new IllegalArgumentException("IDs, Vectors 和 Payloads 的大小必须一致");
//        }
//
//        List<PointStruct> points = new ArrayList<>();
//        for (int i = 0; i < payloads.size(); i++) {
//            points.add(buildPointStruct(vectors.get(i), payloads.get(i)));
//        }
//        upsertToQdrant(collectionName, points);
//    }
//
//    /**
//     * 更新向量（与插入相同，Qdrant的upsert会自动更新）
//     */
//    public void updateVector(String collectionName, List<Float> vector, Map<String, Object> payload) {
//        insertVector(collectionName, vector, payload);
//    }
//
//    /**
//     * 批量删除向量.
//     * qdrantService.deleteVectors("knowledge3", List.of("c76b52a5-83b4-4bc1-9fb9-7399f199a3d5", "b50621b9-a316-4d78-a686-1973e8237248"));.
//     */
//    public void deleteVectors(String collectionName, List<String> ids) {
//        try {
//            if (!collectionExists(collectionName)) {
//                log.info("集合 [{}] 不存在，无需删除", collectionName);
//                return;
//            }
//
//            List<Points.PointId> pointIds = ids.stream()
//                    .map(id -> Points.PointId.newBuilder()
//                            .setUuid(id)
//                            .build())
//                    .collect(Collectors.toList());
//
//            Points.DeletePoints deletePoints = Points.DeletePoints.newBuilder()
//                    .setCollectionName(collectionName)
//                    .setPoints(Points.PointsSelector.newBuilder()
//                            .setPoints(Points.PointsIdsList.newBuilder()
//                                    .addAllIds(pointIds))
//                            .build())
//                    .build();
//            Points.UpdateResult result = qdrantClient.deleteAsync(deletePoints)
//                    .get(100, TimeUnit.SECONDS);
//            log.info("成功删除 {} 个向量，状态: {}", ids.size(), result.getStatus());
//
//        } catch (Exception e) {
//            log.error("批量删除向量失败, 集合: {}, IDs: {}", collectionName, ids, e);
//            throw new RuntimeException("批量删除向量失败: " + e.getMessage(), e);
//        }
//    }
//
//    /**
//     * 根据条件删除向量.
//     * qdrantService.deleteVectorsByFilter("knowledge1", Map.of("document_id","9b535031-ac90-4778-b1b2-6ea86d73e675"));
//     */
//    public void deleteVectorsByFilter(String collectionName, Map<String, Object> conditions) {
//        try {
//            if (!collectionExists(collectionName)) {
//                log.info("集合 [{}] 不存在，无需删除", collectionName);
//                return;
//            }
//
//            Points.Filter.Builder filterBuilder = Points.Filter.newBuilder();
//            conditions.forEach((key, value) -> {
//                filterBuilder.addMust(Points.Condition.newBuilder()
//                        .setField(Points.FieldCondition.newBuilder()
//                                .setKey(key)
//                                .setMatch(Points.Match.newBuilder()
//                                        .setKeyword(value.toString())
//                                        .build())
//                                .build())
//                        .build());
//            });
//
//            Points.DeletePoints deletePoints = Points.DeletePoints.newBuilder()
//                    .setCollectionName(collectionName)
//                    .setPoints(Points.PointsSelector.newBuilder()
//                            .setFilter(filterBuilder.build())
//                            .build())
//                    .build();
//
//            Points.UpdateResult result = qdrantClient.deleteAsync(deletePoints)
//                    .get(100, TimeUnit.SECONDS);
//
//            log.info("根据条件删除向量完成，状态: {}", result.getStatus());
//
//        } catch (Exception e) {
//            log.error("根据条件删除向量失败, 集合: {}, 条件: {}", collectionName, conditions, e);
//            throw new RuntimeException("根据条件删除向量失败: " + e.getMessage(), e);
//        }
//    }
//
//    /**
//     * 根据条件查询向量.
//     * qdrantService.findVectorsByFilter("knowledge3", Map.of("source_name", "泰国旅游攻略(第二版)"), 0);
//     */
//    public List<VectorSearchResult> findVectorsByFilter(String collectionName, Map<String, Object> conditions, int limit) {
//        try {
//            if (!collectionExists(collectionName)) {
//                log.warn("集合 [{}] 不存在", collectionName);
//                return new ArrayList<>();
//            }
//
//            // 构建过滤条件
//            Points.Filter.Builder filterBuilder = Points.Filter.newBuilder();
//            conditions.forEach((key, value) -> {
//                filterBuilder.addMust(Points.Condition.newBuilder()
//                        .setField(Points.FieldCondition.newBuilder()
//                                .setKey(key)
//                                .setMatch(Points.Match.newBuilder()
//                                        .setKeyword(value.toString())
//                                        .build())
//                                .build())
//                        .build());
//            });
//
//            // 构建查询请求（使用Scroll/检索方式）
//            Points.ScrollPoints.Builder builder = Points.ScrollPoints.newBuilder()
//                    .setCollectionName(collectionName)
//                    .setFilter(filterBuilder.build())
//                    .setWithPayload(WithPayloadSelectorFactory.enable(true))
//                    .setWithVectors(WithVectorsSelectorFactory.enable(true));
//
//            if (!ObjectUtils.isEmpty(limit) && limit > 0) {
//                builder.setLimit(limit);
//            }
//            Points.ScrollPoints scrollPoints = builder.build();
//
//            // 执行查询
//            Points.ScrollResponse scrollResponse = qdrantClient.scrollAsync(scrollPoints)
//                    .get(30, TimeUnit.SECONDS);
//
//            List<VectorSearchResult> collect = scrollResponse.getResultList()
//                    .stream()
//                    .map(this::mapRetrievedPointToResult)
//                    .collect(Collectors.toList());
//
//            collect.sort(Comparator.comparingInt(doc -> {
//                Object val = doc.getPayload()
//                        .get("chunk_index");
//                if (val == null) {
//                    return 0;
//                }
//                return (val instanceof Integer) ? (Integer) val : Integer.parseInt(val.toString());
//            }));
//
//            return collect;
//
//        } catch (Exception e) {
//            log.error("条件查询失败, 集合: {}, 条件: {}", collectionName, conditions, e);
//            throw new RuntimeException("条件查询失败: " + e.getMessage(), e);
//        }
//    }
//
//    /**
//     * 根据ID获取向量.
//     * qdrantService.getVectorById("knowledge3", "42cdb512-ed05-43ea-b0f4-94e7db3467ed");.
//     */
//    public VectorSearchResult getVectorById(String collectionName, String id) {
//        try {
//            if (!collectionExists(collectionName)) {
//                throw new RuntimeException("集合不存在: " + collectionName);
//            }
//            Points.PointId pointId = Points.PointId.newBuilder()
//                    .setUuid(id)
//                    .build();
//            Points.GetPoints request = Points.GetPoints.newBuilder()
//                    .setCollectionName(collectionName)
//                    .addIds(pointId)
//                    .setWithPayload(WithPayloadSelectorFactory.enable(true))
//                    .setWithVectors(WithVectorsSelectorFactory.enable(true))
//                    .build();
//            List<Points.RetrievedPoint> retrievedPoints = qdrantClient.retrieveAsync(request, Duration.ofSeconds(30))
//                    .get();
//            if (retrievedPoints == null || retrievedPoints.isEmpty()) {
//                log.info("未找到向量, 集合: {}, ID: {}", collectionName, id);
//                return null;
//            }
//            return mapRetrievedPointToResult(retrievedPoints.get(0));
//        } catch (Exception e) {
//            log.error("获取向量失败, 集合: {}, ID: {}", collectionName, id, e);
//            throw new RuntimeException("获取向量失败: " + e.getMessage(), e);
//        }
//    }
//
//
//    /**
//     * 直接传入文件内容,自动创建集合,自动分割入库.
//     */
//    public void importDocument(String collectionName, List<String> chunks, String fileId, String fileName) {
//        createCollection(collectionName);
//
//        List<List<Float>> vectors = new ArrayList<>();
//        List<Map<String, Object>> payloads = new ArrayList<>();
//
//
//        for (int i = 0; i < chunks.size(); i++) {
//            String chunkText = chunks.get(i);
//            //调用大模型进行向量化
//            float[] embedArray = embeddingModel.embed(chunkText);
//            List<Float> vector = new ArrayList<>(embedArray.length);
//            for (float v : embedArray) {
//                vector.add(v);
//            }
//            vectors.add(vector);
//            //组装 Payload
//            Map<String, Object> payload = new HashMap<>();
//            payload.put("document_id", fileId);
//            payload.put("file_Name", fileName);
//            payload.put("chunk_index", i + 1);
//            payload.put("content", chunkText);
//            payload.put("create_time", System.currentTimeMillis());
//
//            payloads.add(payload);
//        }
//
//        //批量插入
//        this.insertVectorsBatch(collectionName, vectors, payloads);
//        log.info("文档 [{}] 的向量化及批量入库完成！", fileName);
//    }
//
//    /**
//     * 分块逻辑.
//     */
//    public List<String> splitText(String text) {
//
//        if (text == null || text.trim()
//                .isEmpty()) {
//            throw new PlatformException(500, "传入的文本为空");
//        }
//
//        List<String> chunks = new ArrayList<>();
//        int textLength = text.length();
//        int start = 0;
//
//        while (start < textLength) {
//            // 计算当前块的结束位置
//            int end = Math.min(start + CHUNK_SIZE, textLength);
//            // 截取文本
//            String chunk = text.substring(start, end);
//            chunks.add(chunk);
//            // 如果已经截取到末尾，结束循环
//            if (end == textLength) {
//                break;
//            }
//            //计算下一次截取的起始位置（减去重叠的部分）
//            start += (CHUNK_SIZE - OVERLAP_SIZE);
//        }
//        return chunks;
//    }
//
//    /**
//     * 文本相似度搜索.
//     * qdrantService.searchByText("knowledge1", "网红蜥蜴餐厅", 1);.
//     */
//    public List<VectorSearchResult> searchByText(String collectionName, String text, int limit) {
//        return searchByText(collectionName, text, limit, null);
//    }
//
//
//    /**
//     * 相似度搜索.
//     */
//    private List<VectorSearchResult> searchByText(String collectionName, String queryText, int limit, Map<String, Object> filter) {
//        try {
//            if (queryText == null || queryText.trim()
//                    .isEmpty()) {
//                log.warn("查询文本为空，返回空结果");
//                return new ArrayList<>();
//            }
//
//            if (!collectionExists(collectionName)) {
//                log.warn("集合 [{}] 不存在，无法搜索", collectionName);
//                return new ArrayList<>();
//            }
//
//            log.debug("开始向量化查询文本: {}", queryText);
//            long startTime = System.currentTimeMillis();
//
//            float[] embedArray = embeddingModel.embed(queryText);
//            List<Float> queryVector = new ArrayList<>(embedArray.length);
//            for (float v : embedArray) {
//                queryVector.add(v);
//            }
//
//            long embedTime = System.currentTimeMillis() - startTime;
//            log.debug("查询文本向量化完成，耗时: {}ms，向量维度: {}", embedTime, queryVector.size());
//
//            SearchPoints.Builder searchBuilder = SearchPoints.newBuilder()
//                    .setCollectionName(collectionName)
//                    .addAllVector(queryVector)
//                    .setLimit(limit)
//                    .setWithPayload(WithPayloadSelectorFactory.enable(true));
//
//            if (filter != null && !filter.isEmpty()) {
//                Points.Filter.Builder filterBuilder = Points.Filter.newBuilder();
//                filter.forEach((key, value) -> {
//                    filterBuilder.addMust(Points.Condition.newBuilder()
//                            .setField(Points.FieldCondition.newBuilder()
//                                    .setKey(key)
//                                    .setMatch(Points.Match.newBuilder()
//                                            .setKeyword(value.toString())
//                                            .build())
//                                    .build())
//                            .build());
//                });
//                searchBuilder.setFilter(filterBuilder.build());
//            }
//
//            long searchStartTime = System.currentTimeMillis();
//            List<ScoredPoint> scoredPoints = qdrantClient.searchAsync(searchBuilder.build())
//                    .get(100, TimeUnit.SECONDS);
//            long searchTime = System.currentTimeMillis() - searchStartTime;
//
//            log.info("向量搜索完成，集合: {}, 查询文本: {}, 返回数量: {}, 搜索耗时: {}ms", collectionName, queryText, scoredPoints.size(), searchTime);
//
//            return scoredPoints.stream()
//                    .map(this::mapScoredPointToResult)
//                    .collect(Collectors.toList());
//
//        } catch (Exception e) {
//            log.error("向量搜索失败, 集合: {}, 查询文本: {}", collectionName, queryText, e);
//            throw new RuntimeException("向量搜索失败: " + e.getMessage(), e);
//        }
//    }
//
//
//    // ================= 私有辅助方法 =================
//
//    /**
//     * 执行实际的插入请求
//     */
//    private void upsertToQdrant(String collectionName, List<PointStruct> points) {
//        try {
//            Points.UpdateResult result = qdrantClient.upsertAsync(collectionName, points)
//                    .get(30, TimeUnit.SECONDS);
//            log.info("向量 Upsert 完成，状态: {}", result.getStatus());
//        } catch (Exception e) {
//            log.error("向量 Upsert 失败", e);
//            throw new RuntimeException("向量 Upsert 失败", e);
//        }
//    }
//
//    /**
//     * 将 Java 数据组装成 Qdrant 的 PointStruct (gRPC结构)
//     */
//    private PointStruct buildPointStruct(List<Float> vector, Map<String, Object> payload) {
//        Points.PointId pointId = PointIdFactory.id(UUID.randomUUID());
//
//        PointStruct.Builder pointBuilder = PointStruct.newBuilder()
//                .setId(pointId)
//                .setVectors(VectorsFactory.vectors(vector));
//
//        // 转换并设置 Payload
//        if (payload != null && !payload.isEmpty()) {
//            Map<String, JsonWithInt.Value> qdrantPayload = new HashMap<>();
//            payload.forEach((key, value) -> {
//                // ValueFactory 会自动推断 String, Integer, Double, Boolean 等基本类型
//                JsonWithInt.Value qdrantValue = convertToQdrantValue(value);
//                qdrantPayload.put(key, qdrantValue);
//            });
//            pointBuilder.putAllPayload(qdrantPayload);
//        }
//
//        return pointBuilder.build();
//    }
//
//    /**
//     * 将 Qdrant 的 gRPC 搜索结果映射为自定义 DTO
//     */
//    private VectorSearchResult mapToSearchResult(ScoredPoint scoredPoint) {
//        VectorSearchResult result = new VectorSearchResult();
//
//        // 解析 ID
//        if (scoredPoint.getId()
//                .hasUuid()) {
//            result.setId(scoredPoint.getId()
//                    .getUuid());
//        } else if (scoredPoint.getId()
//                .hasNum()) {
//            result.setId(String.valueOf(scoredPoint.getId()
//                    .getNum()));
//        }
//
//        // 解析 Score
//        result.setScore(scoredPoint.getScore());
//
//        // 解析 Payload
//        Map<String, Object> payloadMap = new HashMap<>();
//        scoredPoint.getPayloadMap()
//                .forEach((key, qdrantValue) -> {
//                    payloadMap.put(key, extractValue(qdrantValue));
//                });
//        result.setPayload(payloadMap);
//
//        return result;
//    }
//
//    /**
//     * 将 Qdrant 的 JsonWithInt.Value 反向解析为 Java 的基础数据类型
//     */
//    private Object extractValue(JsonWithInt.Value value) {
//        switch (value.getKindCase()) {
//            case STRING_VALUE:
//                return value.getStringValue();
//            case INTEGER_VALUE:
//                return value.getIntegerValue();
//            case DOUBLE_VALUE:
//                return value.getDoubleValue();
//            case BOOL_VALUE:
//                return value.getBoolValue();
//            case LIST_VALUE:
//                return value.getListValue()
//                        .getValuesList()
//                        .stream()
//                        .map(this::extractValue)
//                        .collect(Collectors.toList());
//            default:
//                return null;
//        }
//    }
//
//    private JsonWithInt.Value convertToQdrantValue(Object value) {
//        if (value == null) {
//            return ValueFactory.nullValue();
//        }
//
//        if (value instanceof String) {
//            return ValueFactory.value((String) value);
//        } else if (value instanceof Integer) {
//            return ValueFactory.value((Integer) value);
//        } else if (value instanceof Long) {
//            return ValueFactory.value((Long) value);
//        } else if (value instanceof Float) {
//            return ValueFactory.value((Float) value);
//        } else if (value instanceof Double) {
//            return ValueFactory.value((Double) value);
//        } else if (value instanceof Boolean) {
//            return ValueFactory.value((Boolean) value);
//        } else {
//            // 其他类型默认转换为字符串
//            return ValueFactory.value(value.toString());
//        }
//    }
//
//
//    /**
//     * 将 ScoredPoint 映射为 VectorSearchResult
//     */
//    private VectorSearchResult mapScoredPointToResult(ScoredPoint scoredPoint) {
//        VectorSearchResult result = new VectorSearchResult();
//
//        // 解析 ID
//        if (scoredPoint.getId()
//                .hasUuid()) {
//            result.setId(scoredPoint.getId()
//                    .getUuid());
//        } else if (scoredPoint.getId()
//                .hasNum()) {
//            result.setId(String.valueOf(scoredPoint.getId()
//                    .getNum()));
//        }
//
//        // 解析 Score
//        result.setScore(scoredPoint.getScore());
//
//        // 解析 Payload
//        Map<String, Object> payloadMap = new HashMap<>();
//        scoredPoint.getPayloadMap()
//                .forEach((key, qdrantValue) -> {
//                    payloadMap.put(key, extractValue(qdrantValue));
//                });
//        result.setPayload(payloadMap);
//
//        return result;
//    }
//
//    /**
//     * 将 RetrievedPoint 映射为 VectorSearchResult
//     */
//    private VectorSearchResult mapRetrievedPointToResult(Points.RetrievedPoint retrievedPoint) {
//        VectorSearchResult result = new VectorSearchResult();
//
//        // 解析 ID
//        if (retrievedPoint.getId()
//                .hasUuid()) {
//            result.setId(retrievedPoint.getId()
//                    .getUuid());
//        } else if (retrievedPoint.getId()
//                .hasNum()) {
//            result.setId(String.valueOf(retrievedPoint.getId()
//                    .getNum()));
//        }
//
//        result.setScore(1.0f); // 精确匹配时分数为1
//
//        // 解析 Payload
//        Map<String, Object> payloadMap = new HashMap<>();
//        retrievedPoint.getPayloadMap()
//                .forEach((key, qdrantValue) -> {
//                    payloadMap.put(key, extractValue(qdrantValue));
//                });
//        result.setPayload(payloadMap);
//
//        return result;
//    }
//
//
//}
