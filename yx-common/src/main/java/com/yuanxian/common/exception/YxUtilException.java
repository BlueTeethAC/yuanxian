package com.yuanxian.common.exception;

/**
 * 工具类异常
 * 
 * @author yuanxian
 */
public class YxUtilException extends RuntimeException
{
    private static final long serialVersionUID = 8247610319171014183L;

    public YxUtilException(Throwable e)
    {
        super(e.getMessage(), e);
    }

    public YxUtilException(String message)
    {
        super(message);
    }

    public YxUtilException(String message, Throwable throwable)
    {
        super(message, throwable);
    }
}
