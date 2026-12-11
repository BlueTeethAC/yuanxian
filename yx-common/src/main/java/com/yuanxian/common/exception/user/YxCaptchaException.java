package com.yuanxian.common.exception.user;

/**
 * 验证码错误异常类
 * 
 * @author yuanxian
 */
public class YxCaptchaException extends YxUserException
{
    private static final long serialVersionUID = 1L;

    public YxCaptchaException()
    {
        super("user.jcaptcha.error", null);
    }
}
