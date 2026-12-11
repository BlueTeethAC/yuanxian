package com.yuanxian.framework.config.properties;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import com.alibaba.druid.pool.DruidDataSource;

/**
 * druid 连接池参数（yml 中 spring.datasource.druid.*）
 *
 * @author yuanxian
 */
@Configuration
public class YxDruidProperties
{
    @Value("${spring.datasource.druid.initialSize}")
    private int initialSize;

    @Value("${spring.datasource.druid.minIdle}")
    private int minIdle;

    @Value("${spring.datasource.druid.maxActive}")
    private int maxActive;

    @Value("${spring.datasource.druid.maxWait}")
    private int maxWait;

    @Value("${spring.datasource.druid.timeBetweenEvictionRunsMillis}")
    private int timeBetweenEvictionRunsMillis;

    @Value("${spring.datasource.druid.minEvictableIdleTimeMillis}")
    private int minEvictableIdleTimeMillis;

    @Value("${spring.datasource.druid.maxEvictableIdleTimeMillis}")
    private int maxEvictableIdleTimeMillis;

    @Value("${spring.datasource.druid.validationQuery}")
    private String validationQuery;

    @Value("${spring.datasource.druid.testWhileIdle}")
    private boolean testWhileIdle;

    @Value("${spring.datasource.druid.testOnBorrow}")
    private boolean testOnBorrow;

    @Value("${spring.datasource.druid.testOnReturn}")
    private boolean testOnReturn;

    @Value("${spring.datasource.druid.connectTimeout:10000}")
    private int connectTimeout;

    @Value("${spring.datasource.druid.socketTimeout:10000}")
    private int socketTimeout;

    public int getInitialSize()
    {
        return initialSize;
    }

    public int getMinIdle()
    {
        return minIdle;
    }

    public int getMaxActive()
    {
        return maxActive;
    }

    public int getMaxWait()
    {
        return maxWait;
    }

    public int getTimeBetweenEvictionRunsMillis()
    {
        return timeBetweenEvictionRunsMillis;
    }

    public int getMinEvictableIdleTimeMillis()
    {
        return minEvictableIdleTimeMillis;
    }

    public int getMaxEvictableIdleTimeMillis()
    {
        return maxEvictableIdleTimeMillis;
    }

    public String getValidationQuery()
    {
        return validationQuery;
    }

    public boolean isTestWhileIdle()
    {
        return testWhileIdle;
    }

    public boolean isTestOnBorrow()
    {
        return testOnBorrow;
    }

    public boolean isTestOnReturn()
    {
        return testOnReturn;
    }

    public int getConnectTimeout()
    {
        return connectTimeout;
    }

    public int getSocketTimeout()
    {
        return socketTimeout;
    }

    /** 把通用参数应用到数据源 */
    public void configTo(DruidDataSource dataSource)
    {
        dataSource.setInitialSize(getInitialSize());
        dataSource.setMinIdle(getMinIdle());
        dataSource.setMaxActive(getMaxActive());
        dataSource.setMaxWait(getMaxWait());
        dataSource.setConnectTimeout(getConnectTimeout());
        dataSource.setSocketTimeout(getSocketTimeout());
        dataSource.setTimeBetweenEvictionRunsMillis(getTimeBetweenEvictionRunsMillis());
        dataSource.setMinEvictableIdleTimeMillis(getMinEvictableIdleTimeMillis());
        dataSource.setMaxEvictableIdleTimeMillis(getMaxEvictableIdleTimeMillis());
        dataSource.setValidationQuery(getValidationQuery());
        dataSource.setTestWhileIdle(isTestWhileIdle());
        dataSource.setTestOnBorrow(isTestOnBorrow());
        dataSource.setTestOnReturn(isTestOnReturn());
    }
}
