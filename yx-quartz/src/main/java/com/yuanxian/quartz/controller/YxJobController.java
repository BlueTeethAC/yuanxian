package com.yuanxian.quartz.controller;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.yuanxian.common.annotation.YxLog;
import com.yuanxian.common.constant.YxConstants;
import com.yuanxian.common.core.controller.YxBaseController;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.core.page.YxTableDataInfo;
import com.yuanxian.common.enums.YxBusinessType;
import com.yuanxian.common.exception.job.YxTaskException;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.common.utils.poi.YxExcelUtil;
import com.yuanxian.quartz.domain.YxJob;
import com.yuanxian.quartz.service.IYxJobService;
import com.yuanxian.quartz.util.CronUtils;
import com.yuanxian.quartz.util.ScheduleUtils;

/**
 * 调度任务信息操作处理
 * 
 * @author yuanxian
 */
@RestController
@RequestMapping("/monitor/job")
public class YxJobController extends YxBaseController
{
    @Autowired
    private IYxJobService jobService;

    /**
     * 查询定时任务列表
     */
    @PreAuthorize("@ss.hasPermi('monitor:job:list')")
    @GetMapping("/list")
    public YxTableDataInfo list(YxJob sysJob)
    {
        startPage();
        List<YxJob> list = jobService.selectJobList(sysJob);
        return getDataTable(list);
    }

    /**
     * 导出定时任务列表
     */
    @PreAuthorize("@ss.hasPermi('monitor:job:export')")
    @YxLog(title = "定时任务", businessType = YxBusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, YxJob sysJob)
    {
        List<YxJob> list = jobService.selectJobList(sysJob);
        YxExcelUtil<YxJob> util = new YxExcelUtil<YxJob>(YxJob.class);
        util.exportExcel(response, list, "定时任务");
    }

    /**
     * 获取定时任务详细信息
     */
    @PreAuthorize("@ss.hasPermi('monitor:job:query')")
    @GetMapping(value = "/{jobId}")
    public YxAjaxResult getInfo(@PathVariable("jobId") Long jobId)
    {
        return success(jobService.selectJobById(jobId));
    }

    /**
     * 新增定时任务
     */
    @PreAuthorize("@ss.hasPermi('monitor:job:add')")
    @YxLog(title = "定时任务", businessType = YxBusinessType.INSERT)
    @PostMapping
    public YxAjaxResult add(@RequestBody YxJob job) throws SchedulerException, YxTaskException
    {
        if (!CronUtils.isValid(job.getCronExpression()))
        {
            return error("新增任务'" + job.getJobName() + "'失败，Cron表达式不正确");
        }
        else if (YxStringUtils.containsIgnoreCase(job.getInvokeTarget(), YxConstants.LOOKUP_RMI))
        {
            return error("新增任务'" + job.getJobName() + "'失败，目标字符串不允许'rmi'调用");
        }
        else if (YxStringUtils.containsAnyIgnoreCase(job.getInvokeTarget(), new String[] { YxConstants.LOOKUP_LDAP, YxConstants.LOOKUP_LDAPS }))
        {
            return error("新增任务'" + job.getJobName() + "'失败，目标字符串不允许'ldap(s)'调用");
        }
        else if (YxStringUtils.containsAnyIgnoreCase(job.getInvokeTarget(), new String[] { YxConstants.HTTP, YxConstants.HTTPS }))
        {
            return error("新增任务'" + job.getJobName() + "'失败，目标字符串不允许'http(s)'调用");
        }
        else if (YxStringUtils.containsAnyIgnoreCase(job.getInvokeTarget(), YxConstants.JOB_ERROR_STR))
        {
            return error("新增任务'" + job.getJobName() + "'失败，目标字符串存在违规");
        }
        else if (!ScheduleUtils.whiteList(job.getInvokeTarget()))
        {
            return error("新增任务'" + job.getJobName() + "'失败，目标字符串不在白名单内");
        }
        job.setCreateBy(getUsername());
        return toAjax(jobService.insertJob(job));
    }

    /**
     * 修改定时任务
     */
    @PreAuthorize("@ss.hasPermi('monitor:job:edit')")
    @YxLog(title = "定时任务", businessType = YxBusinessType.UPDATE)
    @PutMapping
    public YxAjaxResult edit(@RequestBody YxJob job) throws SchedulerException, YxTaskException
    {
        if (!CronUtils.isValid(job.getCronExpression()))
        {
            return error("修改任务'" + job.getJobName() + "'失败，Cron表达式不正确");
        }
        else if (YxStringUtils.containsIgnoreCase(job.getInvokeTarget(), YxConstants.LOOKUP_RMI))
        {
            return error("修改任务'" + job.getJobName() + "'失败，目标字符串不允许'rmi'调用");
        }
        else if (YxStringUtils.containsAnyIgnoreCase(job.getInvokeTarget(), new String[] { YxConstants.LOOKUP_LDAP, YxConstants.LOOKUP_LDAPS }))
        {
            return error("修改任务'" + job.getJobName() + "'失败，目标字符串不允许'ldap(s)'调用");
        }
        else if (YxStringUtils.containsAnyIgnoreCase(job.getInvokeTarget(), new String[] { YxConstants.HTTP, YxConstants.HTTPS }))
        {
            return error("修改任务'" + job.getJobName() + "'失败，目标字符串不允许'http(s)'调用");
        }
        else if (YxStringUtils.containsAnyIgnoreCase(job.getInvokeTarget(), YxConstants.JOB_ERROR_STR))
        {
            return error("修改任务'" + job.getJobName() + "'失败，目标字符串存在违规");
        }
        else if (!ScheduleUtils.whiteList(job.getInvokeTarget()))
        {
            return error("修改任务'" + job.getJobName() + "'失败，目标字符串不在白名单内");
        }
        job.setUpdateBy(getUsername());
        return toAjax(jobService.updateJob(job));
    }

    /**
     * 定时任务状态修改
     */
    @PreAuthorize("@ss.hasPermi('monitor:job:changeStatus')")
    @YxLog(title = "定时任务", businessType = YxBusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public YxAjaxResult changeStatus(@RequestBody YxJob job) throws SchedulerException
    {
        YxJob newJob = jobService.selectJobById(job.getJobId());
        newJob.setStatus(job.getStatus());
        return toAjax(jobService.changeStatus(newJob));
    }

    /**
     * 定时任务立即执行一次
     */
    @PreAuthorize("@ss.hasPermi('monitor:job:changeStatus')")
    @YxLog(title = "定时任务", businessType = YxBusinessType.UPDATE)
    @PutMapping("/run")
    public YxAjaxResult run(@RequestBody YxJob job) throws SchedulerException
    {
        boolean result = jobService.run(job);
        return result ? success() : error("任务不存在或已过期！");
    }

    /**
     * 删除定时任务
     */
    @PreAuthorize("@ss.hasPermi('monitor:job:remove')")
    @YxLog(title = "定时任务", businessType = YxBusinessType.DELETE)
    @DeleteMapping("/{jobIds}")
    public YxAjaxResult remove(@PathVariable Long[] jobIds) throws SchedulerException, YxTaskException
    {
        jobService.deleteJobByIds(jobIds);
        return success();
    }
}
