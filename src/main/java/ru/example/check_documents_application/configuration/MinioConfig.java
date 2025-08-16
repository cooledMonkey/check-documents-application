package ru.example.check_documents_application.configuration;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MinioConfig {

    @Value("${minio.login}")
    String minioLogin;

    @Value("${minio.password}")
    String minioPassword;

    @Value("${minio.url}")
    String minioUrl;

    @Bean
    public MinioClient getMinioClient() {
        return MinioClient.builder()
                .endpoint(minioUrl)
                .credentials(minioLogin, minioPassword)
                .build();
    }
}