//package com.mysoft.ai.platform.module.vector.factory;
//
//
//import org.springframework.ai.document.Document;
//import org.springframework.ai.embedding.EmbeddingModel;
//import org.springframework.ai.vectorstore.SearchRequest;
//import org.springframework.ai.vectorstore.redis.RedisVectorStore;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.stereotype.Component;
//import redis.clients.jedis.JedisPooled;
//
//import java.util.*;
//import java.util.concurrent.ConcurrentHashMap;
//
///**
// * 动态redisstore工厂.
// *
// * @author wgq
// * @since 2026/2/4 11:08
// */
//@Component
//public class DynamicRedisVectorStoreFactory {
//
//    private static final Integer CHUNK_SIZE = 700;
//    private static final Integer OVERLAP_SIZE = 50;
//    private static final String BASE_ROOT = "vector:";
//
//    private final JedisPooled jedisPooled;
//    private final EmbeddingModel embeddingModel;
//    private final Map<String, RedisVectorStore> storeCache = new ConcurrentHashMap<>();
//
//    public DynamicRedisVectorStoreFactory(JedisPooled jedisPooled, @Qualifier("qwenEmbeddingModel") EmbeddingModel embeddingModel) {
//        this.jedisPooled = jedisPooled;
//        this.embeddingModel = embeddingModel;
//    }
//
//    /**
//     * 获取指定前缀的RedisVectorStore实例.
//     */
//    public RedisVectorStore getStore(String indexName, String indexPrefix, String dataPrefix) {
//        String fullIndexPrefix = BASE_ROOT + indexPrefix + ":";
//        String fullDataPrefix = BASE_ROOT + dataPrefix + ":";
//
//        String cacheKey = indexName + ":" + fullDataPrefix;
//
//        return storeCache.computeIfAbsent(cacheKey, k -> {
//            RedisVectorStore store = RedisVectorStore.builder(jedisPooled, embeddingModel)
//                    .indexName(indexName)
//                    .prefix(fullDataPrefix) // 用于 add() 操作时的 key 前缀
//                    .metadataFields(
//                            new RedisVectorStore.MetadataField("chunk_index", RedisVectorStore.MetadataField.numeric("chunk_index").fieldType()),
//                            new RedisVectorStore.MetadataField("start_index", RedisVectorStore.MetadataField.numeric("start_index").fieldType()),
//                            new RedisVectorStore.MetadataField("end_index", RedisVectorStore.MetadataField.numeric("end_index").fieldType()),
//                            new RedisVectorStore.MetadataField("vector_store_prefix", RedisVectorStore.MetadataField.tag("vector_store_prefix").fieldType()))
//                    .initializeSchema(false) // 手动初始化
//                    .build();
//
//            // 确保索引存在，且监听的是公共父级前缀 fullIndexPrefix
//            ensureIndexInitialized(indexName, fullIndexPrefix);
//
//            return store;
//        });
//    }
//
//
//    private void ensureIndexInitialized(String indexName, String fullIndexPrefix) {
//        if (!indexExists(indexName)) {
//            RedisVectorStore.builder(jedisPooled, embeddingModel)
//                    .indexName(indexName)
//                    .prefix(fullIndexPrefix)
//                    .metadataFields(
//                            new RedisVectorStore.MetadataField("chunk_index", RedisVectorStore.MetadataField.numeric("chunk_index").fieldType()),
//                            new RedisVectorStore.MetadataField("start_index", RedisVectorStore.MetadataField.numeric("start_index").fieldType()),
//                            new RedisVectorStore.MetadataField("end_index", RedisVectorStore.MetadataField.numeric("end_index").fieldType()),
//                            new RedisVectorStore.MetadataField("vector_store_prefix", RedisVectorStore.MetadataField.tag("vector_store_prefix").fieldType()))
//                    .initializeSchema(true)
//                    .build()
//                    .afterPropertiesSet();
//        }
//    }
//
//    /**
//     * 检查索引是否存在.
//     */
//    private boolean indexExists(String indexName) {
//        try {
//            Set<String> indexes = jedisPooled.ftList();
//            return indexes.contains(indexName);
//        } catch (Exception e) {
//            return false;
//        }
//    }
//
//    /**
//     * 在整个索引中搜索（跨不同数据前缀）
//     */
//    public List<Document> searchInIndex(String indexName, String query) {
//        RedisVectorStore store = RedisVectorStore.builder(jedisPooled, embeddingModel)
//                .indexName(indexName)
//                .build();
//        SearchRequest searchRequest = SearchRequest.builder().query(query).topK(5).build();
//        return store.similaritySearch(searchRequest);
//    }
//
//    /**
//     * 在指定索引中搜索
//     */
//    public List<Document> searchInPrefix(String indexName, String query) {
//        RedisVectorStore store = RedisVectorStore.builder(jedisPooled, embeddingModel)
//                .indexName(indexName)
//                .build();
//        SearchRequest searchRequest = SearchRequest.builder().query("").topK(20).build();
////        SearchRequest searchRequest = SearchRequest.builder().query(query).topK(5).filterExpression("data_tag == '" + dataTag + "'").build();
//        return store.similaritySearch(searchRequest);
//    }
//
//    public List<Document> getAllDocument(String dataPrefix) {
//        String fullDataPrefix = BASE_ROOT + dataPrefix + ":";
//        Set<String> keys = jedisPooled.keys(fullDataPrefix + "*");
//        List<Document> documents = new ArrayList<>();
//        try {
//            if (keys != null && !keys.isEmpty()) {
//                for (String key : keys) {
//                    Object jsonResult = jedisPooled.jsonGet(key);
//                    Map<String, Object> map = (Map<String, Object>) jsonResult;
//                    String content = map.get("content").toString();
//                    double chunkIndex = Double.parseDouble(map.get("chunk_index").toString());
//                    double chunkSize = Double.parseDouble(map.get("chunk_size").toString());
//                    double startIndex = Double.parseDouble(map.get("start_index").toString());
//                    double endIndex = Double.parseDouble(map.get("end_index").toString());
//                    double overlapSize = Double.parseDouble(map.get("overlap_size").toString());
//                    double contentLength = Double.parseDouble(map.get("content_length").toString());
//                    String vectorStorePrefix = map.get("vector_store_prefix").toString();
//                    String dataTag = map.get("data_tag").toString();
//                    Map<String, Object> metadata = new HashMap<>();
//                    metadata.put("chunk_index", chunkIndex);
//                    metadata.put("chunk_size", chunkSize);
//                    metadata.put("start_index", startIndex);
//                    metadata.put("end_index", endIndex);
//                    metadata.put("overlap_size", overlapSize);
//                    metadata.put("content_length", contentLength);
//                    metadata.put("vector_store_prefix", vectorStorePrefix);
//                    metadata.put("data_tag", dataTag);
//                    documents.add(new Document(key, content, metadata));
//                }
//            }
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//        documents.sort(Comparator.comparingDouble(doc -> {
//            Object val = doc.getMetadata().get("chunk_index");
//            if (val == null) {
//                return 0;
//            }
//            return (val instanceof Double) ? (Double) val : Double.parseDouble(val.toString());
//        }));
//        return documents;
//    }
//
////    public void deleteDocument(String prefix) {
////        RedisVectorStore redisVectorStore = getStore(prefix);
////        String dataPrefix = DATA_PREFIX + prefix;
////        Set<String> keys = jedisPooled.keys(dataPrefix + "*");
////        List<String> idsOnly = keys.stream().map(key -> key.substring(dataPrefix.length() + 1)).toList();
////        if (!idsOnly.isEmpty()) {
////            redisVectorStore.delete(idsOnly);
////        }
////    }
//
//    /**
//     * 彻底销毁指定前缀的索引和数据.
//     */
////    public void dropStore(String prefix) {
////        String indexName = INDEX_PREFIX + prefix.replace(":", "_");
////
////        try {
////            //  RedisSearch命令销毁索引及其关联的文档 (DD = Delete Documents)
////            // 某些旧版本的 Jedis 可能是 ftDropIndex(indexName, true)
////            jedisPooled.ftDropIndexDD(indexName);
////            System.out.println("成功销毁索引及数据: " + indexName);
////        } catch (Exception e) {
////            if (e.getMessage().contains("Unknown index")) {
////                System.err.println("索引不存在，无需销毁: " + indexName);
////            } else {
////                e.printStackTrace();
////            }
////        } finally {
////            storeCache.remove(prefix);
////        }
////    }
//
//    /**
//     * 分割文本并批量存储到指定前缀的向量库
//     */
//    public void splitAndSave(String indexName,String indexPrefix, String dataPrefix, String dataTag, String text) {
//        List<Document> chunkedDocuments = splitTextIntoChunks(text, indexName, dataTag);
//        RedisVectorStore vectorStore = getStore(indexName, indexPrefix, dataPrefix);
//        vectorStore.add(chunkedDocuments);
//    }
//
//    private List<Document> splitTextIntoChunks(String text, String indexName, String dataTag) {
//        List<Document> chunks = new ArrayList<>();
//
//        String cleanedText = text.replaceAll("\\s+", " ").trim();
//        int textLength = cleanedText.length();
//
//        if (textLength <= CHUNK_SIZE) {
//            Map<String, Object> metadata = createMetadata(indexName, dataTag, 1, 0, textLength);
//            chunks.add(new Document(cleanedText, metadata));
//            return chunks;
//        }
//
//        // 循环分割文本
//        int startIndex = 0;
//        int chunkIndex = 1;
//        while (startIndex < textLength) {
//            // 计算当前Chunk结束位置
//            int endIndex = Math.min(startIndex + CHUNK_SIZE, textLength);
//            // 截取Chunk内容
//            String chunkContent = cleanedText.substring(startIndex, endIndex);
//            // 创建元数据（标注Chunk信息，便于后续追溯）
//            Map<String, Object> metadata = createMetadata(indexName, dataTag, chunkIndex, startIndex, endIndex);
//            // 添加到列表
//            chunks.add(new Document(chunkContent, metadata));
//
//            // 计算下一个Chunk起始位置（叠加重叠长度）
//            int nextStartIndex = endIndex - OVERLAP_SIZE;
//            if (nextStartIndex + CHUNK_SIZE > textLength) {
//                if (textLength - nextStartIndex <= OVERLAP_SIZE) {
//                    startIndex = textLength;
//                } else {
//                    startIndex = nextStartIndex;
//                }
//            } else {
//                startIndex = nextStartIndex;
//            }
//            chunkIndex++;
//        }
//
//        return chunks;
//    }
//
//    private Map<String, Object> createMetadata(String prefix, String dataTag, int chunkIndex, int startIndex, int endIndex) {
//        Map<String, Object> metadata = new ConcurrentHashMap<>();
//        metadata.put("data_tag", dataTag);
//        metadata.put("vector_store_prefix", prefix);
//        metadata.put("chunk_index", chunkIndex);
//        metadata.put("start_index", startIndex);
//        metadata.put("end_index", endIndex);
//        metadata.put("chunk_size", CHUNK_SIZE);
//        metadata.put("overlap_size", OVERLAP_SIZE);
//        metadata.put("content_length", endIndex - startIndex);
//        return metadata;
//    }
//
//}
