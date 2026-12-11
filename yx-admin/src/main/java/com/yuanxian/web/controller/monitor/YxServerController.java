package com.yuanxian.web.controller.monitor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.framework.web.domain.YxServer;

/**
 * 服务器监控
 * 
 * @author yuanxian
 */
@RestController
@RequestMapping("/monitor/server")
public class YxServerController
{
    @PreAuthorize("@ss.hasPermi('monitor:server:list')")
    @GetMapping()
    public YxAjaxResult getInfo() throws Exception
    {
        YxServer server = new YxServer();
        server.copyTo();
        return YxAjaxResult.success(server);
    }
}
