package com.yuanxian.common.exception.user;

/**
 * 用户密码不正确或不符合规范异常类
 * 
 * @author yuanxian
 */
public class YxUserPasswordNotMatchException extends YxUserException
{
    private static final long serialVersionUID = 1L;

    public YxUserPasswordNotMatchException()
    {
        super("user.password.not.match", null);
    }
}
