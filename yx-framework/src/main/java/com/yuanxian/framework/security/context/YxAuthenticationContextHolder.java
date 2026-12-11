package com.yuanxian.framework.security.context;

import org.springframework.security.core.Authentication;

/**
 * 身份认证上下文（登录时暂存认证信息，供密码校验服务读取）
 *
 * @author yuanxian
 */
public class YxAuthenticationContextHolder
{
    private static final ThreadLocal<Authentication> CONTEXT_HOLDER = new ThreadLocal<>();

    public static Authentication getContext()
    {
        return CONTEXT_HOLDER.get();
    }

    public static void setContext(Authentication context)
    {
        CONTEXT_HOLDER.set(context);
    }

    public static void clearContext()
    {
        CONTEXT_HOLDER.remove();
    }
}
