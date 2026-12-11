package com.yuanxian.ai.service;

import com.yuanxian.common.exception.YxServiceException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * AI 对话服务：业务直接注入调用
 */
@Service
public class YxAiService
{
    private final ObjectProvider<ChatClient> chatClientProvider;

    public YxAiService(ObjectProvider<ChatClient> chatClientProvider)
    {
        this.chatClientProvider = chatClientProvider;
    }

    private ChatClient client()
    {
        ChatClient client = chatClientProvider.getIfAvailable();
        if (client == null)
        {
            throw new YxServiceException("AI 未启用（未配置 spring.ai.openai.api-key）");
        }
        return client;
    }

    /** 是否已启用 */
    public boolean enabled()
    {
        return chatClientProvider.getIfAvailable() != null;
    }

    /** 同步对话 */
    public String chat(String message)
    {
        return client().prompt().user(message).call().content();
    }

    /** 流式对话 */
    public Flux<String> stream(String message)
    {
        return client().prompt().user(message).stream().content();
    }
}
