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
import com.yuanxian.ai.domain.YxAiConfig;
import com.yuanxian.ai.service.IYxAiConfigService;
import com.yuanxian.common.annotation.YxLog;
import com.yuanxian.common.core.controller.YxBaseController;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.core.page.YxTableDataInfo;
import com.yuanxian.common.enums.YxBusinessType;

/**
 * AI 模型配置 信息操作处理
 *
 * @author yuanxian
 */
@RestController
@RequestMapping("/tool/aiConfig")
public class YxAiConfigController extends YxBaseController
{
    @Autowired
    private IYxAiConfigService yxAiConfigService;

    /**
     * 获取 AI 模型配置列表（口令打码返回）
     */
    @PreAuthorize("@ss.hasPermi('tool:aiConfig:list')")
    @GetMapping("/list")
    public YxTableDataInfo list(YxAiConfig yxAiConfig)
    {
        startPage();
        List<YxAiConfig> list = yxAiConfigService.selectYxAiConfigList(yxAiConfig);
        list.forEach(item -> item.setApiKey(mask(item.getApiKey())));
        return getDataTable(list);
    }

    /**
     * 根据主键获取详细信息（口令打码返回）
     */
    @PreAuthorize("@ss.hasPermi('tool:aiConfig:query')")
    @GetMapping(value = "/{configId}")
    public YxAjaxResult getInfo(@PathVariable Long configId)
    {
        YxAiConfig config = yxAiConfigService.selectYxAiConfigById(configId);
        if (config != null)
        {
            config.setApiKey(mask(config.getApiKey()));
        }
        return success(config);
    }

    /**
     * 新增 AI 模型配置
     */
    @PreAuthorize("@ss.hasPermi('tool:aiConfig:add')")
    @YxLog(title = "AI 模型配置", businessType = YxBusinessType.INSERT)
    @PostMapping
    public YxAjaxResult add(@Validated @RequestBody YxAiConfig yxAiConfig)
    {
        yxAiConfig.setCreateBy(getUsername());
        return toAjax(yxAiConfigService.insertYxAiConfig(yxAiConfig));
    }

    /**
     * 修改 AI 模型配置（口令为空表示不修改）
     */
    @PreAuthorize("@ss.hasPermi('tool:aiConfig:edit')")
    @YxLog(title = "AI 模型配置", businessType = YxBusinessType.UPDATE)
    @PutMapping
    public YxAjaxResult edit(@Validated @RequestBody YxAiConfig yxAiConfig)
    {
        yxAiConfig.setApiKey(keepOriginal(yxAiConfig));
        yxAiConfig.setUpdateBy(getUsername());
        return toAjax(yxAiConfigService.updateYxAiConfig(yxAiConfig));
    }

    /**
     * 删除 AI 模型配置
     */
    @PreAuthorize("@ss.hasPermi('tool:aiConfig:remove')")
    @YxLog(title = "AI 模型配置", businessType = YxBusinessType.DELETE)
    @DeleteMapping("/{configIds}")
    public YxAjaxResult remove(@PathVariable Long[] configIds)
    {
        return toAjax(yxAiConfigService.deleteYxAiConfigByIds(configIds));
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
    private String keepOriginal(YxAiConfig yxAiConfig)
    {
        String apiKey = yxAiConfig.getApiKey();
        if (apiKey == null || apiKey.isEmpty() || apiKey.startsWith("****"))
        {
            YxAiConfig old = yxAiConfigService.selectYxAiConfigById(yxAiConfig.getConfigId());
            return old != null ? old.getApiKey() : null;
        }
        return apiKey;
    }
}
