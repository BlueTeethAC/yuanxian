package com.yuanxian.framework.web.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.yuanxian.common.constant.YxCacheConstants;
import com.yuanxian.common.constant.YxConstants;
import com.yuanxian.common.constant.YxUserConstants;
import com.yuanxian.common.core.domain.entity.YxUser;
import com.yuanxian.common.core.domain.model.YxRegisterBody;
import com.yuanxian.common.core.redis.YxRedisCache;
import com.yuanxian.common.exception.user.YxCaptchaException;
import com.yuanxian.common.exception.user.YxCaptchaExpireException;
import com.yuanxian.common.utils.YxMessageUtils;
import com.yuanxian.common.utils.YxSecurityUtils;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.framework.manager.YxAsyncManager;
import com.yuanxian.framework.manager.factory.YxAsyncFactory;
import com.yuanxian.system.service.IYxConfigService;
import com.yuanxian.system.service.IYxUserService;

/**
 * 注册校验方法
 *
 * @author yuanxian
 */
@Component
public class YxRegisterService
{
    @Autowired
    private IYxUserService userService;

    @Autowired
    private IYxConfigService configService;

    @Autowired
    private YxRedisCache redisCache;

    /** 注册 */
    public String register(YxRegisterBody registerBody)
    {
        String msg = "", username = registerBody.getUsername(), password = registerBody.getPassword();
        YxUser yxUser = new YxUser();
        yxUser.setUserName(username);

        // 验证码开关
        boolean captchaEnabled = configService.selectCaptchaEnabled();
        if (captchaEnabled)
        {
            validateCaptcha(username, registerBody.getCode(), registerBody.getUuid());
        }

        if (YxStringUtils.isEmpty(username))
        {
            msg = "用户名不能为空";
        }
        else if (YxStringUtils.isEmpty(password))
        {
            msg = "用户密码不能为空";
        }
        else if (username.length() < YxUserConstants.USERNAME_MIN_LENGTH
                || username.length() > YxUserConstants.USERNAME_MAX_LENGTH)
        {
            msg = "账户长度必须在2到20个字符之间";
        }
        else if (password.length() < YxUserConstants.PASSWORD_MIN_LENGTH
                || password.length() > YxUserConstants.PASSWORD_MAX_LENGTH)
        {
            msg = "密码长度必须在5到20个字符之间";
        }
        else if (YxUserConstants.NOT_UNIQUE.equals(userService.checkUserNameUnique(yxUser)))
        {
            msg = "保存用户'" + username + "'失败，注册账号已存在";
        }
        else
        {
            yxUser.setNickName(username);
            yxUser.setPassword(YxSecurityUtils.encryptPassword(password));
            boolean regFlag = userService.registerUser(yxUser);
            if (!regFlag)
            {
                msg = "注册失败,请联系系统管理人员";
            }
            else
            {
                YxAsyncManager.me().execute(YxAsyncFactory.recordLogininfor(username, YxConstants.REGISTER,
                        YxMessageUtils.message("user.register.success")));
            }
        }
        return msg;
    }

    /** 校验验证码 */
    public void validateCaptcha(String username, String code, String uuid)
    {
        String verifyKey = YxCacheConstants.CAPTCHA_CODE_KEY + YxStringUtils.nvl(uuid, "");
        String captcha = redisCache.getCacheObject(verifyKey);
        redisCache.deleteObject(verifyKey);
        if (captcha == null)
        {
            throw new YxCaptchaExpireException();
        }
        if (!code.equalsIgnoreCase(captcha))
        {
            throw new YxCaptchaException();
        }
    }
}
