package com.yuanxian.framework.aspectj;

import java.util.Objects;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.yuanxian.common.annotation.YxDataSource;
import com.yuanxian.common.enums.YxDataSourceType;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.framework.datasource.YxDynamicDataSourceContextHolder;

/**
 * 多数据源切面：优先读取方法上的 @YxDataSource，其次类上的
 *
 * @author yuanxian
 */
@Aspect
@Order(1)
@Component
public class YxDataSourceAspect
{
    protected Logger logger = LoggerFactory.getLogger(getClass());

    @Pointcut("@annotation(com.yuanxian.common.annotation.YxDataSource)"
            + " || @within(com.yuanxian.common.annotation.YxDataSource)")
    public void dsPointCut()
    {

    }

    @Around("dsPointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable
    {
        YxDataSource dataSource = getDataSource(point);

        if (YxStringUtils.isNotNull(dataSource))
        {
            YxDataSourceType dataSourceType = dataSource.value();
            if (dataSourceType != null)
            {
                // 切换数据源
                YxDynamicDataSourceContextHolder.setDataSourceType(dataSourceType.name());
            }
        }

        try
        {
            return point.proceed();
        }
        finally
        {
            // 销毁数据源 在执行方法之后
            YxDynamicDataSourceContextHolder.clearDataSourceType();
        }
    }

    /**
     * 获取需要切换的数据源
     */
    public YxDataSource getDataSource(ProceedingJoinPoint point)
    {
        MethodSignature signature = (MethodSignature) point.getSignature();
        YxDataSource dataSource = AnnotationUtils.findAnnotation(signature.getMethod(), YxDataSource.class);
        if (Objects.nonNull(dataSource))
        {
            return dataSource;
        }
        return AnnotationUtils.findAnnotation(signature.getDeclaringType(), YxDataSource.class);
    }
}
