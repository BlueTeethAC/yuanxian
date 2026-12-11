package com.yuanxian.ai.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.yuanxian.ai.domain.YxAiConfig;
import com.yuanxian.ai.mapper.YxAiConfigMapper;
import com.yuanxian.ai.service.IYxAiConfigService;
import com.yuanxian.ai.service.YxAiService;

/**
 * AI 模型配置 服务层实现
 *
 * @author yuanxian
 */
@Service
public class YxAiConfigServiceImpl implements IYxAiConfigService
{
    @Autowired
    private YxAiConfigMapper yxAiConfigMapper;

    @Autowired
    private YxAiService yxAiService;

    /**
     * 查询 AI 模型配置列表
     *
     * @param yxAiConfig AI 模型配置
     * @return AI 模型配置集合
     */
    @Override
    public List<YxAiConfig> selectYxAiConfigList(YxAiConfig yxAiConfig)
    {
        return yxAiConfigMapper.selectYxAiConfigList(yxAiConfig);
    }

    /**
     * 查询默认配置
     *
     * @return 默认配置，没有则返回 null
     */
    @Override
    public YxAiConfig selectDefaultConfig()
    {
        return yxAiConfigMapper.selectDefaultConfig();
    }

    /**
     * 根据主键查询 AI 模型配置
     *
     * @param configId 配置主键
     * @return AI 模型配置
     */
    @Override
    public YxAiConfig selectYxAiConfigById(Long configId)
    {
        return yxAiConfigMapper.selectYxAiConfigById(configId);
    }

    /**
     * 新增 AI 模型配置
     *
     * @param yxAiConfig AI 模型配置
     * @return 结果
     */
    @Override
    @Transactional
    public int insertYxAiConfig(YxAiConfig yxAiConfig)
    {
        // 新增为默认时，先取消其它默认
        if ("Y".equals(yxAiConfig.getIsDefault()))
        {
            clearDefault();
        }
        int rows = yxAiConfigMapper.insertYxAiConfig(yxAiConfig);
        yxAiService.clearCache();
        return rows;
    }

    /**
     * 修改 AI 模型配置
     *
     * @param yxAiConfig AI 模型配置
     * @return 结果
     */
    @Override
    @Transactional
    public int updateYxAiConfig(YxAiConfig yxAiConfig)
    {
        // 改为默认时，先取消其它默认
        if ("Y".equals(yxAiConfig.getIsDefault()))
        {
            clearDefault();
        }
        int rows = yxAiConfigMapper.updateYxAiConfig(yxAiConfig);
        yxAiService.clearCache();
        return rows;
    }

    /**
     * 批量删除 AI 模型配置
     *
     * @param configIds 需要删除的配置主键集合
     * @return 结果
     */
    @Override
    public int deleteYxAiConfigByIds(Long[] configIds)
    {
        int rows = yxAiConfigMapper.deleteYxAiConfigByIds(configIds);
        yxAiService.clearCache();
        return rows;
    }

    /**
     * 取消所有默认标记
     */
    private void clearDefault()
    {
        yxAiConfigMapper.clearDefault();
    }
}
