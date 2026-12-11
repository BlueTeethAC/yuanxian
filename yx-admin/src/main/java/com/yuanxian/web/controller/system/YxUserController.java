package com.yuanxian.web.controller.system;

import java.util.List;
import java.util.stream.Collectors;
import jakarta.servlet.http.HttpServletResponse;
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
import org.springframework.web.multipart.MultipartFile;
import com.yuanxian.common.annotation.YxLog;
import com.yuanxian.common.constant.YxUserConstants;
import com.yuanxian.common.core.controller.YxBaseController;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.core.domain.entity.YxDept;
import com.yuanxian.common.core.domain.entity.YxRole;
import com.yuanxian.common.core.domain.entity.YxUser;
import com.yuanxian.common.core.page.YxTableDataInfo;
import com.yuanxian.common.enums.YxBusinessType;
import com.yuanxian.common.utils.YxSecurityUtils;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.common.utils.poi.YxExcelUtil;
import com.yuanxian.system.service.IYxDeptService;
import com.yuanxian.system.service.IYxPostService;
import com.yuanxian.system.service.IYxRoleService;
import com.yuanxian.system.service.IYxUserService;

/**
 * 用户信息
 * 
 * @author yuanxian
 */
@RestController
@RequestMapping("/system/user")
public class YxUserController extends YxBaseController
{
    @Autowired
    private IYxUserService userService;

    @Autowired
    private IYxRoleService roleService;

    @Autowired
    private IYxDeptService deptService;

    @Autowired
    private IYxPostService postService;

    /**
     * 获取用户列表
     */
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/list")
    public YxTableDataInfo list(YxUser user)
    {
        startPage();
        List<YxUser> list = userService.selectUserList(user);
        return getDataTable(list);
    }

    @YxLog(title = "用户管理", businessType = YxBusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:user:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, YxUser user)
    {
        List<YxUser> list = userService.selectUserList(user);
        YxExcelUtil<YxUser> util = new YxExcelUtil<YxUser>(YxUser.class);
        util.exportExcel(response, list, "用户数据");
    }

