package com.yuanxian.web.controller.system;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.yuanxian.common.config.YxYuanxianConfig;
import com.yuanxian.common.utils.YxStringUtils;

/**
 * 首页
 *
 * @author yuanxian
 */
@RestController
public class YxIndexController
{
    /** 系统基础配置 */
    @Autowired
    private YxYuanxianConfig yuanxianConfig;

    /**
     * 访问首页，提示语
     */
    @RequestMapping("/")
    public String index()
    {
        return YxStringUtils.format("欢迎使用{}后台管理框架，当前版本：v{}，请通过前端地址访问。", yuanxianConfig.getName(), yuanxianConfig.getVersion());
    }
}
