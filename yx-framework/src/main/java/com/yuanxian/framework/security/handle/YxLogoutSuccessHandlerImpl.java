package com.yuanxian.framework.security.handle;

import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

import com.alibaba.fastjson2.JSON;

import com.yuanxian.common.constant.YxConstants;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.core.domain.model.YxLoginUser;
import com.yuanxian.common.utils.YxServletUtils;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.framework.manager.YxAsyncManager;
import com.yuanxian.framework.manager.factory.YxAsyncFactory;
import com.yuanxian.framework.web.service.YxTokenService;

/**
 * 自定义退出处理类：删除 redis 中的登录记录并写退出日志
 *
 * @author yuanxian
 */
@Configuration
public class YxLogoutSuccessHandlerImpl implements LogoutSuccessHandler
{
    @Autowired
    private YxTokenService tokenService;

    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException
    {
        YxLoginUser loginUser = tokenService.getLoginUser(request);
        if (YxStringUtils.isNotNull(loginUser))
        {
            String userName = loginUser.getUsername();
            // 删除用户缓存记录
            tokenService.delLoginUser(loginUser.getToken(), loginUser.getUser().getUserId());
            // 记录用户退出日志
            YxAsyncManager.me().execute(YxAsyncFactory.recordLogininfor(userName, YxConstants.LOGOUT, "退出成功"));
        }
        YxServletUtils.renderString(response, JSON.toJSONString(YxAjaxResult.success("退出成功")));
    }
}
