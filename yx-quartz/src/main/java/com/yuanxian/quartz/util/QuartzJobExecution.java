package com.yuanxian.quartz.util;

import org.quartz.JobExecutionContext;
import com.yuanxian.quartz.domain.YxJob;

/**
 * 定时任务处理（允许并发执行）
 * 
 * @author yuanxian
 *
 */
public class QuartzJobExecution extends AbstractQuartzJob
{
    @Override
    protected void doExecute(JobExecutionContext context, YxJob sysJob) throws Exception
    {
        JobInvokeUtil.invokeMethod(sysJob);
    }
}
