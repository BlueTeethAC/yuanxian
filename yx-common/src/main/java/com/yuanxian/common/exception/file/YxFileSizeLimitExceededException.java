package com.yuanxian.common.exception.file;

/**
 * 文件名大小限制异常类
 * 
 * @author yuanxian
 */
public class YxFileSizeLimitExceededException extends YxFileException
{
    private static final long serialVersionUID = 1L;

    public YxFileSizeLimitExceededException(long defaultMaxSize)
    {
        super("upload.exceed.maxSize", new Object[] { defaultMaxSize });
    }
}
