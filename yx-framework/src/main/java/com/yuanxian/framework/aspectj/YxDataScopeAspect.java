package com.yuanxian.framework.aspectj;

import java.util.ArrayList;
import java.util.List;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import com.yuanxian.common.annotation.YxDataScope;
import com.yuanxian.common.core.domain.YxBaseEntity;
import com.yuanxian.common.core.domain.entity.YxRole;
import com.yuanxian.common.core.domain.entity.YxUser;
import com.yuanxian.common.core.domain.model.YxLoginUser;
import com.yuanxian.common.core.text.YxConvert;
import com.yuanxian.common.utils.YxSecurityUtils;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.framework.security.context.YxPermissionContextHolder;

/**
 * 数据过滤切面：按角色的数据范围拼接 SQL 片段写入 params.dataScope
 *
 * @author yuanxian
 */
@Aspect
@Component
public class YxDataScopeAspect
{
    /** 全部数据权限 */
    public static final String DATA_SCOPE_ALL = "1";

    /** 自定数据权限 */
    public static final String DATA_SCOPE_CUSTOM = "2";

    /** 部门数据权限 */
    public static final String DATA_SCOPE_DEPT = "3";

    /** 部门及以下数据权限 */
    public static final String DATA_SCOPE_DEPT_AND_CHILD = "4";

    /** 仅本人数据权限 */
    public static final String DATA_SCOPE_SELF = "5";

    /** 数据权限过滤关键字 */
    public static final String DATA_SCOPE = "dataScope";

    @Before("@annotation(controllerDataScope)")
    public void doBefore(JoinPoint point, YxDataScope controllerDataScope) throws Throwable
    {
        clearDataScope(point);
        handleDataScope(point, controllerDataScope);
    }

    protected void handleDataScope(final JoinPoint joinPoint, YxDataScope controllerDataScope)
    {
        // 获取当前的用户
        YxLoginUser loginUser = YxSecurityUtils.getLoginUser();
        if (YxStringUtils.isNotNull(loginUser))
        {
            YxUser currentUser = loginUser.getUser();
            // 如果是超级管理员，则不过滤数据
            if (YxStringUtils.isNotNull(currentUser) && !currentUser.isAdmin())
            {
                String permission = YxStringUtils.defaultIfEmpty(controllerDataScope.permission(),
                        YxPermissionContextHolder.getContext());
                dataScopeFilter(joinPoint, currentUser, controllerDataScope.deptAlias(), controllerDataScope.userAlias(),
                        permission);
            }
        }
    }

    /**
     * 数据范围过滤
     *
     * @param joinPoint 切点
     * @param user 用户
     * @param userAlias 别名
     */
    public static void dataScopeFilter(JoinPoint joinPoint, YxUser user, String deptAlias, String userAlias, String permission)
    {
        StringBuilder sqlString = new StringBuilder();
        List<String> conditions = new ArrayList<String>();

        for (YxRole role : user.getRoles())
        {
            String dataScope = role.getDataScope();
            if (!DATA_SCOPE_CUSTOM.equals(dataScope) && conditions.contains(dataScope))
            {
                continue;
            }
            if (YxStringUtils.isNotEmpty(permission) && YxStringUtils.isNotEmpty(role.getPermissions())
                    && !YxStringUtils.containsAny(role.getPermissions(), YxConvert.toStrArray(permission)))
            {
                continue;
            }
            if (DATA_SCOPE_ALL.equals(dataScope))
            {
                sqlString = new StringBuilder();
                break;
            }
            else if (DATA_SCOPE_CUSTOM.equals(dataScope))
            {
                sqlString.append(YxStringUtils.format(
                        " OR {}.dept_id IN ( SELECT dept_id FROM yx_role_dept WHERE role_id = {} ) ", deptAlias,
                        role.getRoleId()));
            }
            else if (DATA_SCOPE_DEPT.equals(dataScope))
            {
                sqlString.append(YxStringUtils.format(" OR {}.dept_id = {} ", deptAlias, user.getDeptId()));
            }
            else if (DATA_SCOPE_DEPT_AND_CHILD.equals(dataScope))
            {
                sqlString.append(YxStringUtils.format(
                        " OR {}.dept_id IN ( SELECT dept_id FROM yx_dept WHERE dept_id = {} or find_in_set( {} , ancestors ) )",
                        deptAlias, user.getDeptId(), user.getDeptId()));
            }
            else if (DATA_SCOPE_SELF.equals(dataScope))
            {
                if (YxStringUtils.isNotBlank(userAlias))
                {
                    sqlString.append(YxStringUtils.format(" OR {}.user_id = {} ", userAlias, user.getUserId()));
                }
                else
                {
                    // 数据权限为仅本人且没有userAlias别名不查询任何数据
                    sqlString.append(YxStringUtils.format(" OR {}.dept_id = 0 ", deptAlias));
                }
            }
            conditions.add(dataScope);
        }

        if (YxStringUtils.isNotBlank(sqlString.toString()))
        {
            Object params = joinPoint.getArgs()[0];
            if (YxStringUtils.isNotNull(params) && params instanceof YxBaseEntity)
            {
                YxBaseEntity baseEntity = (YxBaseEntity) params;
                baseEntity.getParams().put(DATA_SCOPE, " AND (" + sqlString.substring(4) + ")");
            }
        }
    }

    /**
     * 拼接权限sql前先清空params.dataScope参数防止注入
     */
    private void clearDataScope(final JoinPoint joinPoint)
    {
        Object params = joinPoint.getArgs()[0];
        if (YxStringUtils.isNotNull(params) && params instanceof YxBaseEntity)
        {
            YxBaseEntity baseEntity = (YxBaseEntity) params;
            baseEntity.getParams().put(DATA_SCOPE, "");
        }
    }
}
