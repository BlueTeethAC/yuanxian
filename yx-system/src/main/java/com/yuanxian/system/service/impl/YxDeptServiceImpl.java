package com.yuanxian.system.service.impl;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.yuanxian.common.annotation.YxDataScope;
import com.yuanxian.common.constant.YxUserConstants;
import com.yuanxian.common.core.domain.YxTreeSelect;
import com.yuanxian.common.core.domain.entity.YxDept;
import com.yuanxian.common.core.domain.entity.YxRole;
import com.yuanxian.common.core.domain.entity.YxUser;
import com.yuanxian.common.core.text.YxConvert;
import com.yuanxian.common.exception.YxServiceException;
import com.yuanxian.common.utils.YxSecurityUtils;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.common.utils.spring.YxSpringUtils;
import com.yuanxian.system.mapper.YxDeptMapper;
import com.yuanxian.system.mapper.YxRoleMapper;
import com.yuanxian.system.service.IYxDeptService;

/**
 * 部门管理 服务实现
 * 
 * @author yuanxian
 */
@Service
public class YxDeptServiceImpl implements IYxDeptService
{
    @Autowired
    private YxDeptMapper deptMapper;

    @Autowired
    private YxRoleMapper roleMapper;

    /**
     * 查询部门管理数据
     * 
     * @param dept 部门信息
     * @return 部门信息集合
     */
    @Override
    @YxDataScope(deptAlias = "d")
    public List<YxDept> selectDeptList(YxDept dept)
    {
        return deptMapper.selectDeptList(dept);
    }

    /**
     * 查询部门树结构信息
     * 
     * @param dept 部门信息
     * @return 部门树信息集合
     */
    @Override
    public List<YxTreeSelect> selectDeptTreeList(YxDept dept)
    {
        List<YxDept> depts = YxSpringUtils.getAopProxy(this).selectDeptList(dept);
        return buildDeptTreeSelect(depts);
    }

    /**
     * 构建前端所需要树结构
     * 
     * @param depts 部门列表
     * @return 树结构列表
     */
    @Override
    public List<YxDept> buildDeptTree(List<YxDept> depts)
    {
        List<YxDept> returnList = new ArrayList<YxDept>();
        List<Long> tempList = depts.stream().map(YxDept::getDeptId).collect(Collectors.toList());
        for (YxDept dept : depts)
        {
            // 如果是顶级节点, 遍历该父节点的所有子节点
            if (!tempList.contains(dept.getParentId()))
            {
                recursionFn(depts, dept);
                returnList.add(dept);
            }
        }
        if (returnList.isEmpty())
        {
            returnList = depts;
        }
        return returnList;
    }

    /**
     * 构建前端所需要下拉树结构
     * 
     * @param depts 部门列表
     * @return 下拉树结构列表
     */
    @Override
    public List<YxTreeSelect> buildDeptTreeSelect(List<YxDept> depts)
    {
        List<YxDept> deptTrees = buildDeptTree(depts);
        return deptTrees.stream().map(YxTreeSelect::new).collect(Collectors.toList());
    }

    /**
     * 根据角色ID查询部门树信息
     * 
     * @param roleId 角色ID
     * @return 选中部门列表
     */
    @Override
    public List<Long> selectDeptListByRoleId(Long roleId)
    {
        YxRole role = roleMapper.selectRoleById(roleId);
        return deptMapper.selectDeptListByRoleId(roleId, role.isDeptCheckStrictly());
    }

    /**
     * 根据部门ID查询信息
     * 
     * @param deptId 部门ID
     * @return 部门信息
     */
    @Override
    public YxDept selectDeptById(Long deptId)
    {
        return deptMapper.selectDeptById(deptId);
    }

    /**
     * 根据ID查询所有子部门（正常状态）
     * 
     * @param deptId 部门ID
     * @return 子部门数
     */
    @Override
    public int selectNormalChildrenDeptById(Long deptId)
    {
        return deptMapper.selectNormalChildrenDeptById(deptId);
    }

    /**
     * 是否存在子节点
     * 
     * @param deptId 部门ID
     * @return 结果
     */
    @Override
    public boolean hasChildByDeptId(Long deptId)
    {
        int result = deptMapper.hasChildByDeptId(deptId);
        return result > 0;
    }

    /**
     * 查询部门是否存在用户
     * 
     * @param deptId 部门ID
     * @return 结果 true 存在 false 不存在
     */
    @Override
    public boolean checkDeptExistUser(Long deptId)
    {
        int result = deptMapper.checkDeptExistUser(deptId);
        return result > 0;
    }

    /**
     * 校验部门名称是否唯一
     * 
     * @param dept 部门信息
     * @return 结果
     */
    @Override
    public String checkDeptNameUnique(YxDept dept)
    {
        Long deptId = YxStringUtils.isNull(dept.getDeptId()) ? -1L : dept.getDeptId();
        YxDept info = deptMapper.checkDeptNameUnique(dept.getDeptName(), dept.getParentId());
        if (YxStringUtils.isNotNull(info) && info.getDeptId().longValue() != deptId.longValue())
        {
            return YxUserConstants.NOT_UNIQUE;
        }
        return YxUserConstants.UNIQUE;
    }

