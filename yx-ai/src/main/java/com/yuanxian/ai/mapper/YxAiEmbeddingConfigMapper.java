package com.yuanxian.ai.mapper;

import java.util.List;
import com.yuanxian.ai.domain.YxAiEmbeddingConfig;

/**
 * 向量模型配置 数据层
 *
 * @author yuanxian
 */
public interface YxAiEmbeddingConfigMapper
{
    /**
     * 查询向量模型配置列表
     *
     * @param yxAiEmbeddingConfig 向量模型配置
     * @return 向量模型配置集合
     */
    public List<YxAiEmbeddingConfig> selectEmbeddingConfigList(YxAiEmbeddingConfig yxAiEmbeddingConfig);

    /**
     * 查询默认向量配置（启用状态）
     *
     * @return 默认配置
     */
    public YxAiEmbeddingConfig selectDefaultEmbeddingConfig();

    /**
     * 取消所有默认标记
     *
     * @return 结果
     */
    public int clearDefault();

    /**
     * 根据主键查询向量模型配置
     *
     * @param configId 配置主键
     * @return 向量模型配置
     */
    public YxAiEmbeddingConfig selectEmbeddingConfigById(Long configId);

    /**
     * 新增向量模型配置
     *
     * @param yxAiEmbeddingConfig 向量模型配置
     * @return 结果
     */
    public int insertEmbeddingConfig(YxAiEmbeddingConfig yxAiEmbeddingConfig);

    /**
     * 修改向量模型配置
     *
     * @param yxAiEmbeddingConfig 向量模型配置
     * @return 结果
     */
    public int updateEmbeddingConfig(YxAiEmbeddingConfig yxAiEmbeddingConfig);

    /**
     * 批量删除向量模型配置
     *
     * @param configIds 需要删除的配置主键集合
     * @return 结果
     */
    public int deleteEmbeddingConfigByIds(Long[] configIds);
}
