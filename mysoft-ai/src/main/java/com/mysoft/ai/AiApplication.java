package com.mysoft.ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication()
@ComponentScan(basePackages = "com.mysoft")
//@EnableDiscoveryClient
//@EnableFeignClients(basePackages = "com.mysoft.**.feign")
@Slf4j
@EnableAsync
public class AiApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiApplication.class, args);

        log.info("****************************************");
        log.info("***** application startup success! *****");
        log.info("****************************************");
    }

}
