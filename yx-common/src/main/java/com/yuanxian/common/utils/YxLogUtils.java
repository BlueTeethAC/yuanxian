package com.yuanxian.common.utils;

/**
 * 处理并记录日志文件
 * 
 * @author yuanxian
 */
public class YxLogUtils
{
    public static String getBlock(Object msg)
    {
        if (msg == null)
        {
            msg = "";
        }
        return "[" + msg.toString() + "]";
    }
}
