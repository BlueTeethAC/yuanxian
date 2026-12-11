package com.yuanxian.ai.controller;

import com.yuanxian.ai.service.YxAiService;
import com.yuanxian.common.core.domain.YxAjaxResult;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * AI 对话入口
 */
@RestController
@RequestMapping("/ai")
public class YxAiController
{
    @Autowired
    private YxAiService aiService;

    /** 状态 */
    @GetMapping("/status")
    public YxAjaxResult status()
    {
        return YxAjaxResult.success("enabled", aiService.enabled());
    }

    /** 同步对话 */
    /** 同步对话（configId 可选，不传用默认配置） */
    @PreAuthorize("@ss.hasPermi('tool:ai:chat')")
    @PostMapping("/chat")
    public YxAjaxResult chat(@RequestParam String message, @RequestParam(required = false) Long configId)
    {
        return YxAjaxResult.success(aiService.chat(message, configId));
    }

    /** 流式对话（SSE，事件 message 为增量文本，事件 end 表示结束；configId 可选） */
    @PreAuthorize("@ss.hasPermi('tool:ai:chat')")
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestParam String message, @RequestParam(required = false) Long configId)
    {
        SseEmitter emitter = new SseEmitter(0L);
        aiService.stream(message, configId).subscribe(
                chunk -> {
                    try
                    {
                        emitter.send(SseEmitter.event().name("message").data(chunk));
                    }
                    catch (IOException e)
                    {
                        emitter.completeWithError(e);
                    }
                },
                emitter::completeWithError,
                () -> {
                    try
                    {
                        emitter.send(SseEmitter.event().name("end").data("[DONE]"));
                        emitter.complete();
                    }
                    catch (IOException e)
                    {
                        emitter.completeWithError(e);
                    }
                });
        return emitter;
    }
}
