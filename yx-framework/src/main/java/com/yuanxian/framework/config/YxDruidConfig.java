package com.yuanxian.framework.config;


import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.spring.boot3.autoconfigure.DruidDataSourceWrapper;

import com.yuanxian.framework.config.properties.YxDruidProperties;
import com.yuanxian.common.enums.YxDataSourceType;
import com.yuanxian.common.utils.spring.YxSpringUtils;
import com.yuanxian.framework.datasource.YxDynamicDataSource;

/**
 * druid 配置：主/从数据源。监控页与 Web 监控过滤器由 druid starter 按 yml 自动装配
 *
 * @author yuanxian
 */
@Configuration
public class YxDruidConfig
{
    @Bean
    @ConfigurationProperties("spring.datasource.druid.master")
    public DataSource masterDataSource(YxDruidProperties druidProperties)
    {
        DruidDataSourceWrapper dataSource = new DruidDataSourceWrapper();
        druidProperties.configTo(dataSource);
        return dataSource;
    }

    @Bean
    @ConfigurationProperties("spring.datasource.druid.slave")
    @ConditionalOnProperty(prefix = "spring.datasource.druid.slave", name = "enabled", havingValue = "true")
    public DataSource slaveDataSource(YxDruidProperties druidProperties)
    {
        DruidDataSourceWrapper dataSource = new DruidDataSourceWrapper();
        druidProperties.configTo(dataSource);
        return dataSource;
    }

    @Bean(name = "dynamicDataSource")
    @Primary
    public YxDynamicDataSource dataSource(DataSource masterDataSource)
    {
        Map<Object, Object> targetDataSources = new HashMap<>();
        targetDataSources.put(YxDataSourceType.MASTER.name(), masterDataSource);
        setDataSource(targetDataSources, YxDataSourceType.SLAVE.name(), "slaveDataSource");
        return new YxDynamicDataSource(masterDataSource, targetDataSources);
    }

    /**
     * 若从库数据源已装配则加入
     */
    public void setDataSource(Map<Object, Object> targetDataSources, String sourceName, String beanName)
    {
        try
        {
            DataSource dataSource = YxSpringUtils.getBean(beanName);
            targetDataSources.put(sourceName, dataSource);
        }
        catch (Exception e)
        {
        }
    }
}
