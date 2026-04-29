package com.example.continuetask.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 将本地目录映射为 HTTP 静态资源，例如 {@code /image/xxx.jpg}。
 */
@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    @Value("${app.static-resources.image-location}")
    private String imageLocation;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = imageLocation;
        if (!location.endsWith("/")) {
            location = location + "/";
        }
        registry.addResourceHandler("/image/**").addResourceLocations(location);
    }
}
