package com.yuanxian.system.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.yuanxian.common.annotation.YxDataScope;
import com.yuanxian.common.constant.YxUserConstants;
import com.yuanxian.common.core.domain.entity.YxRole;
import com.yuanxian.common.core.domain.entity.YxUser;
import com.yuanxian.common.exception.YxServiceException;
import com.yuanxian.common.utils.YxSecurityUtils;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.common.utils.spring.YxSpringUtils;
import com.yuanxian.system.domain.YxRoleDept;
import com.yuanxian.system.domain.YxRoleMenu;
import com.yuanxian.system.domain.YxUserRole;
import com.yuanxian.system.mapper.YxRoleDeptMapper;
import com.yuanxian.system.mapper.YxRoleMapper;
import com.yuanxian.system.mapper.YxRoleMenuMapper;
import com.yuanxian.system.mapper.YxUserRoleMapper;
import com.yuanxian.system.service.IYxRoleService;

/**
 * 角色 业务层处理
 * 
 * @author yuanxian
 */
@Service
public class YxRoleServiceImpl implements IYxRoleService
{
    @Autowired
    private YxRoleMapper roleMapper;

    @Autowired
    private YxRoleMenuMapper roleMenuMapper;

    @Autowired
    private YxUserRoleMapper userRoleMapper;

    @Autowired
    private YxRoleDeptMapper roleDeptMapper;

    /**
     * 根据条件分页查询角色数据
     * 
     * @param role 角色信息
     * @return 角色数据集合信息
     */
    @Override
    @YxDataScope(deptAlias = "d")
    public List<YxRole> selectRoleList(YxRole role)
    {
        return roleMapper.selectRoleList(role);
    }

    /**
     * 根据用户ID查询角色
     * 
     * @param userId 用户ID
     * @return 角色列表
     */
    @Override
    public List<YxRole> selectRolesByUserId(Long userId)
    {
        List<YxRole> userRoles = roleMapper.selectRolePermissionByUserId(userId);
        List<YxRole> roles = selectRoleAll();
        for (YxRole role : roles)
        {
            for (YxRole userRole : userRoles)
            {
                if (role.getRoleId().longValue() == userRole.getRoleId().longValue())
                {
                    role.setFlag(true);
                    break;
                }
            }
        }
        return roles;
    }

    /**
     * 根据用户ID查询权限
     * 
     * @param userId 用户ID
     * @return 权限列表
     */
    @Override
    public Set<String> selectRolePermissionByUserId(Long userId)
    {
        List<YxRole> perms = roleMapper.selectRolePermissionByUserId(userId);
        Set<String> permsSet = new HashSet<>();
        for (YxRole perm : perms)
        {
            if (YxStringUtils.isNotNull(perm))
            {
                permsSet.addAll(Arrays.asList(perm.getRoleKey().trim().split(",")));
            }
        }
        return permsSet;
    }

    /**
     * 查询所有角色
     * 
     * @return 角色列表
     */
    @Override
    public List<YxRole> selectRoleAll()
    {
        return YxSpringUtils.getAopProxy(this).selectRoleList(new YxRole());
    }

    /**
     * 根据用户ID获取角色选择框列表
     * 
     * @param userId 用户ID
     * @return 选中角色ID列表
     */
    @Override
    public List<Long> selectRoleListByUserId(Long userId)
    {
        return roleMapper.selectRoleListByUserId(userId);
    }

    /**
     * 通过角色ID查询角色
     * 
     * @param roleId 角色ID
     * @return 角色对象信息
     */
    @Override
    public YxRole selectRoleById(Long roleId)
    {
        return roleMapper.selectRoleById(roleId);
    }

    /**
     * 校验角色名称是否唯一
     * 
     * @param role 角色信息
     * @return 结果
     */
    @Override
    public String checkRoleNameUnique(YxRole role)
    {
        Long roleId = YxStringUtils.isNull(role.getRoleId()) ? -1L : role.getRoleId();
        YxRole info = roleMapper.checkRoleNameUnique(role.getRoleName());
        if (YxStringUtils.isNotNull(info) && info.getRoleId().longValue() != roleId.longValue())
        {
            return YxUserConstants.NOT_UNIQUE;
        }
        return YxUserConstants.UNIQUE;
    }

    /**
     * 校验角色权限是否唯一
     * 
     * @param role 角色信息
     * @return 结果
     */
    @Override
    public String checkRoleKeyUnique(YxRole role)
    {
        Long roleId = YxStringUtils.isNull(role.getRoleId()) ? -1L : role.getRoleId();
        YxRole info = roleMapper.checkRoleKeyUnique(role.getRoleKey());
        if (YxStringUtils.isNotNull(info) && info.getRoleId().longValue() != roleId.longValue())
        {
            return YxUserConstants.NOT_UNIQUE;
        }
        return YxUserConstants.UNIQUE;
    }

    /**
     * 校验角色是否允许操作
     * 
     * @param role 角色信息
     */
    @Override
    public void checkRoleAllowed(YxRole role)
    {
        if (YxStringUtils.isNotNull(role.getRoleId()) && role.isAdmin())
        {
            throw new YxServiceException("不允许操作超级管理员角色");
        }
    }

    /**
     * 校验角色是否有数据权限
     * 
     * @param roleId 角色id
     */
    @Override
    public void checkRoleDataScope(Long roleId)
    {
        if (!YxUser.isAdmin(YxSecurityUtils.getUserId()))
        {
            YxRole role = new YxRole();
            role.setRoleId(roleId);
            List<YxRole> roles = YxSpringUtils.getAopProxy(this).selectRoleList(role);
            if (YxStringUtils.isEmpty(roles))
            {
                throw new YxServiceException("没有权限访问角色数据！");
            }
        }
    }

