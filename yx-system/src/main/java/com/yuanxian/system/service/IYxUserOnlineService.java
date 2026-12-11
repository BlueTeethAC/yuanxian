package com.yuanxian.system.service;

import com.yuanxian.common.core.domain.model.YxLoginUser;
import com.yuanxian.system.domain.YxUserOnline;

/**
 * 在线用户 服务层
 * 
 * @author yuanxian
 */
public interface IYxUserOnlineService
{
    /**
     * 通过登录地址查询信息
     * 
     * @param ipaddr 登录地址
     * @param user 用户信息
     * @return 在线用户信息
     */
    public YxUserOnline selectOnlineByIpaddr(String ipaddr, YxLoginUser user);

    /**
     * 通过用户名称查询信息
     * 
     * @param userName 用户名称
     * @param user 用户信息
     * @return 在线用户信息
     */
    public YxUserOnline selectOnlineByUserName(String userName, YxLoginUser user);

    /**
     * 通过登录地址/用户名称查询信息
     * 
     * @param ipaddr 登录地址
     * @param userName 用户名称
     * @param user 用户信息
     * @return 在线用户信息
     */
    public YxUserOnline selectOnlineByInfo(String ipaddr, String userName, YxLoginUser user);

    /**
     * 设置在线用户信息
     * 
     * @param user 用户信息
     * @return 在线用户
     */
    public YxUserOnline loginUserToUserOnline(YxLoginUser user);
}
