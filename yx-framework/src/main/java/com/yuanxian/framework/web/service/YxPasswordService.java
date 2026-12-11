package com.yuanxian.framework.web.service;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.yuanxian.common.constant.YxCacheConstants;
import com.yuanxian.common.constant.YxConstants;
import com.yuanxian.common.core.domain.entity.YxUser;
import com.yuanxian.common.core.redis.YxRedisCache;
import com.yuanxian.common.exception.user.YxUserPasswordNotMatchException;
import com.yuanxian.common.exception.user.YxUserPasswordRetryLimitExceedException;
import com.yuanxian.common.utils.YxMessageUtils;
import com.yuanxian.common.utils.YxSecurityUtils;
import com.yuanxian.framework.manager.YxAsyncManager;
import com.yuanxian.framework.manager.factory.YxAsyncFactory;
import com.yuanxian.framework.security.context.YxAuthenticationContextHolder;

/**
 * 登录密码校验：错误次数达到上限后锁定 lockTime 分钟
 *
 * @author yuanxian
 */
@Component
public class YxPasswordService
{
    @Autowired
    private YxRedisCache redisCache;

    @Value(value = "${user.password.maxRetryCount}")
    private int maxRetryCount;

    @Value(value = "${user.password.lockTime}")
    private int lockTime;

    private String getCacheKey(String username)
    {
        return YxCacheConstants.PWD_ERR_CNT_KEY + username;
    }

    public void validate(YxUser user)
    {
        Authentication usernamePasswordAuthenticationToken = YxAuthenticationContextHolder.getContext();
        String username = usernamePasswordAuthenticationToken.getName();
        String password = usernamePasswordAuthenticationToken.getCredentials().toString();

        Integer retryCount = redisCache.getCacheObject(getCacheKey(username));
        if (retryCount == null)
        {
            retryCount = 0;
        }

        if (retryCount >= maxRetryCount)
        {
            YxAsyncManager.me().execute(YxAsyncFactory.recordLogininfor(username, YxConstants.LOGIN_FAIL,
                    YxMessageUtils.message("user.password.retry.limit.exceed", maxRetryCount, lockTime)));
            throw new YxUserPasswordRetryLimitExceedException(maxRetryCount, lockTime);
        }

        if (!matches(user, password))
        {
            retryCount = retryCount + 1;
            YxAsyncManager.me().execute(YxAsyncFactory.recordLogininfor(username, YxConstants.LOGIN_FAIL,
                    YxMessageUtils.message("user.password.retry.limit.count", retryCount)));
            redisCache.setCacheObject(getCacheKey(username), retryCount, lockTime, TimeUnit.MINUTES);
            throw new YxUserPasswordNotMatchException();
        }
        else
        {
            clearLoginRecordCache(username);
        }
    }

    public boolean matches(YxUser user, String rawPassword)
    {
        return YxSecurityUtils.matchesPassword(rawPassword, user.getPassword());
    }

    public void clearLoginRecordCache(String loginName)
    {
        if (hasKey(loginName))
        {
            redisCache.deleteObject(getCacheKey(loginName));
        }
    }

    private boolean hasKey(String loginName)
    {
        return Boolean.TRUE.equals(redisCache.hasKey(getCacheKey(loginName)));
    }
}
