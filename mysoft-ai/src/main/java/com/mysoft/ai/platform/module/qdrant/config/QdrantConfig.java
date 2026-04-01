//package com.mysoft.ai.platform.module.qdrant.config;
//
//
//import io.qdrant.client.QdrantClient;
//import io.qdrant.client.QdrantGrpcClient;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
///**
// * qdrant配置类.
// *
// * @author wgq
// * @since 2026/3/3 9:18
// */
//@Configuration
//public class QdrantConfig {
//    @Bean
//    public QdrantClient qdrantClient(QdrantProperties properties) {
//        // 创建gRPC客户端连接
//        QdrantGrpcClient grpcClient = QdrantGrpcClient
//                .newBuilder(properties.getHost(), properties.getPort(), false)
//                .withApiKey(properties.getApiKey())
//                .build();
//        return new QdrantClient(grpcClient);
//    }
//
//}
