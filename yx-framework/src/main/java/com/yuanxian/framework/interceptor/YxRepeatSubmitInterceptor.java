package com.yuanxian.framework.interceptor;

import java.lang.reflect.Method;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.alibaba.fastjson2.JSON;

import com.yuanxian.common.annotation.YxRepeatSubmit;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.utils.YxServletUtils;

/**
 * 防重复提交拦截器：方法上有 @YxRepeatSubmit 时，交由子类判断是否重复
 *
 * @author yuanxian
 */
public abstract class YxRepeatSubmitInterceptor implements HandlerInterceptor
{
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception
    {
        if (handler instanceof HandlerMethod)
        {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            Method method = handlerMethod.getMethod();
            YxRepeatSubmit annotation = method.getAnnotation(YxRepeatSubmit.class);
            if (annotation != null)
            {
                if (this.isRepeatSubmit(request, annotation))
                {
                    YxAjaxResult ajaxResult = YxAjaxResult.error(annotation.message());
                    YxServletUtils.renderString(response, JSON.toJSONString(ajaxResult));
                    return false;
                }
            }
            return true;
        }
        else
        {
            return true;
        }
    }

    /**
     * 判断是否重复提交，由子类实现
     */
    public abstract boolean isRepeatSubmit(HttpServletRequest request, YxRepeatSubmit annotation);
}
