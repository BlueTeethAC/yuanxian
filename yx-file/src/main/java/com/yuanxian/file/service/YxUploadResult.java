package com.yuanxian.file.service;

/**
 * 上传结果：url 访问地址、fileName 对象名、originalName 原始文件名、size 字节数
 *
 * @author yuanxian
 */
public class YxUploadResult
{
    private final String url;
    private final String fileName;
    private final String originalName;
    private final long size;

    public YxUploadResult(String url, String fileName, String originalName, long size)
    {
        this.url = url;
        this.fileName = fileName;
        this.originalName = originalName;
        this.size = size;
    }

    public String getUrl()
    {
        return url;
    }

    public String getFileName()
    {
        return fileName;
    }

    public String getOriginalName()
    {
        return originalName;
    }

    public long getSize()
    {
        return size;
    }
}
