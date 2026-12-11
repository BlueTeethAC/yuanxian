package com.yuanxian.framework.config;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.yuanxian.common.filter.YxXssFilter;

/**
 * 过滤器配置：XSS 过滤（开关与排除路径在 yml 的 xss.* 下）
 *
 * @author yuanxian
 */
@Configuration
public class YxFilterConfig
{
    @Value("${xss.excludes}")
    private String excludes;

    @Value("${xss.urlPatterns}")
    private String urlPatterns;

    @Bean
    @ConditionalOnProperty(value = "xss.enabled", havingValue = "true")
    public FilterRegistrationBean xssFilterRegistration()
    {
        FilterRegistrationBean<YxXssFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new YxXssFilter());
        registrationBean.addUrlPatterns(StringUtils.split(urlPatterns, ","));
        registrationBean.setName("xssFilter");
        registrationBean.setOrder(FilterRegistrationBean.HIGHEST_PRECEDENCE);
        Map<String, String> initParameters = new HashMap<>();
        initParameters.put("excludes", excludes);
        registrationBean.setInitParameters(initParameters);
        return registrationBean;
    }
}
