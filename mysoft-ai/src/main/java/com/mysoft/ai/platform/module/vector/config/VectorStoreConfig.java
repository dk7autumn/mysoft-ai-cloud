//package com.mysoft.ai.platform.module.vector.config;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import redis.clients.jedis.JedisPooled;
//
//public class VectorStoreConfig {
//
//    @Value("${ai.vectorstore.redis.index}")
//    protected String vectorRedisIndex;
//
//    @Value("${ai.vectorstore.redis.prefix}")
//    protected String vectorRedisPrefix;
//
//    @Bean
//    public JedisPooled jedisPooled(@Value("${ai.vectorstore.redis.host}") String host,
//                                   @Value("${ai.vectorstore.redis.port}") int port,
//                                   @Value("${ai.vectorstore.redis.password}") String password) {
//        return new JedisPooled(host, port, null, password);
//    }
//
//}
