package com.furniture.shop.global.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.HiddenHttpMethodFilter;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

//    private final FileConfig fileConfig;
    @Value("${config.upload.root}")
    private String filePath;

    @Bean
    public HiddenHttpMethodFilter hiddenHttpMethodFilter() {
        return new HiddenHttpMethodFilter();
    }
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        // 윈도우 경로 (뒤에 반드시 슬래시 필요)
//        String uploadPath = "file:" + fileConfig.getProductImage();

            registry.addResourceHandler("/uploads/**") // 브라우저 접근 경로
                .addResourceLocations("file:///" + filePath); // 실제 폴더
    }
}
