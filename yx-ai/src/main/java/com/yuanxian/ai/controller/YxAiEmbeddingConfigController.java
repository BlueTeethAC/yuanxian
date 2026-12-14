package com.yuanxian.ai.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.yuanxian.ai.domain.YxAiEmbeddingConfig;
import com.yuanxian.ai.service.IYxAiEmbeddingConfigService;
import com.yuanxian.ai.service.YxAiEmbeddingService;
import com.yuanxian.ai.service.YxVectorStoreService;
import com.yuanxian.common.annotation.YxLog;
import com.yuanxian.common.core.controller.YxBaseController;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.core.page.YxTableDataInfo;
import com.yuanxian.common.enums.YxBusinessType;

/**
 * 向量模型配置 信息操作处理
 *
 * @author yuanxian
 */
@RestController
@RequestMapping("/tool/embeddingConfig")
public class YxAiEmbeddingConfigController extends YxBaseController
{
    @Autowired
    private IYxAiEmbeddingConfigService embeddingConfigService;

    @Autowired
    private YxAiEmbeddingService embeddingService;

    @Autowired
    private YxVectorStoreService vectorStoreService;

    /**
     * 获取向量模型配置列表（口令打码返回）
     */
    @PreAuthorize("@ss.hasPermi('tool:embeddingConfig:list')")
    @GetMapping("/list")
    public YxTableDataInfo list(YxAiEmbeddingConfig yxAiEmbeddingConfig)
    {
        startPage();
        List<YxAiEmbeddingConfig> list = embeddingConfigService.selectEmbeddingConfigList(yxAiEmbeddingConfig);
        list.forEach(item -> item.setApiKey(mask(item.getApiKey())));
        return getDataTable(list);
    }

    /**
     * 根据主键获取详细信息（口令打码返回）
     */
    @PreAuthorize("@ss.hasPermi('tool:embeddingConfig:query')")
    @GetMapping(value = "/{configId}")
    public YxAjaxResult getInfo(@PathVariable Long configId)
    {
        YxAiEmbeddingConfig config = embeddingConfigService.selectEmbeddingConfigById(configId);
        if (config != null)
        {
            config.setApiKey(mask(config.getApiKey()));
        }
        return success(config);
    }

    /**
     * 新增向量模型配置
     */
    @PreAuthorize("@ss.hasPermi('tool:embeddingConfig:add')")
    @YxLog(title = "向量模型配置", businessType = YxBusinessType.INSERT)
    @PostMapping
    public YxAjaxResult add(@Validated @RequestBody YxAiEmbeddingConfig yxAiEmbeddingConfig)
    {
        yxAiEmbeddingConfig.setCreateBy(getUsername());
        return toAjax(embeddingConfigService.insertEmbeddingConfig(yxAiEmbeddingConfig));
    }

    /**
     * 修改向量模型配置（口令为空表示不修改）
     */
    @PreAuthorize("@ss.hasPermi('tool:embeddingConfig:edit')")
    @YxLog(title = "向量模型配置", businessType = YxBusinessType.UPDATE)
    @PutMapping
    public YxAjaxResult edit(@Validated @RequestBody YxAiEmbeddingConfig yxAiEmbeddingConfig)
    {
        yxAiEmbeddingConfig.setApiKey(keepOriginal(yxAiEmbeddingConfig));
        yxAiEmbeddingConfig.setUpdateBy(getUsername());
        return toAjax(embeddingConfigService.updateEmbeddingConfig(yxAiEmbeddingConfig));
    }

    /**
     * 删除向量模型配置
     */
    @PreAuthorize("@ss.hasPermi('tool:embeddingConfig:remove')")
    @YxLog(title = "向量模型配置", businessType = YxBusinessType.DELETE)
    @DeleteMapping("/{configIds}")
    public YxAjaxResult remove(@PathVariable Long[] configIds)
    {
        return toAjax(embeddingConfigService.deleteEmbeddingConfigByIds(configIds));
    }

    /**
     * 向量化测试：用指定配置把一段文本转成向量，返回维度与前若干位
     */
    @PreAuthorize("@ss.hasPermi('tool:embeddingConfig:test')")
    @YxLog(title = "向量模型配置", businessType = YxBusinessType.OTHER)
    @PostMapping("/test")
    public YxAjaxResult test(@RequestBody YxAiEmbeddingConfig yxAiEmbeddingConfig)
    {
        String text = yxAiEmbeddingConfig.getRemark();
        if (text == null || text.isEmpty())
        {
            text = "愿现";
        }
        float[] vector = embeddingService.embed(text, yxAiEmbeddingConfig.getConfigId());
        StringBuilder head = new StringBuilder();
        int show = Math.min(vector.length, 8);
        for (int i = 0; i < show; i++)
        {
            if (i > 0)
            {
                head.append(", ");
            }
            head.append(String.format("%.6f", vector[i]));
        }
        return success().put("dimension", vector.length).put("head", head.toString());
    }

    /**
     * 向量库测试：写入一段文本并检索，验证「向量化 → 入库 → 相似度检索」整条链路
     */
    @PreAuthorize("@ss.hasPermi('tool:embeddingConfig:test')")
    @YxLog(title = "向量模型配置", businessType = YxBusinessType.OTHER)
    @PostMapping("/vectorTest")
    public YxAjaxResult vectorTest(@RequestBody YxAiEmbeddingConfig yxAiEmbeddingConfig)
    {
        String text = yxAiEmbeddingConfig.getRemark();
        if (text == null || text.isEmpty())
        {
            text = "连锁餐饮总店每天给各分店分派食材";
        }
        org.springframework.ai.document.Document doc = new org.springframework.ai.document.Document(text);
        vectorStoreService.add(java.util.Collections.singletonList(doc));
        List<org.springframework.ai.document.Document> hits = vectorStoreService.search(text, 3, 0.5);
        // 清理测试数据（按文档自身的 ID 删除）
        vectorStoreService.delete(java.util.Collections.singletonList(doc.getId()));
        StringBuilder result = new StringBuilder();
        for (org.springframework.ai.document.Document hit : hits)
        {
            result.append(hit.getScore() == null ? "-" : String.format("%.4f", hit.getScore()))
                  .append(" | ").append(hit.getText()).append("；");
        }
        return success().put("dimension", embeddingService.embed(text).length).put("hits", hits.size()).put("detail", result.toString());
    }

    /**
     * 口令打码：只保留末 4 位
     */
    private String mask(String apiKey)
    {
        if (apiKey == null || apiKey.isEmpty())
        {
            return "";
        }
        if (apiKey.length() <= 4)
        {
            return "****";
        }
        return "****" + apiKey.substring(apiKey.length() - 4);
    }

    /**
     * 修改时口令为空或为打码值，表示不修改，沿用原值
     */
    private String keepOriginal(YxAiEmbeddingConfig yxAiEmbeddingConfig)
    {
        String apiKey = yxAiEmbeddingConfig.getApiKey();
        if (apiKey == null || apiKey.isEmpty() || apiKey.startsWith("****"))
        {
            YxAiEmbeddingConfig old = embeddingConfigService.selectEmbeddingConfigById(yxAiEmbeddingConfig.getConfigId());
            return old != null ? old.getApiKey() : null;
        }
        return apiKey;
    }
}
