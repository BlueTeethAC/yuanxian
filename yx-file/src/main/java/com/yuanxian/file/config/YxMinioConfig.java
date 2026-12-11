package com.yuanxian.file.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.minio.MinioClient;

/**
 * MinIO 客户端（yuanxian.minio.enabled=true 时装配）
 *
 * @author yuanxian
 */
@Configuration
@ConditionalOnProperty(prefix = "yuanxian.minio", name = "enabled", havingValue = "true")
public class YxMinioConfig
{
    @Bean
    public MinioClient minioClient(YxMinioProperties properties)
    {
        return MinioClient.builder()
                .endpoint(properties.getEndpoint())
                .credentials(properties.getAccessKey(), properties.getSecretKey())
                .build();
    }
}
