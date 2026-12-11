package com.yuanxian.common.exception.user;

/**
 * 用户错误最大次数异常类
 * 
 * @author yuanxian
 */
public class YxUserPasswordRetryLimitExceedException extends YxUserException
{
    private static final long serialVersionUID = 1L;

    public YxUserPasswordRetryLimitExceedException(int retryLimitCount, int lockTime)
    {
        super("user.password.retry.limit.exceed", new Object[] { retryLimitCount, lockTime });
    }
}
