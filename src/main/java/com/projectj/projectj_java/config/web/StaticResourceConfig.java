package com.projectj.projectj_java.config.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    @Value("${app.storage.product-images-dir:storage/product-images}")
    private String storageDirectory;

    @Value("${app.storage.product-images-public-path:/uploads/products}")
    private String publicPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path normalizedDirectory = Paths.get(storageDirectory).toAbsolutePath().normalize();
        String normalizedPublicPath = publicPath.startsWith("/") ? publicPath : "/" + publicPath;

        registry.addResourceHandler(normalizedPublicPath + "/**")
                .addResourceLocations(normalizedDirectory.toUri().toString());
    }
}