package com.selfhealing.selenium.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${app.screenshot.dir:uploads/screenshots}")
    private String screenshotDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String absolutePath = Paths.get(screenshotDir).toAbsolutePath().toUri().toString();
        registry.addResourceHandler("/screenshots/**")
                .addResourceLocations(absolutePath);

        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/");
    }
}
