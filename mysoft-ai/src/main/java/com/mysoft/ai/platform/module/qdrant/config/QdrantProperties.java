//package com.mysoft.ai.platform.module.qdrant.config;
//
//
//import lombok.Getter;
//import lombok.Setter;
//import org.springframework.boot.context.properties.ConfigurationProperties;
//import org.springframework.stereotype.Component;
//
///**
// * 配置属性绑定
// *
// * @author wgq
// * @since 2026/3/3 9:17
// */
//@Getter
//@Setter
//@Component
//@ConfigurationProperties(prefix = "ai.vectorstore.qdrant")
//public class QdrantProperties {
//
//    private String host;
//    private int port;
//    private String apiKey;
//
//    public String getBaseUrl() {
//        return String.format("http://%s:%d", host, port);
//    }
//}
