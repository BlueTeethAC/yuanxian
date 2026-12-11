package com.yuanxian.common.exception.file;

import com.yuanxian.common.exception.base.YxBaseException;

/**
 * 文件信息异常类
 * 
 * @author yuanxian
 */
public class YxFileException extends YxBaseException
{
    private static final long serialVersionUID = 1L;

    public YxFileException(String code, Object[] args)
    {
        super("file", code, args, null);
    }

}
