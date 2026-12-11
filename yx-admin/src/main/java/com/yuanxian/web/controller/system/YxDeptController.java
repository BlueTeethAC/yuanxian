package com.yuanxian.web.controller.system;

import java.util.List;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.yuanxian.common.annotation.YxLog;
import com.yuanxian.common.constant.YxUserConstants;
import com.yuanxian.common.core.controller.YxBaseController;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.core.domain.entity.YxDept;
import com.yuanxian.common.enums.YxBusinessType;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.system.service.IYxDeptService;

/**
 * 部门信息
 * 
 * @author yuanxian
 */
@RestController
@RequestMapping("/system/dept")
public class YxDeptController extends YxBaseController
{
    @Autowired
    private IYxDeptService deptService;

    /**
     * 获取部门列表
     */
    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    @GetMapping("/list")
    public YxAjaxResult list(YxDept dept)
    {
        List<YxDept> depts = deptService.selectDeptList(dept);
        return success(depts);
    }

    /**
     * 查询部门列表（排除节点）
     */
    @PreAuthorize("@ss.hasPermi('system:dept:list')")
    @GetMapping("/list/exclude/{deptId}")
    public YxAjaxResult excludeChild(@PathVariable(value = "deptId", required = false) Long deptId)
    {
        List<YxDept> depts = deptService.selectDeptList(new YxDept());
        depts.removeIf(d -> d.getDeptId().intValue() == deptId || ArrayUtils.contains(YxStringUtils.split(d.getAncestors(), ","), deptId + ""));
        return success(depts);
    }

    /**
     * 根据部门编号获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:dept:query')")
    @GetMapping(value = "/{deptId}")
    public YxAjaxResult getInfo(@PathVariable Long deptId)
    {
        deptService.checkDeptDataScope(deptId);
        return success(deptService.selectDeptById(deptId));
    }

    /**
     * 新增部门
     */
    @PreAuthorize("@ss.hasPermi('system:dept:add')")
    @YxLog(title = "部门管理", businessType = YxBusinessType.INSERT)
    @PostMapping
    public YxAjaxResult add(@Validated @RequestBody YxDept dept)
    {
        if (YxUserConstants.NOT_UNIQUE.equals(deptService.checkDeptNameUnique(dept)))
        {
            return error("新增部门'" + dept.getDeptName() + "'失败，部门名称已存在");
        }
        dept.setCreateBy(getUsername());
        return toAjax(deptService.insertDept(dept));
    }

    /**
     * 修改部门
     */
    @PreAuthorize("@ss.hasPermi('system:dept:edit')")
    @YxLog(title = "部门管理", businessType = YxBusinessType.UPDATE)
    @PutMapping
    public YxAjaxResult edit(@Validated @RequestBody YxDept dept)
    {
        Long deptId = dept.getDeptId();
        deptService.checkDeptDataScope(deptId);
        if (YxUserConstants.NOT_UNIQUE.equals(deptService.checkDeptNameUnique(dept)))
        {
            return error("修改部门'" + dept.getDeptName() + "'失败，部门名称已存在");
        }
        else if (dept.getParentId().equals(deptId))
        {
            return error("修改部门'" + dept.getDeptName() + "'失败，上级部门不能是自己");
        }
        else if (YxStringUtils.equals(YxUserConstants.DEPT_DISABLE, dept.getStatus()) && deptService.selectNormalChildrenDeptById(deptId) > 0)
        {
            return error("该部门包含未停用的子部门！");
        }
        dept.setUpdateBy(getUsername());
        return toAjax(deptService.updateDept(dept));
    }

    /**
     * 删除部门
     */
    @PreAuthorize("@ss.hasPermi('system:dept:remove')")
    @YxLog(title = "部门管理", businessType = YxBusinessType.DELETE)
    @DeleteMapping("/{deptId}")
    public YxAjaxResult remove(@PathVariable Long deptId)
    {
        if (deptService.hasChildByDeptId(deptId))
        {
            return warn("存在下级部门,不允许删除");
        }
        if (deptService.checkDeptExistUser(deptId))
        {
            return warn("部门存在用户,不允许删除");
        }
        deptService.checkDeptDataScope(deptId);
        return toAjax(deptService.deleteDeptById(deptId));
    }
}
