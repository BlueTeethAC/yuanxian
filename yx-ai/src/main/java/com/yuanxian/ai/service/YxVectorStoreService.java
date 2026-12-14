package com.yuanxian.ai.service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import com.yuanxian.ai.domain.YxAiEmbeddingConfig;
import com.yuanxian.common.exception.YxServiceException;

/**
 * 向量库服务：封装 PostgreSQL + pgvector，按库内「向量配置」动态创建向量库实例
 *
 * 说明：向量库的维度必须与向量模型一致。切换不同维度的配置时，会使用各自独立的表
 */
@Service
public class YxVectorStoreService
{
    /** 向量表名前缀（按维度分表，避免切换模型时维度冲突） */
    private static final String TABLE_PREFIX = "yx_vector_";

    @Autowired
    @Qualifier("yxVectorJdbcTemplate")
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private YxAiEmbeddingService embeddingService;

    /** 按配置缓存向量库实例，配置变更后重新创建 */
    private final Map<Long, VectorStore> storeCache = new ConcurrentHashMap<>();

    /**
     * 是否已启用：向量库连接可用，且有可用的向量配置
     */
    public boolean enabled()
    {
        if (!embeddingService.enabled())
        {
            return false;
        }
        try
        {
            Integer ok = jdbcTemplate.queryForObject("select 1", Integer.class);
            return ok != null;
        }
        catch (Exception e)
        {
            return false;
        }
    }

    /**
     * 写入文档（自动向量化，默认配置）
     *
     * @param documents 文档（内容 + 元数据）
     */
    public void add(List<Document> documents)
    {
        store(null).add(documents);
    }

    /**
     * 相似度检索（默认配置）
     *
     * @param query 问题
     * @param topK 返回条数
     * @param threshold 相似度阈值（0~1），低于阈值的不返回；为 null 不过滤
     * @return 命中的文档（带相似度）
     */
    public List<Document> search(String query, int topK, Double threshold)
    {
        return search(query, topK, threshold, null);
    }

    /**
     * 相似度检索（指定配置）
     *
     * @param query 问题
     * @param topK 返回条数
     * @param threshold 相似度阈值（0~1），低于阈值的不返回；为 null 不过滤
     * @param configId 向量配置主键，为空用默认配置
     * @return 命中的文档（带相似度）
     */
    public List<Document> search(String query, int topK, Double threshold, Long configId)
    {
        SearchRequest.Builder request = SearchRequest.builder()
                .query(query)
                .topK(topK)
                .similarityThreshold(threshold != null ? threshold : 0.0);
        return store(configId).similaritySearch(request.build());
    }

    /**
     * 按文档 ID 删除（默认配置）
     *
     * @param idList 文档 ID 集合
     */
    public void delete(List<String> idList)
    {
        store(null).delete(idList);
    }

    /**
     * 清空向量库实例缓存（向量配置变更后调用）
     */
    public void clearCache()
    {
        storeCache.clear();
    }

    /**
     * 取向量库实例：指定配置 > 默认配置
     *
     * 按维度分表：不同向量模型维度不同，混在一张表里会写入失败
     */
    private VectorStore store(Long configId)
    {
        YxAiEmbeddingConfig config = configId != null
                ? configOf(configId)
                : defaultEmbeddingConfig();
        return storeCache.computeIfAbsent(config.getConfigId(), id -> build(config));
    }

    /**
     * 按配置创建向量库实例（表不存在时自动建表）
     *
     * PgVectorStore 的建表逻辑在 afterPropertiesSet() 中，这里不是容器管理的 Bean，需要手动调用
     */
    private VectorStore build(YxAiEmbeddingConfig config)
    {
        EmbeddingModel model = embeddingService.getEmbeddingModel(config);
        int dimension = dimensionOf(config);
        PgVectorStore store = PgVectorStore.builder(jdbcTemplate, model)
                .vectorTableName(TABLE_PREFIX + dimension)
                .dimensions(dimension)
                .distanceType(PgVectorStore.PgDistanceType.COSINE_DISTANCE)
                .indexType(PgVectorStore.PgIndexType.HNSW)
                .initializeSchema(true)
                .build();
        store.afterPropertiesSet();
        return store;
    }

    /**
     * 向量维度：配置里指定了就用指定的，否则调一次模型实测
     */
    private int dimensionOf(YxAiEmbeddingConfig config)
    {
        if (config.getDimension() != null && config.getDimension() > 0)
        {
            return config.getDimension();
        }
        // 未指定维度时实测一次（智谱 embedding-3 默认 2048）
        float[] vector = embeddingService.embed("维度探测", config.getConfigId());
        return vector.length;
    }

    private YxAiEmbeddingConfig defaultEmbeddingConfig()
    {
        YxAiEmbeddingConfig config = embeddingService.defaultConfig();
        if (config == null)
        {
            throw new YxServiceException("向量模型未启用，请先在「向量配置」中添加并启用配置");
        }
        return config;
    }

    private YxAiEmbeddingConfig configOf(Long configId)
    {
        YxAiEmbeddingConfig config = embeddingService.configOf(configId);
        if (config == null || "1".equals(config.getStatus()))
        {
            throw new YxServiceException("向量配置不存在或已停用");
        }
        return config;
    }
}
