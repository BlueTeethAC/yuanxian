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
import com.yuanxian.framework.web.service.YxPasswordService;
import com.yuanxian.system.domain.YxLogininfor;
import com.yuanxian.system.service.IYxLogininforService;

/**
 * 系统访问记录
 * 
 * @author yuanxian
 */
@RestController
@RequestMapping("/monitor/logininfor")
public class YxLogininforController extends YxBaseController
{
    @Autowired
    private IYxLogininforService logininforService;

    @Autowired
    private YxPasswordService passwordService;

    @PreAuthorize("@ss.hasPermi('monitor:logininfor:list')")
    @GetMapping("/list")
    public YxTableDataInfo list(YxLogininfor logininfor)
    {
        startPage();
        List<YxLogininfor> list = logininforService.selectLogininforList(logininfor);
        return getDataTable(list);
    }

    @YxLog(title = "登录日志", businessType = YxBusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('monitor:logininfor:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, YxLogininfor logininfor)
    {
        List<YxLogininfor> list = logininforService.selectLogininforList(logininfor);
        YxExcelUtil<YxLogininfor> util = new YxExcelUtil<YxLogininfor>(YxLogininfor.class);
        util.exportExcel(response, list, "登录日志");
    }

    @PreAuthorize("@ss.hasPermi('monitor:logininfor:remove')")
    @YxLog(title = "登录日志", businessType = YxBusinessType.DELETE)
    @DeleteMapping("/{infoIds}")
    public YxAjaxResult remove(@PathVariable Long[] infoIds)
    {
        return toAjax(logininforService.deleteLogininforByIds(infoIds));
    }

    @PreAuthorize("@ss.hasPermi('monitor:logininfor:remove')")
    @YxLog(title = "登录日志", businessType = YxBusinessType.CLEAN)
    @DeleteMapping("/clean")
    public YxAjaxResult clean()
    {
        logininforService.cleanLogininfor();
        return success();
    }

    @PreAuthorize("@ss.hasPermi('monitor:logininfor:unlock')")
    @YxLog(title = "账户解锁", businessType = YxBusinessType.OTHER)
    @GetMapping("/unlock/{userName}")
    public YxAjaxResult unlock(@PathVariable("userName") String userName)
    {
        passwordService.clearLoginRecordCache(userName);
        return success();
    }
}
