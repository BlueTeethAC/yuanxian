package com.yuanxian.framework.web.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.yuanxian.common.core.domain.entity.YxRole;
import com.yuanxian.common.core.domain.entity.YxUser;
import com.yuanxian.system.service.IYxMenuService;
import com.yuanxian.system.service.IYxRoleService;

/**
 * 角色与菜单权限解析
 *
 * @author yuanxian
 */
@Component
public class YxMenuPermissionService
{
    @Autowired
    private IYxRoleService roleService;

    @Autowired
    private IYxMenuService menuService;

    /** 获取角色集（管理员为 admin） */
    public Set<String> getRolePermission(YxUser user)
    {
        Set<String> roles = new HashSet<>();
        // 管理员拥有所有权限
        if (user.isAdmin())
        {
            roles.add("admin");
        }
        else
        {
            roles.addAll(roleService.selectRolePermissionByUserId(user.getUserId()));
        }
        return roles;
    }

    /** 获取菜单权限集（管理员为 *:*:*） */
    public Set<String> getMenuPermission(YxUser user)
    {
        Set<String> perms = new HashSet<>();
        // 管理员拥有所有权限
        if (user.isAdmin())
        {
            perms.add("*:*:*");
        }
        else
        {
            List<YxRole> roles = user.getRoles();
            if (roles != null && roles.size() > 1)
            {
                // 多角色设置permissions属性，以便数据权限匹配权限
                for (YxRole role : roles)
                {
                    Set<String> rolePerms = menuService.selectMenuPermsByRoleId(role.getRoleId());
                    role.setPermissions(rolePerms);
                    perms.addAll(rolePerms);
                }
            }
            else
            {
                perms.addAll(menuService.selectMenuPermsByUserId(user.getUserId()));
            }
        }
        return perms;
    }
}
