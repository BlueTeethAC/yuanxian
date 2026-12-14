package com.yuanxian.ai.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.yuanxian.ai.domain.YxAiEmbeddingConfig;
import com.yuanxian.ai.mapper.YxAiEmbeddingConfigMapper;
import com.yuanxian.ai.service.IYxAiEmbeddingConfigService;
import com.yuanxian.ai.service.YxAiEmbeddingService;
import com.yuanxian.ai.service.YxVectorStoreService;

/**
 * 向量模型配置 服务层实现
 *
 * @author yuanxian
 */
@Service
public class YxAiEmbeddingConfigServiceImpl implements IYxAiEmbeddingConfigService
{
    @Autowired
    private YxAiEmbeddingConfigMapper embeddingConfigMapper;

    @Autowired
    private YxAiEmbeddingService yxAiEmbeddingService;

    @Autowired
    private YxVectorStoreService yxVectorStoreService;

    @Override
    public List<YxAiEmbeddingConfig> selectEmbeddingConfigList(YxAiEmbeddingConfig yxAiEmbeddingConfig)
    {
        return embeddingConfigMapper.selectEmbeddingConfigList(yxAiEmbeddingConfig);
    }

    @Override
    public YxAiEmbeddingConfig selectDefaultEmbeddingConfig()
    {
        return embeddingConfigMapper.selectDefaultEmbeddingConfig();
    }

    @Override
    public YxAiEmbeddingConfig selectEmbeddingConfigById(Long configId)
    {
        return embeddingConfigMapper.selectEmbeddingConfigById(configId);
    }

    /**
     * 清空模型与向量库缓存（配置变更后，下次调用按新配置重建）
     */
    private void clearCache()
    {
        yxAiEmbeddingService.clearCache();
        yxVectorStoreService.clearCache();
    }

    @Override
    @Transactional
    public int insertEmbeddingConfig(YxAiEmbeddingConfig yxAiEmbeddingConfig)
    {
        if ("Y".equals(yxAiEmbeddingConfig.getIsDefault()))
        {
            embeddingConfigMapper.clearDefault();
        }
        int rows = embeddingConfigMapper.insertEmbeddingConfig(yxAiEmbeddingConfig);
        clearCache();
        return rows;
    }

    @Override
    @Transactional
    public int updateEmbeddingConfig(YxAiEmbeddingConfig yxAiEmbeddingConfig)
    {
        if ("Y".equals(yxAiEmbeddingConfig.getIsDefault()))
        {
            embeddingConfigMapper.clearDefault();
        }
        int rows = embeddingConfigMapper.updateEmbeddingConfig(yxAiEmbeddingConfig);
        clearCache();
        return rows;
    }

    @Override
    public int deleteEmbeddingConfigByIds(Long[] configIds)
    {
        int rows = embeddingConfigMapper.deleteEmbeddingConfigByIds(configIds);
        clearCache();
        return rows;
    }
}
