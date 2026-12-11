package com.yuanxian.common.exception.user;

/**
 * 验证码失效异常类
 * 
 * @author yuanxian
 */
public class YxCaptchaExpireException extends YxUserException
{
    private static final long serialVersionUID = 1L;

    public YxCaptchaExpireException()
    {
        super("user.jcaptcha.expire", null);
    }
}
