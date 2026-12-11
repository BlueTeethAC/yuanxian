package com.yuanxian.framework.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutFilter;
import org.springframework.web.filter.CorsFilter;

import com.yuanxian.framework.config.properties.YxPermitAllUrlProperties;
import com.yuanxian.framework.security.filter.YxJwtAuthenticationTokenFilter;
import com.yuanxian.framework.security.handle.YxAuthenticationEntryPointImpl;
import com.yuanxian.framework.security.handle.YxLogoutSuccessHandlerImpl;

/**
 * Spring Security 6 配置：基于 token，无状态；所有请求需认证，匿名接口与静态资源放行
 *
 * @author yuanxian
 */
@Configuration
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true)
public class YxSecurityConfig
{
    @Autowired
    private YxAuthenticationEntryPointImpl unauthorizedHandler;

    @Autowired
    private YxLogoutSuccessHandlerImpl logoutSuccessHandler;

    @Autowired
    private YxJwtAuthenticationTokenFilter authenticationTokenFilter;

    @Autowired
    private CorsFilter corsFilter;

    @Autowired
    private YxPermitAllUrlProperties permitAllUrl;

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception
    {
        return config.getAuthenticationManager();
    }

    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder()
    {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception
    {
        // 注解标记允许匿名访问的url
        String[] permitUrls = permitAllUrl.getUrls().toArray(new String[0]);
        httpSecurity
                // CSRF禁用，因为不使用session
                .csrf(csrf -> csrf.disable())
                // 禁用HTTP响应标头
                .headers(headers -> headers.cacheControl(cache -> cache.disable()).frameOptions(frame -> frame.disable()))
                // 认证失败处理类
                .exceptionHandling(ex -> ex.authenticationEntryPoint(unauthorizedHandler))
                // 基于token，所以不需要session
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 过滤请求
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers(permitUrls).permitAll()
                        // 对于登录login 注册register 验证码captchaImage 允许匿名访问
                        .requestMatchers("/login", "/register", "/captchaImage").permitAll()
                        // 静态资源，可匿名访问（Security 6 的 PathPatternParser 不支持 /**/xxx 写法；前端独立部署，后端不托管页面）
                        .requestMatchers(HttpMethod.GET, "/", "/profile/**", "/favicon.ico").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/swagger-resources/**", "/webjars/**",
                                "/v3/api-docs/**", "/doc.html", "/druid/**").permitAll()
                        // 除上面外的所有请求全部需要鉴权认证
                        .anyRequest().authenticated();
                });
        // 添加Logout filter
        httpSecurity.logout(logout -> logout.logoutUrl("/logout").logoutSuccessHandler(logoutSuccessHandler));
        // 添加JWT filter
        httpSecurity.addFilterBefore(authenticationTokenFilter, UsernamePasswordAuthenticationFilter.class);
        // 添加CORS filter
        httpSecurity.addFilterBefore(corsFilter, YxJwtAuthenticationTokenFilter.class);
        httpSecurity.addFilterBefore(corsFilter, LogoutFilter.class);
        return httpSecurity.build();
    }
}
