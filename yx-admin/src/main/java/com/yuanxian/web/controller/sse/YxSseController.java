package com.yuanxian.web.controller.sse;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.utils.YxSecurityUtils;
import com.yuanxian.sse.core.YxSseManager;

/**
 * SSE 推送（通用能力）
 *
 * 前端用 fetch 流读取 /sse/connect（可带 token 头），业务推送直接调 YxSseManager.send / broadcast
 *
 * @author yuanxian
 */
@RestController
@RequestMapping("/sse")
public class YxSseController
{
    @Autowired
    private YxSseManager sseManager;

    /**
     * 建立连接（需登录）
     */
    @GetMapping("/connect")
    public SseEmitter connect()
    {
        Long userId = YxSecurityUtils.getUserId();
        return sseManager.connect(userId);
    }

    /**
     * 在线用户与连接数
     */
    @PreAuthorize("@ss.hasPermi('monitor:sse:list')")
    @GetMapping("/online")
    public YxAjaxResult online()
    {
        List<Long> users = sseManager.onlineUsers();
        YxAjaxResult ajax = YxAjaxResult.success();
        ajax.put("users", users);
        ajax.put("connections", sseManager.connectionCount());
        return ajax;
    }

    /**
     * 给指定用户推送
     */
    @PreAuthorize("@ss.hasPermi('monitor:sse:push')")
    @PostMapping("/push/{userId}")
    public YxAjaxResult push(@PathVariable Long userId, @RequestParam String message)
    {
        sseManager.send(userId, message);
        return YxAjaxResult.success();
    }

    /**
     * 广播
     */
    @PreAuthorize("@ss.hasPermi('monitor:sse:push')")
    @PostMapping("/broadcast")
    public YxAjaxResult broadcast(@RequestParam String message)
    {
        sseManager.broadcast(message);
        return YxAjaxResult.success();
    }
}
