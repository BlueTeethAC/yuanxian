package com.yuanxian.web.controller.system;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.yuanxian.common.core.controller.YxBaseController;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.core.domain.model.YxRegisterBody;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.framework.web.service.YxRegisterService;
import com.yuanxian.system.service.IYxConfigService;

/**
 * 注册验证
 * 
 * @author yuanxian
 */
@RestController
public class YxRegisterController extends YxBaseController
{
    @Autowired
    private YxRegisterService registerService;

    @Autowired
    private IYxConfigService configService;

    @PostMapping("/register")
    public YxAjaxResult register(@RequestBody YxRegisterBody user)
    {
        if (!("true".equals(configService.selectConfigByKey("sys.account.registerUser"))))
        {
            return error("当前系统没有开启注册功能！");
        }
        String msg = registerService.register(user);
        return YxStringUtils.isEmpty(msg) ? success() : error(msg);
    }
}
