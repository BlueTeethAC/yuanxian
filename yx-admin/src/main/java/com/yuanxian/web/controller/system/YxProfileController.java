package com.yuanxian.web.controller.system;

import com.yuanxian.common.utils.YxRsaUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.yuanxian.common.annotation.YxLog;
import com.yuanxian.common.config.YxYuanxianConfig;
import com.yuanxian.common.constant.YxUserConstants;
import com.yuanxian.common.core.controller.YxBaseController;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.core.domain.entity.YxUser;
import com.yuanxian.common.core.domain.model.YxLoginUser;
import com.yuanxian.common.enums.YxBusinessType;
import com.yuanxian.common.utils.YxSecurityUtils;
import com.yuanxian.common.utils.file.YxFileUploadUtils;
import com.yuanxian.common.utils.file.YxMimeTypeUtils;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.file.service.YxFileService;
import com.yuanxian.framework.web.service.YxTokenService;
import com.yuanxian.system.service.IYxUserService;

/**
 * 个人信息 业务处理
 * 
 * @author yuanxian
 */
@RestController
@RequestMapping("/system/user/profile")
public class YxProfileController extends YxBaseController
{
    @Autowired
    private IYxUserService userService;

    @Autowired
    private YxTokenService tokenService;

    @Autowired
    private ObjectProvider<YxFileService> fileServiceProvider;

    /**
     * 个人信息
     */
    @GetMapping
    public YxAjaxResult profile()
    {
        YxLoginUser loginUser = getLoginUser();
        YxUser user = loginUser.getUser();
        YxAjaxResult ajax = YxAjaxResult.success(user);
        ajax.put("roleGroup", userService.selectUserRoleGroup(loginUser.getUsername()));
        ajax.put("postGroup", userService.selectUserPostGroup(loginUser.getUsername()));
        return ajax;
    }

    /**
     * 修改用户
     */
    @YxLog(title = "个人信息", businessType = YxBusinessType.UPDATE)
    @PutMapping
    public YxAjaxResult updateProfile(@RequestBody YxUser user)
    {
        YxLoginUser loginUser = getLoginUser();
        YxUser sysUser = loginUser.getUser();
        user.setUserName(sysUser.getUserName());
        if (YxStringUtils.isNotEmpty(user.getPhonenumber())
                && YxUserConstants.NOT_UNIQUE.equals(userService.checkPhoneUnique(user)))
        {
            return error("修改用户'" + user.getUserName() + "'失败，手机号码已存在");
        }
        if (YxStringUtils.isNotEmpty(user.getEmail())
                && YxUserConstants.NOT_UNIQUE.equals(userService.checkEmailUnique(user)))
        {
            return error("修改用户'" + user.getUserName() + "'失败，邮箱账号已存在");
        }
        user.setUserId(sysUser.getUserId());
        user.setPassword(null);
        user.setAvatar(null);
        user.setDeptId(null);
        if (userService.updateUserProfile(user) > 0)
        {
            // 更新缓存用户信息
            sysUser.setNickName(user.getNickName());
            sysUser.setPhonenumber(user.getPhonenumber());
            sysUser.setEmail(user.getEmail());
            sysUser.setSex(user.getSex());
            tokenService.setLoginUser(loginUser);
            return success();
        }
        return error("修改个人信息异常，请联系管理员");
    }

    /**
     * 重置密码
     */
    @YxLog(title = "个人信息", businessType = YxBusinessType.UPDATE)
    @PutMapping("/updatePwd")
    public YxAjaxResult updatePwd(String oldPassword, String newPassword) throws Exception {
        YxLoginUser loginUser = getLoginUser();
        String userName = loginUser.getUsername();
        String password = loginUser.getPassword();

        oldPassword = YxRsaUtils.decryptByPrivateKey(oldPassword);
        newPassword = YxRsaUtils.decryptByPrivateKey(newPassword);

        if (!YxSecurityUtils.matchesPassword(oldPassword, password))
        {
            return error("修改密码失败，旧密码错误");
        }
        if (YxSecurityUtils.matchesPassword(newPassword, password))
        {
            return error("新密码不能与旧密码相同");
        }
        if (userService.resetUserPwd(userName, YxSecurityUtils.encryptPassword(newPassword)) > 0)
        {
            // 更新缓存用户密码
            loginUser.getUser().setPassword(YxSecurityUtils.encryptPassword(newPassword));
            tokenService.setLoginUser(loginUser);
            return success();
        }
        return error("修改密码异常，请联系管理员");
    }

    /**
     * 头像上传
     */
    @YxLog(title = "用户头像", businessType = YxBusinessType.UPDATE)
    @PostMapping("/avatar")
    public YxAjaxResult avatar(@RequestParam("avatarfile") MultipartFile file) throws Exception
    {
        if (!file.isEmpty())
        {
            YxLoginUser loginUser = getLoginUser();
            YxFileUploadUtils.assertAllowed(file, YxMimeTypeUtils.IMAGE_EXTENSION);
            YxFileService fileService = fileServiceProvider.getIfAvailable();
            if (fileService == null)
            {
                return error("文件上传未启用（yuanxian.minio.enabled=false）");
            }
            String avatar = fileService.upload(file, "avatar").getUrl();
            if (userService.updateUserAvatar(loginUser.getUsername(), avatar))
            {
                YxAjaxResult ajax = YxAjaxResult.success();
                ajax.put("imgUrl", avatar);
                // 更新缓存用户头像
                loginUser.getUser().setAvatar(avatar);
                tokenService.setLoginUser(loginUser);
                return ajax;
            }
        }
        return error("上传图片异常，请联系管理员");
    }
}
