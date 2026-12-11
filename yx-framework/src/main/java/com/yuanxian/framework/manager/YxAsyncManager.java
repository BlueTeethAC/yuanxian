package com.yuanxian.framework.manager;

import java.util.TimerTask;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.yuanxian.common.utils.YxThreads;
import com.yuanxian.common.utils.spring.YxSpringUtils;

/**
 * 异步任务管理器：把 TimerTask 交给 scheduledExecutorService 延迟 10ms 执行，避免上下文丢失
 *
 * @author yuanxian
 */
public class YxAsyncManager
{
    /**
     * 操作延迟10毫秒
     */
    private final int OPERATE_DELAY_TIME = 10;

    /**
     * 异步操作任务调度线程池
     */
    private ScheduledExecutorService executor = YxSpringUtils.getBean("scheduledExecutorService");

    /**
     * 单例模式
     */
    private YxAsyncManager()
    {
    }

    private static YxAsyncManager me = new YxAsyncManager();

    public static YxAsyncManager me()
    {
        return me;
    }

    /**
     * 执行任务
     */
    public void execute(TimerTask task)
    {
        executor.schedule(task, OPERATE_DELAY_TIME, TimeUnit.MILLISECONDS);
    }

    /**
     * 停止任务线程池
     */
    public void shutdown()
    {
        YxThreads.shutdownAndAwaitTermination(executor);
    }
}
