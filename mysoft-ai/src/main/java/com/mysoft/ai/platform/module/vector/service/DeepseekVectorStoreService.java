//package com.mysoft.ai.platform.module.vector.service;
//
//import org.springframework.ai.document.Document;
//import org.springframework.ai.vectorstore.SearchRequest;
//import org.springframework.ai.vectorstore.redis.RedisVectorStore;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//public class DeepseekVectorStoreService extends AbstractVectorStoreService {
//
//    @Qualifier("deepseekVectorStore")
//    @Autowired
//    private RedisVectorStore redisVectorStore;
//
//    /**
//     * 查找5个最高相似度的文档.
//     *
//     * @param message 查询信息
//     * @return List<Document>
//     */
//    @Override
//    public List<Document> getDocument(String message) {
//        SearchRequest searchRequest = SearchRequest.builder()
//                .query(message)
//                .topK(5)
//                .build();
//        return redisVectorStore.similaritySearch(searchRequest);
//    }
//
//    @Override
//    public void saveDocument(List<Document> list) {
//        redisVectorStore.add(list);
//    }
//
//}
