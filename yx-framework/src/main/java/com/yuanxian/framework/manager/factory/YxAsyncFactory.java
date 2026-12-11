package com.yuanxian.framework.manager.factory;

import java.util.TimerTask;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.yuanxian.common.constant.YxConstants;
import com.yuanxian.common.utils.YxLogUtils;
import com.yuanxian.common.utils.YxServletUtils;
import com.yuanxian.common.utils.ip.YxAddressUtils;
import com.yuanxian.common.utils.ip.YxIpUtils;
import com.yuanxian.common.utils.spring.YxSpringUtils;
import com.yuanxian.system.domain.YxLogininfor;
import com.yuanxian.system.domain.YxOperLog;
import com.yuanxian.system.service.IYxLogininforService;
import com.yuanxian.system.service.IYxOperLogService;

import eu.bitwalker.useragentutils.UserAgent;

/**
 * 异步工厂：产生登录日志与操作日志的写入任务
 *
 * @author yuanxian
 */
public class YxAsyncFactory
{
    private static final Logger sys_user_logger = LoggerFactory.getLogger("yx-user");

    /**
     * 记录登录信息
     *
     * @param username 用户名
     * @param status 状态
     * @param message 消息
     * @param args 列表
     * @return 任务task
     */
    public static TimerTask recordLogininfor(final String username, final String status, final String message,
            final Object... args)
    {
        final UserAgent userAgent = UserAgent.parseUserAgentString(YxServletUtils.getRequest().getHeader("User-Agent"));
        final String ip = YxIpUtils.getIpAddr(YxServletUtils.getRequest());
        return new TimerTask()
        {
            @Override
            public void run()
            {
                String address = YxAddressUtils.getRealAddressByIP(ip);
                StringBuilder s = new StringBuilder();
                s.append(YxLogUtils.getBlock(ip));
                s.append(address);
                s.append(YxLogUtils.getBlock(username));
                s.append(YxLogUtils.getBlock(status));
                s.append(YxLogUtils.getBlock(message));
                // 打印信息到日志
                sys_user_logger.info(s.toString(), args);
                // 获取客户端操作系统
                String os = userAgent.getOperatingSystem().getName();
                // 获取客户端浏览器
                String browser = userAgent.getBrowser().getName();
                // 封装对象
                YxLogininfor logininfor = new YxLogininfor();
                logininfor.setUserName(username);
                logininfor.setIpaddr(ip);
                logininfor.setLoginLocation(address);
                logininfor.setBrowser(browser);
                logininfor.setOs(os);
                logininfor.setMsg(message);
                // 日志状态
                if (YxConstants.LOGIN_SUCCESS.equals(status) || YxConstants.LOGOUT.equals(status))
                {
                    logininfor.setStatus(YxConstants.SUCCESS);
                }
                else if (YxConstants.LOGIN_FAIL.equals(status))
                {
                    logininfor.setStatus(YxConstants.FAIL);
                }
                // 插入数据
                YxSpringUtils.getBean(IYxLogininforService.class).insertLogininfor(logininfor);
            }
        };
    }

    /**
     * 记录操作日志
     *
     * @param operLog 操作日志信息
     * @return 任务task
     */
    public static TimerTask recordOper(final YxOperLog operLog)
    {
        return new TimerTask()
        {
            @Override
            public void run()
            {
                // 远程查询操作地点
                operLog.setOperLocation(YxAddressUtils.getRealAddressByIP(operLog.getOperIp()));
                YxSpringUtils.getBean(IYxOperLogService.class).insertOperlog(operLog);
            }
        };
    }
}
