package com.example.ojt_prj.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {



    /**
     * Cấu hình để phục vụ các file tĩnh (ví dụ: ảnh đã upload) từ một thư mục bên ngoài.
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Lấy đường dẫn tuyệt đối đến thư mục 'uploads' trong thư mục gốc của project
        String uploadDir = new File(System.getProperty("user.dir"), "uploads").getAbsolutePath();


        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadDir + File.separator);
    }
}

