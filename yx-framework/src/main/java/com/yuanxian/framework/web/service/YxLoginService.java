package com.yuanxian.framework.web.service;

import jakarta.annotation.Resource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.yuanxian.common.constant.YxCacheConstants;
import com.yuanxian.common.constant.YxConstants;
import com.yuanxian.common.core.domain.entity.YxUser;
import com.yuanxian.common.core.domain.model.YxLoginUser;
import com.yuanxian.common.core.redis.YxRedisCache;
import com.yuanxian.common.exception.YxServiceException;
import com.yuanxian.common.exception.user.YxCaptchaException;
import com.yuanxian.common.exception.user.YxCaptchaExpireException;
import com.yuanxian.common.exception.user.YxUserPasswordNotMatchException;
import com.yuanxian.common.utils.YxDateUtils;
import com.yuanxian.common.utils.YxMessageUtils;
import com.yuanxian.common.utils.YxServletUtils;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.common.utils.YxRsaUtils;
import com.yuanxian.common.utils.ip.YxIpUtils;
import com.yuanxian.framework.manager.YxAsyncManager;
import com.yuanxian.framework.manager.factory.YxAsyncFactory;
import com.yuanxian.framework.security.context.YxAuthenticationContextHolder;
import com.yuanxian.system.service.IYxConfigService;
import com.yuanxian.system.service.IYxUserService;

/**
 * 登录校验方法
 *
 * @author yuanxian
 */
@Component
public class YxLoginService
{
    /** 是否允许账户多终端同时登录（true 允许） */
    @Value("${token.soloLogin:true}")
    private boolean soloLogin;

    @Autowired
    private YxTokenService tokenService;

    @Resource
    private AuthenticationManager authenticationManager;

    @Autowired
    private YxRedisCache redisCache;

    @Autowired
    private IYxUserService userService;

    @Autowired
    private IYxConfigService configService;

    /** 登录 */
    public String login(String username, String password, String code, String uuid)
    {
        // 验证码开关
        boolean captchaEnabled = configService.selectCaptchaEnabled();
        if (captchaEnabled)
        {
            validateCaptcha(username, code, uuid);
        }
        // 用户验证
        Authentication authentication;
        try
        {
            // 前端用公钥加密后的密码，这里用私钥解开
            password = YxRsaUtils.decryptByPrivateKey(password);
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(username, password);
            YxAuthenticationContextHolder.setContext(authenticationToken);
            // 该方法会去调用UserDetailsServiceImpl.loadUserByUsername
            authentication = authenticationManager.authenticate(authenticationToken);
        }
        catch (Exception e)
        {
            if (e instanceof BadCredentialsException)
            {
                YxAsyncManager.me().execute(YxAsyncFactory.recordLogininfor(username, YxConstants.LOGIN_FAIL,
                        YxMessageUtils.message("user.password.not.match")));
                throw new YxUserPasswordNotMatchException();
            }
            else
            {
                YxAsyncManager.me().execute(YxAsyncFactory.recordLogininfor(username, YxConstants.LOGIN_FAIL, e.getMessage()));
                throw new YxServiceException(e.getMessage());
            }
        }
        finally
        {
            YxAuthenticationContextHolder.clearContext();
        }
        YxAsyncManager.me().execute(YxAsyncFactory.recordLogininfor(username, YxConstants.LOGIN_SUCCESS,
                YxMessageUtils.message("user.login.success")));
        YxLoginUser loginUser = (YxLoginUser) authentication.getPrincipal();
        recordLoginInfo(loginUser.getUserId());
        if (!soloLogin)
        {
            // 如果用户不允许多终端同时登录，清除缓存信息
            String userIdKey = YxConstants.LOGIN_USERID_KEY + loginUser.getUser().getUserId();
            String userKey = redisCache.getCacheObject(userIdKey);
            if (YxStringUtils.isNotEmpty(userKey))
            {
                redisCache.deleteObject(userIdKey);
                redisCache.deleteObject(userKey);
            }
        }
        // 生成token
        return tokenService.createToken(loginUser);
    }

    /** 校验验证码 */
    public void validateCaptcha(String username, String code, String uuid)
    {
        String verifyKey = YxCacheConstants.CAPTCHA_CODE_KEY + YxStringUtils.nvl(uuid, "");
        String captcha = redisCache.getCacheObject(verifyKey);
        redisCache.deleteObject(verifyKey);
        if (captcha == null)
        {
            YxAsyncManager.me().execute(YxAsyncFactory.recordLogininfor(username, YxConstants.LOGIN_FAIL,
                    YxMessageUtils.message("user.jcaptcha.expire")));
            throw new YxCaptchaExpireException();
        }
        if (!code.equalsIgnoreCase(captcha))
        {
            YxAsyncManager.me().execute(YxAsyncFactory.recordLogininfor(username, YxConstants.LOGIN_FAIL,
                    YxMessageUtils.message("user.jcaptcha.error")));
            throw new YxCaptchaException();
        }
    }

    /** 记录登录信息 */
    public void recordLoginInfo(Long userId)
    {
        YxUser yxUser = new YxUser();
        yxUser.setUserId(userId);
        yxUser.setLoginIp(YxIpUtils.getIpAddr(YxServletUtils.getRequest()));
        yxUser.setLoginDate(YxDateUtils.getNowDate());
        userService.updateUserProfile(yxUser);
    }
}