    /**
     * 校验部门是否有数据权限
     * 
     * @param deptId 部门id
     */
    @Override
    public void checkDeptDataScope(Long deptId)
    {
        if (!YxUser.isAdmin(YxSecurityUtils.getUserId()))
        {
            YxDept dept = new YxDept();
            dept.setDeptId(deptId);
            List<YxDept> depts = YxSpringUtils.getAopProxy(this).selectDeptList(dept);
            if (YxStringUtils.isEmpty(depts))
            {
                throw new YxServiceException("没有权限访问部门数据！");
            }
        }
    }

    /**
     * 新增保存部门信息
     * 
     * @param dept 部门信息
     * @return 结果
     */
    @Override
    public int insertDept(YxDept dept)
    {
        YxDept info = deptMapper.selectDeptById(dept.getParentId());
        // 如果父节点不为正常状态,则不允许新增子节点
        if (!YxUserConstants.DEPT_NORMAL.equals(info.getStatus()))
        {
            throw new YxServiceException("部门停用，不允许新增");
        }
        dept.setAncestors(info.getAncestors() + "," + dept.getParentId());
        return deptMapper.insertDept(dept);
    }

    /**
     * 修改保存部门信息
     * 
     * @param dept 部门信息
     * @return 结果
     */
    @Override
    public int updateDept(YxDept dept)
    {
        YxDept newParentDept = deptMapper.selectDeptById(dept.getParentId());
        YxDept oldDept = deptMapper.selectDeptById(dept.getDeptId());
        if (YxStringUtils.isNotNull(newParentDept) && YxStringUtils.isNotNull(oldDept))
        {
            String newAncestors = newParentDept.getAncestors() + "," + newParentDept.getDeptId();
            String oldAncestors = oldDept.getAncestors();
            dept.setAncestors(newAncestors);
            updateDeptChildren(dept.getDeptId(), newAncestors, oldAncestors);
        }
        int result = deptMapper.updateDept(dept);
        if (YxUserConstants.DEPT_NORMAL.equals(dept.getStatus()) && YxStringUtils.isNotEmpty(dept.getAncestors())
                && !YxStringUtils.equals("0", dept.getAncestors()))
        {
            // 如果该部门是启用状态，则启用该部门的所有上级部门
            updateParentDeptStatusNormal(dept);
        }
        return result;
    }

    /**
     * 修改该部门的父级部门状态
     * 
     * @param dept 当前部门
     */
    private void updateParentDeptStatusNormal(YxDept dept)
    {
        String ancestors = dept.getAncestors();
        Long[] deptIds = YxConvert.toLongArray(ancestors);
        deptMapper.updateDeptStatusNormal(deptIds);
    }

    /**
     * 修改子元素关系
     * 
     * @param deptId 被修改的部门ID
     * @param newAncestors 新的父ID集合
     * @param oldAncestors 旧的父ID集合
     */
    public void updateDeptChildren(Long deptId, String newAncestors, String oldAncestors)
    {
        List<YxDept> children = deptMapper.selectChildrenDeptById(deptId);
        for (YxDept child : children)
        {
            child.setAncestors(child.getAncestors().replaceFirst(oldAncestors, newAncestors));
        }
        if (children.size() > 0)
        {
            deptMapper.updateDeptChildren(children);
        }
    }

    /**
     * 删除部门管理信息
     * 
     * @param deptId 部门ID
     * @return 结果
     */
    @Override
    public int deleteDeptById(Long deptId)
    {
        return deptMapper.deleteDeptById(deptId);
    }

    /**
     * 递归列表
     */
    private void recursionFn(List<YxDept> list, YxDept t)
    {
        // 得到子节点列表
        List<YxDept> childList = getChildList(list, t);
        t.setChildren(childList);
        for (YxDept tChild : childList)
        {
            if (hasChild(list, tChild))
            {
                recursionFn(list, tChild);
            }
        }
    }

    /**
     * 得到子节点列表
     */
    private List<YxDept> getChildList(List<YxDept> list, YxDept t)
    {
        List<YxDept> tlist = new ArrayList<YxDept>();
        Iterator<YxDept> it = list.iterator();
        while (it.hasNext())
        {
            YxDept n = (YxDept) it.next();
            if (YxStringUtils.isNotNull(n.getParentId()) && n.getParentId().longValue() == t.getDeptId().longValue())
            {
                tlist.add(n);
            }
        }
        return tlist;
    }

    /**
     * 判断是否有子节点
     */
    private boolean hasChild(List<YxDept> list, YxDept t)
    {
        return getChildList(list, t).size() > 0;
    }
}
