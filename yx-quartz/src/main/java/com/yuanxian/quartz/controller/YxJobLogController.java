package com.yuanxian.quartz.controller;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.yuanxian.common.annotation.YxLog;
import com.yuanxian.common.core.controller.YxBaseController;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.core.page.YxTableDataInfo;
import com.yuanxian.common.enums.YxBusinessType;
import com.yuanxian.common.utils.poi.YxExcelUtil;
import com.yuanxian.quartz.domain.YxJobLog;
import com.yuanxian.quartz.service.IYxJobLogService;

/**
 * 调度日志操作处理
 * 
 * @author yuanxian
 */
@RestController
@RequestMapping("/monitor/jobLog")
public class YxJobLogController extends YxBaseController
{
    @Autowired
    private IYxJobLogService jobLogService;

    /**
     * 查询定时任务调度日志列表
     */
    @PreAuthorize("@ss.hasPermi('monitor:job:list')")
    @GetMapping("/list")
    public YxTableDataInfo list(YxJobLog sysJobLog)
    {
        startPage();
        List<YxJobLog> list = jobLogService.selectJobLogList(sysJobLog);
        return getDataTable(list);
    }

    /**
     * 导出定时任务调度日志列表
     */
    @PreAuthorize("@ss.hasPermi('monitor:job:export')")
    @YxLog(title = "任务调度日志", businessType = YxBusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, YxJobLog sysJobLog)
    {
        List<YxJobLog> list = jobLogService.selectJobLogList(sysJobLog);
        YxExcelUtil<YxJobLog> util = new YxExcelUtil<YxJobLog>(YxJobLog.class);
        util.exportExcel(response, list, "调度日志");
    }
    
    /**
     * 根据调度编号获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('monitor:job:query')")
    @GetMapping(value = "/{jobLogId}")
    public YxAjaxResult getInfo(@PathVariable Long jobLogId)
    {
        return success(jobLogService.selectJobLogById(jobLogId));
    }


    /**
     * 删除定时任务调度日志
     */
    @PreAuthorize("@ss.hasPermi('monitor:job:remove')")
    @YxLog(title = "定时任务调度日志", businessType = YxBusinessType.DELETE)
    @DeleteMapping("/{jobLogIds}")
    public YxAjaxResult remove(@PathVariable Long[] jobLogIds)
    {
        return toAjax(jobLogService.deleteJobLogByIds(jobLogIds));
    }

    /**
     * 清空定时任务调度日志
     */
    @PreAuthorize("@ss.hasPermi('monitor:job:remove')")
    @YxLog(title = "调度日志", businessType = YxBusinessType.CLEAN)
    @DeleteMapping("/clean")
    public YxAjaxResult clean()
    {
        jobLogService.cleanJobLog();
        return success();
    }
}
