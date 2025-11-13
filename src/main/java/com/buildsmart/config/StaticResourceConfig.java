package com.buildsmart.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve files from the uploads directory at /uploads/**
        // If uploadDir is ./uploads/receipts, map /uploads/** to the parent ./uploads/
        String baseDir = uploadDir;
        if (uploadDir.endsWith("/receipts")) {
            baseDir = uploadDir.substring(0, uploadDir.length() - "/receipts".length());
        }
        String location = "file:" + baseDir + "/";
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(location)
                .setCachePeriod(3600);
    }
}



