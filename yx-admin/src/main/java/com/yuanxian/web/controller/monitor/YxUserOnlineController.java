package com.yuanxian.web.controller.monitor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.yuanxian.common.annotation.YxLog;
import com.yuanxian.common.constant.YxCacheConstants;
import com.yuanxian.common.core.controller.YxBaseController;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.core.domain.model.YxLoginUser;
import com.yuanxian.common.core.page.YxTableDataInfo;
import com.yuanxian.common.core.redis.YxRedisCache;
import com.yuanxian.common.enums.YxBusinessType;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.system.domain.YxUserOnline;
import com.yuanxian.system.service.IYxUserOnlineService;

/**
 * 在线用户监控
 * 
 * @author yuanxian
 */
@RestController
@RequestMapping("/monitor/online")
public class YxUserOnlineController extends YxBaseController
{
    @Autowired
    private IYxUserOnlineService userOnlineService;

    @Autowired
    private YxRedisCache redisCache;

    @PreAuthorize("@ss.hasPermi('monitor:online:list')")
    @GetMapping("/list")
    public YxTableDataInfo list(String ipaddr, String userName)
    {
        Collection<String> keys = redisCache.keys(YxCacheConstants.LOGIN_TOKEN_KEY + "*");
        List<YxUserOnline> userOnlineList = new ArrayList<YxUserOnline>();
        for (String key : keys)
        {
            YxLoginUser user = redisCache.getCacheObject(key);
            if (YxStringUtils.isNotEmpty(ipaddr) && YxStringUtils.isNotEmpty(userName))
            {
                if (YxStringUtils.equals(ipaddr, user.getIpaddr()) && YxStringUtils.equals(userName, user.getUsername()))
                {
                    userOnlineList.add(userOnlineService.selectOnlineByInfo(ipaddr, userName, user));
                }
            }
            else if (YxStringUtils.isNotEmpty(ipaddr))
            {
                if (YxStringUtils.equals(ipaddr, user.getIpaddr()))
                {
                    userOnlineList.add(userOnlineService.selectOnlineByIpaddr(ipaddr, user));
                }
            }
            else if (YxStringUtils.isNotEmpty(userName) && YxStringUtils.isNotNull(user.getUser()))
            {
                if (YxStringUtils.equals(userName, user.getUsername()))
                {
                    userOnlineList.add(userOnlineService.selectOnlineByUserName(userName, user));
                }
            }
            else
            {
                userOnlineList.add(userOnlineService.loginUserToUserOnline(user));
            }
        }
        Collections.reverse(userOnlineList);
        userOnlineList.removeAll(Collections.singleton(null));
        return getDataTable(userOnlineList);
    }

    /**
     * 强退用户
     */
    @PreAuthorize("@ss.hasPermi('monitor:online:forceLogout')")
    @YxLog(title = "在线用户", businessType = YxBusinessType.FORCE)
    @DeleteMapping("/{tokenId}")
    public YxAjaxResult forceLogout(@PathVariable String tokenId)
    {
        redisCache.deleteObject(YxCacheConstants.LOGIN_TOKEN_KEY + tokenId);
        return success();
    }
}
