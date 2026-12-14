package com.yuanxian.ai.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.yuanxian.ai.domain.YxAiEmbeddingConfig;
import com.yuanxian.ai.mapper.YxAiEmbeddingConfigMapper;
import com.yuanxian.common.exception.YxServiceException;
import com.yuanxian.common.utils.YxStringUtils;

/**
 * 向量化服务：按「向量模型配置」动态创建模型，业务直接注入调用
 *
 * 调用优先级：指定配置 > 默认配置
 */
@Service
public class YxAiEmbeddingService
{
    @Autowired
    private YxAiEmbeddingConfigMapper embeddingConfigMapper;

    /** 按配置缓存模型，配置变更后重新创建 */
    private final Map<Long, EmbeddingModel> modelCache = new ConcurrentHashMap<>();

    /**
     * 是否已启用：库里有可用的默认向量配置
     */
    public boolean enabled()
    {
        return embeddingConfigMapper.selectDefaultEmbeddingConfig() != null;
    }

    /**
     * 默认向量配置
     *
     * @return 默认配置，没有则返回 null
     */
    public YxAiEmbeddingConfig defaultConfig()
    {
        return embeddingConfigMapper.selectDefaultEmbeddingConfig();
    }

    /**
     * 按主键取向量配置
     *
     * @param configId 配置主键
     * @return 向量配置
     */
    public YxAiEmbeddingConfig configOf(Long configId)
    {
        return embeddingConfigMapper.selectEmbeddingConfigById(configId);
    }

    /**
     * 取向量模型（指定配置，供向量库创建实例时使用）
     *
     * @param config 向量配置
     * @return 向量模型
     */
    public EmbeddingModel getEmbeddingModel(YxAiEmbeddingConfig config)
    {
        return modelCache.computeIfAbsent(config.getConfigId(), id -> build(config));
    }

    /**
     * 文本向量化（默认配置）
     *
     * @param text 文本
     * @return 向量
     */
    public float[] embed(String text)
    {
        return embed(text, null);
    }

    /**
     * 文本向量化（指定配置）
     *
     * @param text 文本
     * @param configId 配置主键，为空用默认配置
     * @return 向量
     */
    public float[] embed(String text, Long configId)
    {
        if (YxStringUtils.isEmpty(text))
        {
            throw new YxServiceException("向量化文本不能为空");
        }
        return model(configId).embed(new Document(text));
    }

    /**
     * 批量向量化（默认配置）
     *
     * @param texts 文本集合
     * @return 向量集合，顺序与入参一致
     */
    public List<float[]> embedBatch(List<String> texts)
    {
        return embedBatch(texts, null);
    }

    /**
     * 批量向量化（指定配置）
     *
     * @param texts 文本集合
     * @param configId 配置主键，为空用默认配置
     * @return 向量集合，顺序与入参一致
     */
    public List<float[]> embedBatch(List<String> texts, Long configId)
    {
        if (texts == null || texts.isEmpty())
        {
            throw new YxServiceException("向量化文本不能为空");
        }
        EmbeddingModel model = model(configId);
        List<float[]> result = new ArrayList<>();
        for (String text : texts)
        {
            result.add(model.embed(new Document(text)));
        }
        return result;
    }

    /**
     * 清空模型缓存（配置新增、修改、删除后调用，下次调用按新配置重建）
     */
    public void clearCache()
    {
        modelCache.clear();
    }

    /**
     * 取模型：指定配置 > 默认配置
     */
    private EmbeddingModel model(Long configId)
    {
        YxAiEmbeddingConfig config;
        if (configId != null)
        {
            config = embeddingConfigMapper.selectEmbeddingConfigById(configId);
            if (config == null || "1".equals(config.getStatus()))
            {
                throw new YxServiceException("向量配置不存在或已停用");
            }
        }
        else
        {
            config = embeddingConfigMapper.selectDefaultEmbeddingConfig();
            if (config == null)
            {
                throw new YxServiceException("向量模型未启用，请先在「向量配置」中添加并启用配置");
            }
        }
        YxAiEmbeddingConfig c = config;
        return modelCache.computeIfAbsent(c.getConfigId(), id -> build(c));
    }

    /**
     * 按配置创建向量模型
     */
    private EmbeddingModel build(YxAiEmbeddingConfig config)
    {
        if (YxStringUtils.isEmpty(config.getApiUrl()) || YxStringUtils.isEmpty(config.getModelName()))
        {
            throw new YxServiceException("向量配置「" + config.getConfigName() + "」缺少 API 地址或模型名称");
        }
        OpenAiApi api = OpenAiApi.builder()
                .baseUrl(config.getApiUrl())
                .apiKey(YxStringUtils.nvl(config.getApiKey(), ""))
                // 默认会在地址后拼 /v1/embeddings，智谱等服务的路径不带 v1，按配置地址直连
                .embeddingsPath("/embeddings")
                .build();
        OpenAiEmbeddingOptions options = OpenAiEmbeddingOptions.builder()
                .model(config.getModelName())
                .dimensions(config.getDimension())
                .build();
        return new OpenAiEmbeddingModel(api, MetadataMode.NONE, options, buildRetryTemplate());
    }

    /**
     * 调用向量模型的重试策略：连接被重置等网络抖动时，间隔一段时间后再试
     */
    private RetryTemplate buildRetryTemplate()
    {
        return RetryTemplate.builder()
                .maxAttempts(3)
                .fixedBackoff(800)
                .retryOn(e -> e instanceof java.io.IOException
                        || (e instanceof Exception && e.getCause() instanceof java.io.IOException))
                .build();
    }
}
