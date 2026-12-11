package com.yuanxian.framework.manager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.yuanxian.common.utils.YxThreads;
import com.yuanxian.common.utils.spring.YxSpringUtils;

import jakarta.annotation.PreDestroy;

/**
 * 应用关闭前清理：先停异步任务，再关闭线程池
 *
 * @author yuanxian
 */
@Component
public class YxShutdownManager
{
    private static final Logger logger = LoggerFactory.getLogger("sys-user");

    @PreDestroy
    public void destroy()
    {
        shutdownAsyncManager();
    }

    /**
     * 停止异步执行任务
     */
    private void shutdownAsyncManager()
    {
        try
        {
            logger.info("====关闭后台任务任务线程池====");
            YxThreads.shutdownAndAwaitTermination(YxSpringUtils.getBean("scheduledExecutorService"));
        }
        catch (Exception e)
        {
            logger.error(e.getMessage(), e);
        }
    }

}
