package com.yuanxian.sse.core;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import com.alibaba.fastjson2.JSON;
import com.yuanxian.common.utils.YxStringUtils;

/**
 * SSE 连接管理：连接、心跳、断线清理、按用户推送、广播
 *
 * 业务侧一行调用：sseManager.send(userId, "order", obj);
 *
 * @author yuanxian
 */
@Component
public class YxSseManager
{
    private static final Logger log = LoggerFactory.getLogger(YxSseManager.class);

    /** 默认事件名 */
    public static final String EVENT_MESSAGE = "message";

    /** 心跳事件名 */
    public static final String EVENT_PING = "ping";

    /** userId -> 该用户的全部连接（同一用户可多端在线） */
    private static final Map<Long, CopyOnWriteArrayList<SseEmitter>> CLIENTS = new ConcurrentHashMap<>();

    /**
     * 建立连接（不过期，由心跳 + 完成/超时/异常回调维护）
     */
    public SseEmitter connect(Long userId)
    {
        SseEmitter emitter = new SseEmitter(0L);
        emitter.onCompletion(() -> remove(userId, emitter));
        emitter.onTimeout(() -> remove(userId, emitter));
        emitter.onError(e -> remove(userId, emitter));
        CLIENTS.computeIfAbsent(userId, k -> new CopyOnWriteArrayList<>()).add(emitter);
        return emitter;
    }

    /**
     * 按用户推送（事件名默认 message）
     */
    public void send(Long userId, Object data)
    {
        send(userId, EVENT_MESSAGE, data);
    }

    /**
     * 按用户推送指定事件
     */
    public void send(Long userId, String name, Object data)
    {
        List<SseEmitter> list = CLIENTS.get(userId);
        if (list == null || list.isEmpty())
        {
            return;
        }
        for (SseEmitter emitter : list)
        {
            doSend(emitter, name, data);
        }
    }

    /**
     * 广播（事件名默认 message）
     */
    public void broadcast(Object data)
    {
        broadcast(EVENT_MESSAGE, data);
    }

    /**
     * 广播指定事件
     */
    public void broadcast(String name, Object data)
    {
        for (List<SseEmitter> list : CLIENTS.values())
        {
            for (SseEmitter emitter : list)
            {
                doSend(emitter, name, data);
            }
        }
    }

    /**
     * 在线用户 id 列表
     */
    public List<Long> onlineUsers()
    {
        return new ArrayList<>(CLIENTS.keySet());
    }

    /**
     * 当前连接总数
     */
    public int connectionCount()
    {
        return CLIENTS.values().stream().mapToInt(List::size).sum();
    }

    /**
     * 心跳：每 30 秒给所有连接发一次，防止代理断开空闲连接
     */
    @Scheduled(fixedRate = 30 * 1000)
    public void heartbeat()
    {
        if (CLIENTS.isEmpty())
        {
            return;
        }
        for (List<SseEmitter> list : CLIENTS.values())
        {
            for (SseEmitter emitter : list)
            {
                try
                {
                    emitter.send(SseEmitter.event().name(EVENT_PING).data(System.currentTimeMillis()));
                }
                catch (Exception e)
                {
                    remove(emitter);
                }
            }
        }
    }

    private void doSend(SseEmitter emitter, String name, Object data)
    {
        try
        {
            String payload = (data instanceof String) ? (String) data : JSON.toJSONString(data);
            SseEmitter.SseEventBuilder event = SseEmitter.event().data(payload);
            if (YxStringUtils.isNotEmpty(name) && !EVENT_MESSAGE.equals(name))
            {
                event = event.name(name);
            }
            emitter.send(event);
        }
        catch (Exception e)
        {
            remove(emitter);
        }
    }

    private void remove(Long userId, SseEmitter emitter)
    {
        List<SseEmitter> list = CLIENTS.get(userId);
        if (list == null)
        {
            return;
        }
        list.remove(emitter);
        if (list.isEmpty())
        {
            CLIENTS.remove(userId, list);
        }
        complete(emitter);
    }

    private void remove(SseEmitter emitter)
    {
        for (Map.Entry<Long, CopyOnWriteArrayList<SseEmitter>> entry : CLIENTS.entrySet())
        {
            List<SseEmitter> list = entry.getValue();
            if (list.remove(emitter) && list.isEmpty())
            {
                CLIENTS.remove(entry.getKey(), list);
            }
        }
        complete(emitter);
    }

    private void complete(SseEmitter emitter)
    {
        try
        {
            emitter.complete();
        }
        catch (Exception e)
        {
            log.debug("sse complete ignored: {}", e.getMessage());
        }
    }
}
