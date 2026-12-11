package com.yuanxian.framework.web.service;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import javax.crypto.SecretKey;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import eu.bitwalker.useragentutils.UserAgent;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import com.yuanxian.common.constant.YxCacheConstants;
import com.yuanxian.common.constant.YxConstants;
import com.yuanxian.common.core.domain.model.YxLoginUser;
import com.yuanxian.common.core.redis.YxRedisCache;
import com.yuanxian.common.utils.YxServletUtils;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.common.utils.ip.YxAddressUtils;
import com.yuanxian.common.utils.ip.YxIpUtils;
import com.yuanxian.common.utils.uuid.YxIdUtils;

/**
 * token 校验与生成（JWT 只携带会话 uuid，登录用户信息存 redis）
 *
 * @author yuanxian
 */
@Component
public class YxTokenService
{
    protected static final long MILLIS_SECOND = 1000;

    protected static final long MILLIS_MINUTE = 60 * MILLIS_SECOND;

    /** 剩余有效期不足 20 分钟时自动刷新 */
    private static final long MILLIS_MINUTE_TEN = 20 * MILLIS_MINUTE;

    /** 令牌自定义标识 */
    @Value("${token.header}")
    private String header;

    /** 令牌秘钥 */
    @Value("${token.secret}")
    private String secret;

    /** 令牌有效期（默认30分钟） */
    @Value("${token.expireTime}")
    private int expireTime;

    /** 是否允许账户多终端同时登录（true 允许） */
    @Value("${token.soloLogin:true}")
    private boolean soloLogin;

    @Autowired
    private YxRedisCache redisCache;

    private SecretKey signingKey;

    private SecretKey getKey()
    {
        if (signingKey == null)
        {
            signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        }
        return signingKey;
    }

    /** 删除登录用户缓存 */
    public void delLoginUser(String token, Long userId)
    {
        if (YxStringUtils.isNotEmpty(token))
        {
            redisCache.deleteObject(getTokenKey(token));
        }
        if (!soloLogin && YxStringUtils.isNotNull(userId))
        {
            redisCache.deleteObject(getUserIdKey(userId));
        }
    }

    /** 刷新令牌有效期 */
    public void refreshToken(YxLoginUser loginUser)
    {
        loginUser.setLoginTime(System.currentTimeMillis());
        loginUser.setExpireTime(loginUser.getLoginTime() + expireTime * MILLIS_MINUTE);
        // 根据uuid将loginUser缓存
        String userKey = getTokenKey(loginUser.getToken());
        redisCache.setCacheObject(userKey, loginUser, expireTime, TimeUnit.MINUTES);
        if (!soloLogin)
        {
            // 缓存用户唯一标识，防止同一帐号，同时登录
            String userIdKey = getUserIdKey(loginUser.getUser().getUserId());
            redisCache.setCacheObject(userIdKey, userKey, expireTime, TimeUnit.MINUTES);
        }
    }

    private String getUserIdKey(Long userId)
    {
        return YxConstants.LOGIN_USERID_KEY + userId;
    }

    /** 从请求中获取登录用户 */
    public YxLoginUser getLoginUser(HttpServletRequest request)
    {
        String token = getToken(request);
        if (YxStringUtils.isNotEmpty(token))
        {
            try
            {
                Claims claims = parseToken(token);
                // 解析对应的权限以及用户信息
                String uuid = claims.get(YxConstants.LOGIN_USER_KEY, String.class);
                String userKey = getTokenKey(uuid);
                return redisCache.getCacheObject(userKey);
            }
            catch (Exception e)
            {
            }
        }
        return null;
    }

    /** 刷新登录用户缓存 */
    public void setLoginUser(YxLoginUser loginUser)
    {
        if (YxStringUtils.isNotNull(loginUser) && YxStringUtils.isNotEmpty(loginUser.getToken()))
        {
            refreshToken(loginUser);
        }
    }

    /** 删除登录用户缓存 */
    public void delLoginUser(String token)
    {
        if (YxStringUtils.isNotEmpty(token))
        {
            redisCache.deleteObject(getTokenKey(token));
        }
    }

    /** 创建令牌 */
    public String createToken(YxLoginUser loginUser)
    {
        String token = YxIdUtils.simpleUUID();
        loginUser.setToken(token);
        setUserAgent(loginUser);
        refreshToken(loginUser);
        Map<String, Object> claims = new HashMap<>();
        claims.put(YxConstants.LOGIN_USER_KEY, token);
        return Jwts.builder().claims(claims).signWith(getKey(), Jwts.SIG.HS512).compact();
    }

    /** 令牌剩余有效期不足时自动刷新 */
    public void verifyToken(YxLoginUser loginUser)
    {
        long expireTime = loginUser.getExpireTime();
        long currentTime = System.currentTimeMillis();
        if (expireTime - currentTime <= MILLIS_MINUTE_TEN)
        {
            refreshToken(loginUser);
        }
    }

    /** 记录登录设备信息 */
    public void setUserAgent(YxLoginUser loginUser)
    {
        UserAgent userAgent = UserAgent.parseUserAgentString(YxServletUtils.getRequest().getHeader("User-Agent"));
        String ip = YxIpUtils.getIpAddr(YxServletUtils.getRequest());
        loginUser.setIpaddr(ip);
        loginUser.setLoginLocation(YxAddressUtils.getRealAddressByIP(ip));
        loginUser.setBrowser(userAgent.getBrowser().getName());
        loginUser.setOs(userAgent.getOperatingSystem().getName());
    }

    private Claims parseToken(String token)
    {
        return Jwts.parser().verifyWith(getKey()).build().parseSignedClaims(token).getPayload();
    }

    public String getUsernameFromToken(String token)
    {
        Claims claims = parseToken(token);
        return claims.getSubject();
    }

    private String getToken(HttpServletRequest request)
    {
        String token = request.getHeader(header);
        if (YxStringUtils.isNotEmpty(token) && token.startsWith(YxConstants.TOKEN_PREFIX))
        {
            token = token.replaceFirst(YxConstants.TOKEN_PREFIX, "");
        }
        return token;
    }

    private String getTokenKey(String uuid)
    {
        return YxCacheConstants.LOGIN_TOKEN_KEY + uuid;
    }
}
