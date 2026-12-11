package com.yuanxian.web.core.config;

import io.swagger.v3.oas.models.Components;
import org.springdoc.core.models.GroupedOpenApi;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * springdoc-openapi 配置：文档信息 + 全局 Authorization 头（接口调试可直接带 token）
 */
@Configuration
public class YxSpringDocConfig
{
    /** 按模块分组：/v3/api-docs/system、/monitor、/tool、/other */
    @Bean
    public GroupedOpenApi systemGroup()
    {
        return GroupedOpenApi.builder().group("system").packagesToScan("com.yuanxian.web.controller.system").build();
    }

    @Bean
    public GroupedOpenApi monitorGroup()
    {
        return GroupedOpenApi.builder().group("monitor")
                .packagesToScan("com.yuanxian.web.controller.monitor", "com.yuanxian.quartz.controller").build();
    }

    @Bean
    public GroupedOpenApi toolGroup()
    {
        return GroupedOpenApi.builder().group("tool").packagesToScan("com.yuanxian.generator.controller", "com.yuanxian.web.controller.tool").build();
    }

    @Bean
    public GroupedOpenApi otherGroup()
    {
        return GroupedOpenApi.builder().group("other")
                .packagesToScan("com.yuanxian.web.controller.common", "com.yuanxian.web.controller.sse", "com.yuanxian.ai.controller").build();
    }

    @Bean
    public OpenAPI yxOpenAPI()
    {
        final String schemeName = "Authorization";
        return new OpenAPI()
                .info(new Info()
                        .title("愿现 Manifest 接口文档")
                        .version("1.0.0")
                        .description("yuanxian 后端接口（OpenAPI 3）"))
                .components(new Components().addSecuritySchemes(schemeName,
                        new SecurityScheme().type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.HEADER).name(schemeName)))
                .addSecurityItem(new SecurityRequirement().addList(schemeName));
    }
}
