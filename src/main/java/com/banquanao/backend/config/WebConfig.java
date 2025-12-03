package com.banquanao.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // CORS configuration is good, keep it as is
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins("http://localhost:5173") // React dev server
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }

    // Existing injection for general uploads
    @Value("${file.upload-dir}")
    private String uploadDir;

    // NEW: Inject the path for video uploads
    @Value("${file.upload-video}")
    private String uploadVideoDir; // <--- ADD THIS LINE

        // ✅ NEW: directory for lesson assignments (file bài tập)
    @Value("${file.upload-lesson-assignment}")
    private String uploadLessonAssignmentDir;
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Handler for general uploads (e.g., images, documents)
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadDir + "/");

        // Handler for video uploads
        // This maps requests to /videos/** to the physical directory specified by uploadVideoDir
        registry.addResourceHandler("/videos/**") // <--- ADD THIS HANDLER
                .addResourceLocations("file:" + uploadVideoDir + "/");
                        // ✅ Handler for lesson assignments
        registry.addResourceHandler("/lesson-assignments/**")
                .addResourceLocations("file:" + uploadLessonAssignmentDir + "/");
    }
    }