    @YxLog(title = "用户管理", businessType = YxBusinessType.IMPORT)
    @PreAuthorize("@ss.hasPermi('system:user:import')")
    @PostMapping("/importData")
    public YxAjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        YxExcelUtil<YxUser> util = new YxExcelUtil<YxUser>(YxUser.class);
        List<YxUser> userList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = userService.importUser(userList, updateSupport, operName);
        return success(message);
    }

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response)
    {
        YxExcelUtil<YxUser> util = new YxExcelUtil<YxUser>(YxUser.class);
        util.importTemplateExcel(response, "用户数据");
    }

    /**
     * 根据用户编号获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:user:query')")
    @GetMapping(value = { "/", "/{userId}" })
    public YxAjaxResult getInfo(@PathVariable(value = "userId", required = false) Long userId)
    {
        userService.checkUserDataScope(userId);
        YxAjaxResult ajax = YxAjaxResult.success();
        List<YxRole> roles = roleService.selectRoleAll();
        ajax.put("roles", YxUser.isAdmin(userId) ? roles : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList()));
        ajax.put("posts", postService.selectPostAll());
        if (YxStringUtils.isNotNull(userId))
        {
            YxUser sysUser = userService.selectUserById(userId);
            ajax.put(YxAjaxResult.DATA_TAG, sysUser);
            ajax.put("postIds", postService.selectPostListByUserId(userId));
            ajax.put("roleIds", sysUser.getRoles().stream().map(YxRole::getRoleId).collect(Collectors.toList()));
        }
        return ajax;
    }

    /**
     * 新增用户
     */
    @PreAuthorize("@ss.hasPermi('system:user:add')")
    @YxLog(title = "用户管理", businessType = YxBusinessType.INSERT)
    @PostMapping
    public YxAjaxResult add(@Validated @RequestBody YxUser user)
    {
        if (YxUserConstants.NOT_UNIQUE.equals(userService.checkUserNameUnique(user)))
        {
            return error("新增用户'" + user.getUserName() + "'失败，登录账号已存在");
        }
        else if (YxStringUtils.isNotEmpty(user.getPhonenumber())
                && YxUserConstants.NOT_UNIQUE.equals(userService.checkPhoneUnique(user)))
        {
            return error("新增用户'" + user.getUserName() + "'失败，手机号码已存在");
        }
        else if (YxStringUtils.isNotEmpty(user.getEmail())
                && YxUserConstants.NOT_UNIQUE.equals(userService.checkEmailUnique(user)))
        {
            return error("新增用户'" + user.getUserName() + "'失败，邮箱账号已存在");
        }
        user.setCreateBy(getUsername());
        user.setPassword(YxSecurityUtils.encryptPassword(user.getPassword()));
        return toAjax(userService.insertUser(user));
    }

    /**
     * 修改用户
     */
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @YxLog(title = "用户管理", businessType = YxBusinessType.UPDATE)
    @PutMapping
    public YxAjaxResult edit(@Validated @RequestBody YxUser user)
    {
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getUserId());
        if (YxUserConstants.NOT_UNIQUE.equals(userService.checkUserNameUnique(user)))
        {
            return error("修改用户'" + user.getUserName() + "'失败，登录账号已存在");
        }
        else if (YxStringUtils.isNotEmpty(user.getPhonenumber())
                && YxUserConstants.NOT_UNIQUE.equals(userService.checkPhoneUnique(user)))
        {
            return error("修改用户'" + user.getUserName() + "'失败，手机号码已存在");
        }
        else if (YxStringUtils.isNotEmpty(user.getEmail())
                && YxUserConstants.NOT_UNIQUE.equals(userService.checkEmailUnique(user)))
        {
            return error("修改用户'" + user.getUserName() + "'失败，邮箱账号已存在");
        }
        user.setUpdateBy(getUsername());
        return toAjax(userService.updateUser(user));
    }

    /**
     * 删除用户
     */
    @PreAuthorize("@ss.hasPermi('system:user:remove')")
    @YxLog(title = "用户管理", businessType = YxBusinessType.DELETE)
    @DeleteMapping("/{userIds}")
    public YxAjaxResult remove(@PathVariable Long[] userIds)
    {
        if (ArrayUtils.contains(userIds, getUserId()))
        {
            return error("当前用户不能删除");
        }
        return toAjax(userService.deleteUserByIds(userIds));
    }

    /**
     * 重置密码
     */
    @PreAuthorize("@ss.hasPermi('system:user:resetPwd')")
    @YxLog(title = "用户管理", businessType = YxBusinessType.UPDATE)
    @PutMapping("/resetPwd")
    public YxAjaxResult resetPwd(@RequestBody YxUser user)
    {
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getUserId());
        user.setPassword(YxSecurityUtils.encryptPassword(user.getPassword()));
        user.setUpdateBy(getUsername());
        return toAjax(userService.resetPwd(user));
    }

    /**
     * 状态修改
     */
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @YxLog(title = "用户管理", businessType = YxBusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public YxAjaxResult changeStatus(@RequestBody YxUser user)
    {
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getUserId());
        user.setUpdateBy(getUsername());
        return toAjax(userService.updateUserStatus(user));
    }

    /**
     * 根据用户编号获取授权角色
     */
    @PreAuthorize("@ss.hasPermi('system:user:query')")
    @GetMapping("/authRole/{userId}")
    public YxAjaxResult authRole(@PathVariable("userId") Long userId)
    {
        YxAjaxResult ajax = YxAjaxResult.success();
        YxUser user = userService.selectUserById(userId);
        List<YxRole> roles = roleService.selectRolesByUserId(userId);
        ajax.put("user", user);
        ajax.put("roles", YxUser.isAdmin(userId) ? roles : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList()));
        return ajax;
    }

    /**
     * 用户授权角色
     */
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @YxLog(title = "用户管理", businessType = YxBusinessType.GRANT)
    @PutMapping("/authRole")
    public YxAjaxResult insertAuthRole(Long userId, Long[] roleIds)
    {
        userService.checkUserDataScope(userId);
        userService.insertUserAuth(userId, roleIds);
        return success();
    }

    /**
     * 获取部门树列表
     */
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/deptTree")
    public YxAjaxResult deptTree(YxDept dept)
    {
        return success(deptService.selectDeptTreeList(dept));
    }
}
