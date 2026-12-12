package com.yuanxian.ai.controller;

import com.yuanxian.ai.domain.YxAiChatBody;
import com.yuanxian.ai.service.YxAiService;
import com.yuanxian.common.core.domain.YxAjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import reactor.core.publisher.Flux;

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

    /** 同步对话（多轮：请求体带历史消息） */
    @PreAuthorize("@ss.hasPermi('tool:ai:chat')")
    @PostMapping("/chat/history")
    public YxAjaxResult chatHistory(@RequestBody YxAiChatBody body)
    {
        return YxAjaxResult.success(aiService.chat(body));
    }

    /** 流式对话（SSE，事件 message 为增量文本，事件 end 表示结束；configId 可选） */
    @PreAuthorize("@ss.hasPermi('tool:ai:chat')")
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestParam String message, @RequestParam(required = false) Long configId)
    {
        return sse(aiService.stream(message, configId));
    }

    /** 流式对话（多轮：请求体带历史消息；SSE 事件同上） */
    @PreAuthorize("@ss.hasPermi('tool:ai:chat')")
    @PostMapping(value = "/stream/history", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamHistory(@RequestBody YxAiChatBody body)
    {
        return sse(aiService.stream(body));
    }

    /** 把流式文本转成 SSE 事件输出 */
    private SseEmitter sse(Flux<String> flux)
    {
        return YxAiSseWriter.write(flux.map(YxAiStreamEvent::message));
    }
}
