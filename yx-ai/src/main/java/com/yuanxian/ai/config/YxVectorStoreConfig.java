package com.yuanxian.ai.config;

import javax.sql.DataSource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 向量库配置：PostgreSQL + pgvector，与主库（MySQL）分开
 *
 * 开关 yx.vector.enabled=true 时装配
 */
@Configuration
@ConditionalOnProperty(prefix = "yx.vector", name = "enabled", havingValue = "true")
public class YxVectorStoreConfig
{
    /**
     * 向量库数据源（独立连接池，不走 Druid 主从）
     */
    @Bean(name = "yxVectorDataSource")
    @ConfigurationProperties(prefix = "yx.vector.datasource")
    public DataSource yxVectorDataSource()
    {
        return DataSourceBuilder.create().build();
    }

    /**
     * 向量库的 JDBC 模板
     */
    @Bean(name = "yxVectorJdbcTemplate")
    public JdbcTemplate yxVectorJdbcTemplate()
    {
        return new JdbcTemplate(yxVectorDataSource());
    }
}
