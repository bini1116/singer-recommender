package com.singer;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 歌手推荐系统启动类
 * 
 * @author Singer System
 * @date 2025-01-04
 */
@SpringBootApplication
@MapperScan("com.singer.mapper")
public class SingerApplication {

    public static void main(String[] args) {
        SpringApplication.run(SingerApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("  歌手推荐系统启动成功！");
        System.out.println("  接口文档：http://localhost:8080/api");
        System.out.println("========================================\n");
    }

}

