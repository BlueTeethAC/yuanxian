package com.yuanxian.web.controller.system;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yuanxian.common.constant.YxConstants;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.core.domain.entity.YxUser;
import com.yuanxian.common.core.domain.model.YxLoginBody;
import com.yuanxian.common.core.domain.model.YxLoginUser;
import com.yuanxian.common.utils.YxSecurityUtils;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.framework.manager.YxAsyncManager;
import com.yuanxian.framework.manager.factory.YxAsyncFactory;
import com.yuanxian.framework.web.service.YxLoginService;
import com.yuanxian.framework.web.service.YxMenuPermissionService;
import com.yuanxian.common.core.domain.entity.YxMenu;
import com.yuanxian.system.service.IYxMenuService;
import com.yuanxian.framework.web.service.YxTokenService;
import com.yuanxian.system.service.IYxRoleService;

/**
 * 登录验证
 *
 * @author yuanxian
 */
@RestController
public class YxLoginController
{
    @Autowired
    private YxLoginService loginService;

    @Autowired
    private YxTokenService tokenService;

    @Autowired
    private YxMenuPermissionService menuPermissionService;

    @Autowired
    private IYxRoleService roleService;

    @Autowired
    private IYxMenuService menuService;

    /**
     * 登录方法
     */
    @PostMapping("/login")
    public YxAjaxResult login(@RequestBody YxLoginBody loginBody)
    {
        YxAjaxResult ajax = YxAjaxResult.success();
        // 用户登录
        String token = loginService.login(loginBody.getUsername(), loginBody.getPassword(), loginBody.getCode(),
                loginBody.getUuid());
        ajax.put(YxConstants.TOKEN, token);
        return ajax;
    }

    /**
     * 获取用户信息（用户、角色标识、权限标识；动态路由 getRouters 随菜单模块一起提供）
     */
    @GetMapping("getInfo")
    public YxAjaxResult getInfo()
    {
        YxLoginUser loginUser = YxSecurityUtils.getLoginUser();
        YxUser user = loginUser.getUser();
        // 角色集合
        Set<String> roles = roleService.selectRolePermissionByUserId(user.getUserId());
        // 权限集合
        Set<String> permissions = menuPermissionService.getMenuPermission(user);
        YxAjaxResult ajax = YxAjaxResult.success();
        ajax.put("user", user);
        ajax.put("roles", roles);
        ajax.put("permissions", permissions);
        return ajax;
    }

    /**
     * 获取路由信息（前端动态菜单）
     */
    @GetMapping("getRouters")
    public YxAjaxResult getRouters()
    {
        Long userId = YxSecurityUtils.getUserId();
        List<YxMenu> menus = menuService.selectMenuTreeByUserId(userId);
        return YxAjaxResult.success(menuService.buildMenus(menus));
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public YxAjaxResult logout()
    {
        YxLoginUser loginUser = YxSecurityUtils.getLoginUser();
        if (YxStringUtils.isNotNull(loginUser))
        {
            String userName = loginUser.getUsername();
            // 删除用户缓存记录
            tokenService.delLoginUser(loginUser.getToken());
            // 记录用户退出日志
            YxAsyncManager.me().execute(YxAsyncFactory.recordLogininfor(userName, YxConstants.LOGOUT, "退出成功"));
        }
        return YxAjaxResult.success("退出成功");
    }
}
