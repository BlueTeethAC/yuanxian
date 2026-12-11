package com.yuanxian.framework.web.service;

import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.yuanxian.common.core.domain.entity.YxRole;
import com.yuanxian.common.core.domain.model.YxLoginUser;
import com.yuanxian.common.utils.YxSecurityUtils;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.framework.security.context.YxPermissionContextHolder;

/**
 * 权限校验服务（bean 名保留为 ss，用法 @PreAuthorize("@ss.hasPermi('system:user:list')")）
 *
 * @author yuanxian
 */
@Service("ss")
public class YxPermissionService
{
    /** 所有权限标识 */
    private static final String ALL_PERMISSION = "*:*:*";

    /** 管理员角色标识 */
    private static final String SUPER_ADMIN = "admin";

    private static final String ROLE_DELIMETER = ",";

    private static final String PERMISSION_DELIMETER = ",";

    /** 验证用户是否具备某权限 */
    public boolean hasPermi(String permission)
    {
        if (YxStringUtils.isEmpty(permission))
        {
            return false;
        }
        YxLoginUser loginUser = YxSecurityUtils.getLoginUser();
        if (YxStringUtils.isNull(loginUser) || CollectionUtils.isEmpty(loginUser.getPermissions()))
        {
            return false;
        }
        YxPermissionContextHolder.setContext(permission);
        return hasPermissions(loginUser.getPermissions(), permission);
    }

    /** 验证用户是否不具备某权限，与 hasPermi 相反 */
    public boolean lacksPermi(String permission)
    {
        return !hasPermi(permission);
    }

    /** 验证用户是否具有以下任意一个权限 */
    public boolean hasAnyPermi(String permissions)
    {
        if (YxStringUtils.isEmpty(permissions))
        {
            return false;
        }
        YxLoginUser loginUser = YxSecurityUtils.getLoginUser();
        if (YxStringUtils.isNull(loginUser) || CollectionUtils.isEmpty(loginUser.getPermissions()))
        {
            return false;
        }
        YxPermissionContextHolder.setContext(permissions);
        Set<String> authorities = loginUser.getPermissions();
        for (String permission : permissions.split(PERMISSION_DELIMETER))
        {
            if (permission != null && hasPermissions(authorities, permission))
            {
                return true;
            }
        }
        return false;
    }

    /** 判断用户是否拥有某个角色 */
    public boolean hasRole(String role)
    {
        if (YxStringUtils.isEmpty(role))
        {
            return false;
        }
        YxLoginUser loginUser = YxSecurityUtils.getLoginUser();
        if (YxStringUtils.isNull(loginUser) || CollectionUtils.isEmpty(loginUser.getUser().getRoles()))
        {
            return false;
        }
        for (YxRole yxRole : loginUser.getUser().getRoles())
        {
            String roleKey = yxRole.getRoleKey();
            if (SUPER_ADMIN.equals(roleKey) || roleKey.equals(YxStringUtils.trim(role)))
            {
                return true;
            }
        }
        return false;
    }

    /** 验证用户是否不具备某角色，与 hasRole 相反 */
    public boolean lacksRole(String role)
    {
        return !hasRole(role);
    }

    /** 验证用户是否具有以下任意一个角色 */
    public boolean hasAnyRoles(String roles)
    {
        if (YxStringUtils.isEmpty(roles))
        {
            return false;
        }
        YxLoginUser loginUser = YxSecurityUtils.getLoginUser();
        if (YxStringUtils.isNull(loginUser) || CollectionUtils.isEmpty(loginUser.getUser().getRoles()))
        {
            return false;
        }
        for (String role : roles.split(ROLE_DELIMETER))
        {
            if (hasRole(role))
            {
                return true;
            }
        }
        return false;
    }

    /** 判断是否包含权限 */
    private boolean hasPermissions(Set<String> permissions, String permission)
    {
        return permissions.contains(ALL_PERMISSION) || permissions.contains(YxStringUtils.trim(permission));
    }
}
