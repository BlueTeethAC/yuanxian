package com.yuanxian.framework.datasource;

import java.util.Map;

import javax.sql.DataSource;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

/**
 * 基于 AbstractRoutingDataSource 的动态数据源：按当前上下文 key 路由到主/从库
 *
 * @author yuanxian
 */
public class YxDynamicDataSource extends AbstractRoutingDataSource
{
    public YxDynamicDataSource(DataSource defaultTargetDataSource, Map<Object, Object> targetDataSources)
    {
        super.setDefaultTargetDataSource(defaultTargetDataSource);
        super.setTargetDataSources(targetDataSources);
        super.afterPropertiesSet();
    }

    @Override
    protected Object determineCurrentLookupKey()
    {
        return YxDynamicDataSourceContextHolder.getDataSourceType();
    }
}
