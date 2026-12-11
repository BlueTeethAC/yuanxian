package com.yuanxian.ai.mapper;

import java.util.List;
import com.yuanxian.ai.domain.YxAiConfig;

/**
 * AI 模型配置 数据层
 *
 * @author yuanxian
 */
public interface YxAiConfigMapper
{
    /**
     * 查询 AI 模型配置列表
     *
     * @param yxAiConfig AI 模型配置
     * @return AI 模型配置集合
     */
    public List<YxAiConfig> selectYxAiConfigList(YxAiConfig yxAiConfig);

    /**
     * 查询默认配置
     *
     * @return 默认配置
     */
    public YxAiConfig selectDefaultConfig();

    /**
     * 取消所有默认标记
     *
     * @return 结果
     */
    public int clearDefault();

    /**
     * 根据主键查询 AI 模型配置
     *
     * @param configId 配置主键
     * @return AI 模型配置
     */
    public YxAiConfig selectYxAiConfigById(Long configId);

    /**
     * 新增 AI 模型配置
     *
     * @param yxAiConfig AI 模型配置
     * @return 结果
     */
    public int insertYxAiConfig(YxAiConfig yxAiConfig);

    /**
     * 修改 AI 模型配置
     *
     * @param yxAiConfig AI 模型配置
     * @return 结果
     */
    public int updateYxAiConfig(YxAiConfig yxAiConfig);

    /**
     * 批量删除 AI 模型配置
     *
     * @param configIds 需要删除的配置主键集合
     * @return 结果
     */
    public int deleteYxAiConfigByIds(Long[] configIds);
}
