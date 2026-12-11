package com.yuanxian.framework.security.handle;

import java.io.IOException;
import java.io.Serializable;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson2.JSON;

import com.yuanxian.common.constant.YxHttpStatus;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.utils.YxServletUtils;
import com.yuanxian.common.utils.YxStringUtils;

/**
 * 认证失败处理类（未登录或 token 无效时返回 401）
 *
 * @author yuanxian
 */
@Component
public class YxAuthenticationEntryPointImpl implements AuthenticationEntryPoint, Serializable
{
    private static final long serialVersionUID = 1L;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException e)
            throws IOException
    {
        int code = YxHttpStatus.UNAUTHORIZED;
        String msg = YxStringUtils.format("请求访问：{}，认证失败，无法访问系统资源", request.getRequestURI());
        YxServletUtils.renderString(response, JSON.toJSONString(YxAjaxResult.error(code, msg)));
    }
}
