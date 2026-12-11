package com.yuanxian.file.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * MinIO 配置（yuanxian.minio.*）
 *
 * 服务端走 endpoint（内网），返回给前端的链接走 externalEndpoint（对外）
 *
 * @author yuanxian
 */
@Component
@ConfigurationProperties(prefix = "yuanxian.minio")
public class YxMinioProperties
{
    /** 是否启用 */
    private boolean enabled = false;

    /** 服务端访问地址（内网） */
    private String endpoint = "http://127.0.0.1:9000";

    /** 对外访问地址（返回给前端的链接前缀，为空则用 endpoint） */
    private String externalEndpoint = "";

    /** 桶名 */
    private String bucketName = "yuanxian";

    /** 访问密钥 */
    private String accessKey = "";

    /** 安全密钥 */
    private String secretKey = "";

    public boolean isEnabled()
    {
        return enabled;
    }

    public void setEnabled(boolean enabled)
    {
        this.enabled = enabled;
    }

    public String getEndpoint()
    {
        return endpoint;
    }

    public void setEndpoint(String endpoint)
    {
        this.endpoint = endpoint;
    }

    public String getExternalEndpoint()
    {
        return externalEndpoint;
    }

    public void setExternalEndpoint(String externalEndpoint)
    {
        this.externalEndpoint = externalEndpoint;
    }

    public String getBucketName()
    {
        return bucketName;
    }

    public void setBucketName(String bucketName)
    {
        this.bucketName = bucketName;
    }

    public String getAccessKey()
    {
        return accessKey;
    }

    public void setAccessKey(String accessKey)
    {
        this.accessKey = accessKey;
    }

    public String getSecretKey()
    {
        return secretKey;
    }

    public void setSecretKey(String secretKey)
    {
        this.secretKey = secretKey;
    }
}
