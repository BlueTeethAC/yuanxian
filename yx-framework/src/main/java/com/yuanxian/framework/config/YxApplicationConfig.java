package com.yuanxian.framework.config;

import java.util.TimeZone;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 框架基础配置：mapper 扫描、AOP 代理、定时任务、时区
 *
 * @author yuanxian
 */
@Configuration
// 启用注解事务控制，默认关闭，推荐在业务模块中按需开启
@EnableTransactionManagement
// 开启线程池异步执行
@EnableAsync
// 开启定时任务
@EnableScheduling
// 开启 AOP，通过 exposeProxy 暴露代理对象以便 AopContext.currentEntity() 取到当前代理
@EnableAspectJAutoProxy(exposeProxy = true)
// 扫描 mapper 接口与 XML
@MapperScan("com.yuanxian.**.mapper")
public class YxApplicationConfig
{
    /**
     * 时区配置：东八区
     */
    public YxApplicationConfig()
    {
        TimeZone.setDefault(TimeZone.getTimeZone("GMT+8"));
    }
}
