package com.yuanxian.ai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * AI 能力配置：spring.ai.model.chat=openai（即装配 ChatModel）时才建 ChatClient
 */
@Configuration
@ConditionalOnProperty(prefix = "spring.ai.model", name = "chat", havingValue = "openai")
public class YxAiConfig
{
    @Bean
    public ChatClient yxChatClient(ChatModel chatModel)
    {
        return ChatClient.builder(chatModel).build();
    }
}
