package com.yuanxian.ai.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.yuanxian.common.annotation.YxExcel;
import com.yuanxian.common.core.domain.YxBaseEntity;

/**
 * 向量模型配置表 yx_ai_embedding_config
 *
 * @author yuanxian
 */
public class YxAiEmbeddingConfig extends YxBaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 配置主键 */
    private Long configId;

    /** 配置名称 */
    @YxExcel(name = "配置名称")
    private String configName;

    /** API 地址 */
    @YxExcel(name = "API 地址")
    private String apiUrl;

    /** 请求口令 */
    private String apiKey;

    /** 模型名称 */
    @YxExcel(name = "模型名称")
    private String modelName;

    /** 向量维度（空表示用模型默认） */
    @YxExcel(name = "向量维度")
    private Integer dimension;

    /** 是否默认（Y是 N否） */
    @YxExcel(name = "是否默认", readConverterExp = "Y=是,N=否")
    private String isDefault;

    /** 状态（0正常 1停用） */
    @YxExcel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    public Long getConfigId()
    {
        return configId;
    }

    public void setConfigId(Long configId)
    {
        this.configId = configId;
    }

    @NotBlank(message = "配置名称不能为空")
    @Size(min = 0, max = 100, message = "配置名称不能超过100个字符")
    public String getConfigName()
    {
        return configName;
    }

    public void setConfigName(String configName)
    {
        this.configName = configName;
    }

    @NotBlank(message = "API 地址不能为空")
    @Size(min = 0, max = 255, message = "API 地址不能超过255个字符")
    public String getApiUrl()
    {
        return apiUrl;
    }

    public void setApiUrl(String apiUrl)
    {
        this.apiUrl = apiUrl;
    }

    @Size(min = 0, max = 500, message = "请求口令不能超过500个字符")
    public String getApiKey()
    {
        return apiKey;
    }

    public void setApiKey(String apiKey)
    {
        this.apiKey = apiKey;
    }

    @NotBlank(message = "模型名称不能为空")
    @Size(min = 0, max = 100, message = "模型名称不能超过100个字符")
    public String getModelName()
    {
        return modelName;
    }

    public void setModelName(String modelName)
    {
        this.modelName = modelName;
    }

    public Integer getDimension()
    {
        return dimension;
    }

    public void setDimension(Integer dimension)
    {
        this.dimension = dimension;
    }

    public String getIsDefault()
    {
        return isDefault;
    }

    public void setIsDefault(String isDefault)
    {
        this.isDefault = isDefault;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    @Override
    public String toString()
    {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("configId", getConfigId())
                .append("configName", getConfigName())
                .append("apiUrl", getApiUrl())
                .append("modelName", getModelName())
                .append("dimension", getDimension())
                .append("isDefault", getIsDefault())
                .append("status", getStatus())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}
