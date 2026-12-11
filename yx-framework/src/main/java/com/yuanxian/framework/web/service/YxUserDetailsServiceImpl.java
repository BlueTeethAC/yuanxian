package com.yuanxian.framework.web.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.yuanxian.common.core.domain.entity.YxUser;
import com.yuanxian.common.core.domain.model.YxLoginUser;
import com.yuanxian.common.enums.YxUserStatus;
import com.yuanxian.common.exception.YxServiceException;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.system.service.IYxUserService;

/**
 * 用户登录DetailsService 实现：按用户名加载用户并校验状态、密码
 *
 * @author yuanxian
 */
@Service
public class YxUserDetailsServiceImpl implements UserDetailsService
{
    private static final Logger log = LoggerFactory.getLogger(YxUserDetailsServiceImpl.class);

    @Autowired
    private IYxUserService userService;

    @Autowired
    private YxPasswordService passwordService;

    @Autowired
    private YxMenuPermissionService menuPermissionService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {
        YxUser user = userService.selectUserByUserName(username);
        if (YxStringUtils.isNull(user))
        {
            log.info("登录用户：{} 不存在.", username);
            throw new YxServiceException("登录用户：" + username + " 不存在");
        }
        else if (YxUserStatus.DELETED.getCode().equals(user.getDelFlag()))
        {
            log.info("登录用户：{} 已被删除.", username);
            throw new YxServiceException("对不起，您的账号：" + username + " 已被删除");
        }
        else if (YxUserStatus.DISABLE.getCode().equals(user.getStatus()))
        {
            log.info("登录用户：{} 已被停用.", username);
            throw new YxServiceException("对不起，您的账号：" + username + " 已停用");
        }
        passwordService.validate(user);
        return createLoginUser(user);
    }

    public UserDetails createLoginUser(YxUser user)
    {
        return new YxLoginUser(user.getUserId(), user.getDeptId(), user, menuPermissionService.getMenuPermission(user));
    }
}
