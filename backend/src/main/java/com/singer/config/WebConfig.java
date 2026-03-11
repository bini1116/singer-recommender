package com.singer.config;

import com.singer.interceptor.AuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置
 *
 * @author Singer System
 * @date 2025-01-04
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Autowired
    private AuthInterceptor authInterceptor;
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                // 排除不需要认证的接口（公开访问）
                .excludePathPatterns(
                        // 认证相关
                        "/api/auth/register",
                        "/api/auth/login",
                        "/api/auth/refresh",
                        
                        // 歌手相关（只读操作不需要登录）
                        "/api/singers",              // GET 歌手列表
                        "/api/singers/*",            // GET 歌手详情（注意：POST/PUT/DELETE需要登录，在Controller中验证）
                        
                        // 评论相关（只读操作不需要登录）
                        "/api/reviews/singer/**",    // GET 查看歌手的评论列表
                        "/api/reviews/check/**",     // GET 检查是否已评论（可以未登录返回false）
                        
                        // 收藏相关
                        "/api/favorites/check/**",   // GET 检查是否已收藏（可以未登录返回false）
                        
                        // 推荐相关（公开）
                        "/api/recommend/hot",
                        "/api/recommend/personal",
                        "/api/recommend/similar/**",
                        
                        // 音乐推荐（公开）
                        "/api/music/**"
                );
    }
    
}
