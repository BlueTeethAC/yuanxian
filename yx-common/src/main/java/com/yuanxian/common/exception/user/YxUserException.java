package com.yuanxian.common.exception.user;

import com.yuanxian.common.exception.base.YxBaseException;

/**
 * 用户信息异常类
 * 
 * @author yuanxian
 */
public class YxUserException extends YxBaseException
{
    private static final long serialVersionUID = 1L;

    public YxUserException(String code, Object[] args)
    {
        super("user", code, args, null);
    }
}