    /**
     * 通过角色ID查询角色使用数量
     * 
     * @param roleId 角色ID
     * @return 结果
     */
    @Override
    public int countUserRoleByRoleId(Long roleId)
    {
        return userRoleMapper.countUserRoleByRoleId(roleId);
    }

    /**
     * 新增保存角色信息
     * 
     * @param role 角色信息
     * @return 结果
     */
    @Override
    @Transactional
    public int insertRole(YxRole role)
    {
        // 新增角色信息
        roleMapper.insertRole(role);
        return insertRoleMenu(role);
    }

    /**
     * 修改保存角色信息
     * 
     * @param role 角色信息
     * @return 结果
     */
    @Override
    @Transactional
    public int updateRole(YxRole role)
    {
        // 修改角色信息
        roleMapper.updateRole(role);
        // 删除角色与菜单关联
        roleMenuMapper.deleteRoleMenuByRoleId(role.getRoleId());
        return insertRoleMenu(role);
    }

    /**
     * 修改角色状态
     * 
     * @param role 角色信息
     * @return 结果
     */
    @Override
    public int updateRoleStatus(YxRole role)
    {
        return roleMapper.updateRole(role);
    }

    /**
     * 修改数据权限信息
     * 
     * @param role 角色信息
     * @return 结果
     */
    @Override
    @Transactional
    public int authDataScope(YxRole role)
    {
        // 修改角色信息
        roleMapper.updateRole(role);
        // 删除角色与部门关联
        roleDeptMapper.deleteRoleDeptByRoleId(role.getRoleId());
        // 新增角色和部门信息（数据权限）
        return insertRoleDept(role);
    }

    /**
     * 新增角色菜单信息
     * 
     * @param role 角色对象
     */
    public int insertRoleMenu(YxRole role)
    {
        int rows = 1;
        // 新增用户与角色管理
        List<YxRoleMenu> list = new ArrayList<YxRoleMenu>();
        for (Long menuId : role.getMenuIds())
        {
            YxRoleMenu rm = new YxRoleMenu();
            rm.setRoleId(role.getRoleId());
            rm.setMenuId(menuId);
            list.add(rm);
        }
        if (list.size() > 0)
        {
            rows = roleMenuMapper.batchRoleMenu(list);
        }
        return rows;
    }

    /**
     * 新增角色部门信息(数据权限)
     *
     * @param role 角色对象
     */
    public int insertRoleDept(YxRole role)
    {
        int rows = 1;
        // 新增角色与部门（数据权限）管理
        List<YxRoleDept> list = new ArrayList<YxRoleDept>();
        for (Long deptId : role.getDeptIds())
        {
            YxRoleDept rd = new YxRoleDept();
            rd.setRoleId(role.getRoleId());
            rd.setDeptId(deptId);
            list.add(rd);
        }
        if (list.size() > 0)
        {
            rows = roleDeptMapper.batchRoleDept(list);
        }
        return rows;
    }

    /**
     * 通过角色ID删除角色
     * 
     * @param roleId 角色ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteRoleById(Long roleId)
    {
        // 删除角色与菜单关联
        roleMenuMapper.deleteRoleMenuByRoleId(roleId);
        // 删除角色与部门关联
        roleDeptMapper.deleteRoleDeptByRoleId(roleId);
        return roleMapper.deleteRoleById(roleId);
    }

    /**
     * 批量删除角色信息
     * 
     * @param roleIds 需要删除的角色ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteRoleByIds(Long[] roleIds)
    {
        for (Long roleId : roleIds)
        {
            checkRoleAllowed(new YxRole(roleId));
            checkRoleDataScope(roleId);
            YxRole role = selectRoleById(roleId);
            if (countUserRoleByRoleId(roleId) > 0)
            {
                throw new YxServiceException(String.format("%1$s已分配,不能删除", role.getRoleName()));
            }
        }
        // 删除角色与菜单关联
        roleMenuMapper.deleteRoleMenu(roleIds);
        // 删除角色与部门关联
        roleDeptMapper.deleteRoleDept(roleIds);
        return roleMapper.deleteRoleByIds(roleIds);
    }

    /**
     * 取消授权用户角色
     * 
     * @param userRole 用户和角色关联信息
     * @return 结果
     */
    @Override
    public int deleteAuthUser(YxUserRole userRole)
    {
        return userRoleMapper.deleteUserRoleInfo(userRole);
    }

    /**
     * 批量取消授权用户角色
     * 
     * @param roleId 角色ID
     * @param userIds 需要取消授权的用户数据ID
     * @return 结果
     */
    @Override
    public int deleteAuthUsers(Long roleId, Long[] userIds)
    {
        return userRoleMapper.deleteUserRoleInfos(roleId, userIds);
    }

    /**
     * 批量选择授权用户角色
     * 
     * @param roleId 角色ID
     * @param userIds 需要授权的用户数据ID
     * @return 结果
     */
    @Override
    public int insertAuthUsers(Long roleId, Long[] userIds)
    {
        // 新增用户与角色管理
        List<YxUserRole> list = new ArrayList<YxUserRole>();
        for (Long userId : userIds)
        {
            YxUserRole ur = new YxUserRole();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            list.add(ur);
        }
        return userRoleMapper.batchUserRole(list);
    }
}
