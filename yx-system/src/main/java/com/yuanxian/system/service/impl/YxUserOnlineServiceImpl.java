package com.yuanxian.system.service.impl;

import org.springframework.stereotype.Service;
import com.yuanxian.common.core.domain.model.YxLoginUser;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.system.domain.YxUserOnline;
import com.yuanxian.system.service.IYxUserOnlineService;

/**
 * 在线用户 服务层处理
 * 
 * @author yuanxian
 */
@Service
public class YxUserOnlineServiceImpl implements IYxUserOnlineService
{
    /**
     * 通过登录地址查询信息
     * 
     * @param ipaddr 登录地址
     * @param user 用户信息
     * @return 在线用户信息
     */
    @Override
    public YxUserOnline selectOnlineByIpaddr(String ipaddr, YxLoginUser user)
    {
        if (YxStringUtils.equals(ipaddr, user.getIpaddr()))
        {
            return loginUserToUserOnline(user);
        }
        return null;
    }

    /**
     * 通过用户名称查询信息
     * 
     * @param userName 用户名称
     * @param user 用户信息
     * @return 在线用户信息
     */
    @Override
    public YxUserOnline selectOnlineByUserName(String userName, YxLoginUser user)
    {
        if (YxStringUtils.equals(userName, user.getUsername()))
        {
            return loginUserToUserOnline(user);
        }
        return null;
    }

    /**
     * 通过登录地址/用户名称查询信息
     * 
     * @param ipaddr 登录地址
     * @param userName 用户名称
     * @param user 用户信息
     * @return 在线用户信息
     */
    @Override
    public YxUserOnline selectOnlineByInfo(String ipaddr, String userName, YxLoginUser user)
    {
        if (YxStringUtils.equals(ipaddr, user.getIpaddr()) && YxStringUtils.equals(userName, user.getUsername()))
        {
            return loginUserToUserOnline(user);
        }
        return null;
    }

    /**
     * 设置在线用户信息
     * 
     * @param user 用户信息
     * @return 在线用户
     */
    @Override
    public YxUserOnline loginUserToUserOnline(YxLoginUser user)
    {
        if (YxStringUtils.isNull(user) || YxStringUtils.isNull(user.getUser()))
        {
            return null;
        }
        YxUserOnline sysUserOnline = new YxUserOnline();
        sysUserOnline.setTokenId(user.getToken());
        sysUserOnline.setUserName(user.getUsername());
        sysUserOnline.setIpaddr(user.getIpaddr());
        sysUserOnline.setLoginLocation(user.getLoginLocation());
        sysUserOnline.setBrowser(user.getBrowser());
        sysUserOnline.setOs(user.getOs());
        sysUserOnline.setLoginTime(user.getLoginTime());
        if (YxStringUtils.isNotNull(user.getUser().getDept()))
        {
            sysUserOnline.setDeptName(user.getUser().getDept().getDeptName());
        }
        return sysUserOnline;
    }
}
