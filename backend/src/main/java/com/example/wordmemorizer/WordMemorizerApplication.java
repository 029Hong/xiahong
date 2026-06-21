package com.example.wordmemorizer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 单词记忆本 - Spring Boot 后端启动类
 *
 * 提供RESTful API服务，支持：
 * - 单词的增删改查
 * - 模糊搜索
 * - 数据同步
 * - 复习记录管理
 */
@SpringBootApplication
public class WordMemorizerApplication {

    public static void main(String[] args) {
        SpringApplication.run(WordMemorizerApplication.class, args);
        System.out.println("========================================");
        System.out.println("  单词记忆本后端服务启动成功！");
        System.out.println("  API地址: http://localhost:8080/api");
        System.out.println("========================================");
    }
}
