package com.yuanxian.ai.controller;

import java.io.IOException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import com.yuanxian.common.exception.YxServiceException;
import com.yuanxian.common.utils.YxStringUtils;
import reactor.core.publisher.Flux;

/**
 * 把流式对话事件输出为 SSE
 *
 * 事件约定：
 * meta    会话信息（JSON，含 conversationId）
 * message 增量文本
 * error   出错原因
 * end     结束标记
 *
 * @author yuanxian
 */
public class YxAiSseWriter
{
    /** 把流式事件转成 SSE 输出 */
    public static SseEmitter write(Flux<YxAiStreamEvent> flux)
    {
        SseEmitter emitter = new SseEmitter(0L);
        flux.subscribe(
                event -> {
                    try
                    {
                        emitter.send(SseEmitter.event().name(event.getName()).data(event.getData()));
                    }
                    catch (IOException e)
                    {
                        emitter.completeWithError(e);
                    }
                },
                // 流式过程中出错：把原因作为 error 事件发给前端，由页面展示
                error -> {
                    try
                    {
                        emitter.send(SseEmitter.event().name("error").data(reason(error)));
                    }
                    catch (IOException e)
                    {
                        // 客户端已断开，无需处理
                    }
                    emitter.complete();
                },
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

    /** 取适合展示给用户的错误原因 */
    private static String reason(Throwable error)
    {
        if (error instanceof YxServiceException)
        {
            return error.getMessage();
        }
        String msg = error.getMessage();
        return YxStringUtils.isEmpty(msg) ? "对话请求失败" : msg;
    }
}
