package com.yuanxian.framework.aspectj;

import java.util.Collection;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.fastjson2.JSON;

import com.yuanxian.common.annotation.YxLog;
import com.yuanxian.common.core.domain.model.YxLoginUser;
import com.yuanxian.common.enums.YxBusinessStatus;
import com.yuanxian.common.enums.YxHttpMethod;
import com.yuanxian.common.filter.YxPropertyPreExcludeFilter;
import com.yuanxian.common.utils.YxSecurityUtils;
import com.yuanxian.common.utils.YxServletUtils;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.common.utils.ip.YxIpUtils;
import com.yuanxian.framework.manager.YxAsyncManager;
import com.yuanxian.framework.manager.factory.YxAsyncFactory;
import com.yuanxian.system.domain.YxOperLog;

/**
 * 操作日志记录切面：拦截 @YxLog 注解的方法，异步落库
 *
 * @author yuanxian
 */
@Aspect
@Component
public class YxLogAspect
{
    private static final Logger log = LoggerFactory.getLogger(YxLogAspect.class);

    /** 排除敏感属性字段 */
    public static final String[] EXCLUDE_PROPERTIES = { "password", "oldPassword", "newPassword", "confirmPassword" };

    /** 处理完请求后执行 */
    @AfterReturning(pointcut = "@annotation(controllerLog)", returning = "jsonResult")
    public void doAfterReturning(JoinPoint joinPoint, YxLog controllerLog, Object jsonResult)
    {
        handleLog(joinPoint, controllerLog, null, jsonResult);
    }

    /** 拦截异常操作 */
    @AfterThrowing(value = "@annotation(controllerLog)", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, YxLog controllerLog, Exception e)
    {
        handleLog(joinPoint, controllerLog, e, null);
    }

    protected void handleLog(final JoinPoint joinPoint, YxLog controllerLog, final Exception e, Object jsonResult)
    {
        try
        {
            // 获取当前的用户
            YxLoginUser loginUser = YxSecurityUtils.getLoginUser();
            // *========数据库日志=========*//
            YxOperLog operLog = new YxOperLog();
            operLog.setStatus(YxBusinessStatus.SUCCESS.ordinal());
            // 请求的地址
            String ip = YxIpUtils.getIpAddr(YxServletUtils.getRequest());
            operLog.setOperIp(ip);
            operLog.setOperUrl(YxStringUtils.substring(YxServletUtils.getRequest().getRequestURI(), 0, 255));
            if (loginUser != null)
            {
                operLog.setOperName(loginUser.getUsername());
            }
            if (e != null)
            {
                operLog.setStatus(YxBusinessStatus.FAIL.ordinal());
                operLog.setErrorMsg(YxStringUtils.substring(e.getMessage(), 0, 2000));
            }
            // 设置方法名称
            String className = joinPoint.getTarget().getClass().getName();
            String methodName = joinPoint.getSignature().getName();
            operLog.setMethod(className + "." + methodName + "()");
            // 设置请求方式
            operLog.setRequestMethod(YxServletUtils.getRequest().getMethod());
            // 处理设置注解上的参数
            getControllerMethodDescription(joinPoint, controllerLog, operLog, jsonResult);
            // 保存数据库
            YxAsyncManager.me().execute(YxAsyncFactory.recordOper(operLog));
        }
        catch (Exception exp)
        {
            // 记录本地异常日志
            log.error("异常信息:{}", exp.getMessage());
            exp.printStackTrace();
        }
    }

    /** 获取注解中对方法的描述信息 */
    public void getControllerMethodDescription(JoinPoint joinPoint, YxLog controllerLog, YxOperLog operLog, Object jsonResult)
            throws Exception
    {
        // 设置action动作
        operLog.setBusinessType(controllerLog.businessType().ordinal());
        // 设置标题
        operLog.setTitle(controllerLog.title());
        // 设置操作人类别
        operLog.setOperatorType(controllerLog.operatorType().ordinal());
        // 是否需要保存request，参数和值
        if (controllerLog.isSaveRequestData())
        {
            // 获取参数的信息，传入到数据库中。
            setRequestValue(joinPoint, operLog);
        }
        // 是否需要保存response，参数和值
        if (controllerLog.isSaveResponseData() && YxStringUtils.isNotNull(jsonResult))
        {
            operLog.setJsonResult(YxStringUtils.substring(JSON.toJSONString(jsonResult), 0, 2000));
        }
    }

    /** 获取请求的参数，放到log中 */
    private void setRequestValue(JoinPoint joinPoint, YxOperLog operLog) throws Exception
    {
        String requestMethod = operLog.getRequestMethod();
        if (YxHttpMethod.PUT.name().equals(requestMethod) || YxHttpMethod.POST.name().equals(requestMethod))
        {
            String params = argsArrayToString(joinPoint.getArgs());
            operLog.setOperParam(YxStringUtils.substring(params, 0, 2000));
        }
        else
        {
            Map<?, ?> paramsMap = YxServletUtils.getParamMap(YxServletUtils.getRequest());
            operLog.setOperParam(YxStringUtils.substring(JSON.toJSONString(paramsMap, excludePropertyPreFilter()), 0, 2000));
        }
    }

    /** 参数拼装 */
    private String argsArrayToString(Object[] paramsArray)
    {
        StringBuilder params = new StringBuilder();
        if (paramsArray != null && paramsArray.length > 0)
        {
            for (Object o : paramsArray)
            {
                if (YxStringUtils.isNotNull(o) && !isFilterObject(o))
                {
                    try
                    {
                        params.append(JSON.toJSONString(o, excludePropertyPreFilter())).append(" ");
                    }
                    catch (Exception e)
                    {
                    }
                }
            }
        }
        return params.toString().trim();
    }

    /** 忽略敏感属性 */
    public YxPropertyPreExcludeFilter excludePropertyPreFilter()
    {
        return new YxPropertyPreExcludeFilter().addExcludes(EXCLUDE_PROPERTIES);
    }

    /** 判断是否需要过滤的对象 */
    @SuppressWarnings("rawtypes")
    public boolean isFilterObject(final Object o)
    {
        Class<?> clazz = o.getClass();
        if (clazz.isArray())
        {
            return clazz.getComponentType().isAssignableFrom(MultipartFile.class);
        }
        else if (Collection.class.isAssignableFrom(clazz))
        {
            Collection collection = (Collection) o;
            for (Object value : collection)
            {
                return value instanceof MultipartFile;
            }
        }
        else if (Map.class.isAssignableFrom(clazz))
        {
            Map map = (Map) o;
            for (Object value : map.entrySet())
            {
                Map.Entry entry = (Map.Entry) value;
                return entry.getValue() instanceof MultipartFile;
            }
        }
        return o instanceof MultipartFile || o instanceof HttpServletRequest || o instanceof HttpServletResponse
                || o instanceof BindingResult;
    }
}
