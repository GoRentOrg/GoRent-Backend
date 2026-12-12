package com.gorent.gorent.configurations;

import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Serves uploaded vehicle photos from the upload directory at /vehicle-images/**. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String imagesLocation;

    public WebConfig(@Value("${app.upload.dir}") String uploadDir) {
        Path root = Path.of(uploadDir).resolve("vehicle-images").toAbsolutePath().normalize();
        this.imagesLocation = root.toUri().toString();
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/vehicle-images/**")
                .addResourceLocations(imagesLocation.endsWith("/") ? imagesLocation : imagesLocation + "/");
    }
}
