package com.yuanxian.common.exception.file;

/**
 * 文件名称超长限制异常类
 * 
 * @author yuanxian
 */
public class YxFileNameLengthLimitExceededException extends YxFileException
{
    private static final long serialVersionUID = 1L;

    public YxFileNameLengthLimitExceededException(int defaultFileNameLength)
    {
        super("upload.filename.exceed.length", new Object[] { defaultFileNameLength });
    }
}
