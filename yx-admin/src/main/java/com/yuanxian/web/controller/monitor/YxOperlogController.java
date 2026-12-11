package com.yuanxian.web.controller.monitor;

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
import com.yuanxian.system.domain.YxOperLog;
import com.yuanxian.system.service.IYxOperLogService;

/**
 * 操作日志记录
 * 
 * @author yuanxian
 */
@RestController
@RequestMapping("/monitor/operlog")
public class YxOperlogController extends YxBaseController
{
    @Autowired
    private IYxOperLogService operLogService;

    @PreAuthorize("@ss.hasPermi('monitor:operlog:list')")
    @GetMapping("/list")
    public YxTableDataInfo list(YxOperLog operLog)
    {
        startPage();
        List<YxOperLog> list = operLogService.selectOperLogList(operLog);
        return getDataTable(list);
    }

    @YxLog(title = "操作日志", businessType = YxBusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('monitor:operlog:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, YxOperLog operLog)
    {
        List<YxOperLog> list = operLogService.selectOperLogList(operLog);
        YxExcelUtil<YxOperLog> util = new YxExcelUtil<YxOperLog>(YxOperLog.class);
        util.exportExcel(response, list, "操作日志");
    }

    @YxLog(title = "操作日志", businessType = YxBusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('monitor:operlog:remove')")
    @DeleteMapping("/{operIds}")
    public YxAjaxResult remove(@PathVariable Long[] operIds)
    {
        return toAjax(operLogService.deleteOperLogByIds(operIds));
    }

    @YxLog(title = "操作日志", businessType = YxBusinessType.CLEAN)
    @PreAuthorize("@ss.hasPermi('monitor:operlog:remove')")
    @DeleteMapping("/clean")
    public YxAjaxResult clean()
    {
        operLogService.cleanOperLog();
        return success();
    }
}
