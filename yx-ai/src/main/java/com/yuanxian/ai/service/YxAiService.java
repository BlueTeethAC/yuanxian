package com.yuanxian.ai.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.retry.support.RetryTemplate;
import com.yuanxian.ai.domain.YxAiConfig;
import com.yuanxian.ai.mapper.YxAiConfigMapper;
import com.yuanxian.common.exception.YxServiceException;
import com.yuanxian.common.utils.YxStringUtils;
import io.micrometer.observation.ObservationRegistry;
import reactor.core.publisher.Flux;

/**
 * AI 对话服务：按「AI 模型配置」动态创建客户端，业务直接注入调用
 *
 * 调用优先级：指定配置 > 默认配置 > 环境变量方式（spring.ai.openai.*）
 */
@Service
public class YxAiService
{
    @Autowired
    private YxAiConfigMapper yxAiConfigMapper;

    private final ObjectProvider<ChatClient> chatClientProvider;

    /** 按配置缓存客户端，配置变更后重新创建 */
    private final Map<Long, ChatClient> clientCache = new ConcurrentHashMap<>();

    public YxAiService(ObjectProvider<ChatClient> chatClientProvider)
    {
        this.chatClientProvider = chatClientProvider;
    }

    /**
     * 是否已启用：库里有可用配置，或环境变量方式可用
     */
    public boolean enabled()
    {
        if (defaultConfig() != null)
        {
            return true;
        }
        return chatClientProvider.getIfAvailable() != null;
    }

    /** 同步对话 */
    public String chat(String message)
    {
        return chat(message, null);
    }

    /** 同步对话（指定配置） */
    public String chat(String message, Long configId)
    {
        return client(configId).prompt().user(message).call().content();
    }

    /** 流式对话 */
    public Flux<String> stream(String message)
    {
        return stream(message, null);
    }

    /** 流式对话（指定配置） */
    public Flux<String> stream(String message, Long configId)
    {
        return client(configId).prompt().user(message).stream().content();
    }

    /**
     * 取客户端：指定配置 > 默认配置 > 环境变量方式
     */
    private ChatClient client(Long configId)
    {
        if (configId != null)
        {
            YxAiConfig config = yxAiConfigMapper.selectYxAiConfigById(configId);
            if (config == null || "1".equals(config.getStatus()))
            {
                throw new YxServiceException("AI 配置不存在或已停用");
            }
            return clientCache.computeIfAbsent(configId, id -> build(config));
        }
        YxAiConfig config = defaultConfig();
        if (config != null)
        {
            return clientCache.computeIfAbsent(config.getConfigId(), id -> build(config));
        }
        ChatClient client = chatClientProvider.getIfAvailable();
        if (client == null)
        {
            throw new YxServiceException("AI 未启用，请先在「AI 配置」中添加并启用配置");
        }
        return client;
    }

    /** 默认配置（启用状态） */
    private YxAiConfig defaultConfig()
    {
        return yxAiConfigMapper.selectDefaultConfig();
    }

    /**
     * 清空客户端缓存（配置新增、修改、删除后调用，下次对话按新配置重建）
     */
    public void clearCache()
    {
        clientCache.clear();
    }

    /** 按配置创建对话客户端 */
    private ChatClient build(YxAiConfig config)
    {
        if (YxStringUtils.isEmpty(config.getApiUrl()) || YxStringUtils.isEmpty(config.getModelName()))
        {
            throw new YxServiceException("AI 配置「" + config.getConfigName() + "」缺少 API 地址或模型名称");
        }
        OpenAiApi api = OpenAiApi.builder()
                .baseUrl(config.getApiUrl())
                .apiKey(YxStringUtils.nvl(config.getApiKey(), ""))
                .build();
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(config.getModelName())
                .build();
        ChatModel chatModel = new OpenAiChatModel(api, options, ToolCallingManager.builder().build(),
                RetryTemplate.defaultInstance(), ObservationRegistry.NOOP);
        return ChatClient.builder(chatModel).build();
    }
}
