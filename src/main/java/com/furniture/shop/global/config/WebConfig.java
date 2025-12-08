package com.furniture.shop.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.HiddenHttpMethodFilter;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Bean
    public HiddenHttpMethodFilter hiddenHttpMethodFilter() {
        return new HiddenHttpMethodFilter();
    }
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        // 윈도우 경로 (뒤에 반드시 슬래시 필요)
        String uploadPath = "file:///C:/upload/files/";

            registry.addResourceHandler("/uploads/**") // 브라우저 접근 경로
                .addResourceLocations(uploadPath); // 실제 폴더
    }

}
