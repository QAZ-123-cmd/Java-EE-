package edu.classscore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ClassScoreHub 启动类。
 * 运行后访问 http://localhost:8088/login
 */
@SpringBootApplication
public class ClassScoreHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClassScoreHubApplication.class, args);
    }
}
