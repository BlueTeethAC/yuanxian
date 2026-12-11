package com.yuanxian.web.controller.monitor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.yuanxian.common.constant.YxCacheConstants;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.system.domain.YxCache;

/**
 * 缓存监控
 * 
 * @author yuanxian
 */
@RestController
@RequestMapping("/monitor/cache")
public class YxCacheController
{
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private final static List<YxCache> caches = new ArrayList<YxCache>();
    {
        caches.add(new YxCache(YxCacheConstants.LOGIN_TOKEN_KEY, "用户信息"));
        caches.add(new YxCache(YxCacheConstants.SYS_CONFIG_KEY, "配置信息"));
        caches.add(new YxCache(YxCacheConstants.SYS_DICT_KEY, "数据字典"));
        caches.add(new YxCache(YxCacheConstants.CAPTCHA_CODE_KEY, "验证码"));
        caches.add(new YxCache(YxCacheConstants.REPEAT_SUBMIT_KEY, "防重提交"));
        caches.add(new YxCache(YxCacheConstants.RATE_LIMIT_KEY, "限流处理"));
        caches.add(new YxCache(YxCacheConstants.PWD_ERR_CNT_KEY, "密码错误次数"));
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @GetMapping()
    public YxAjaxResult getInfo() throws Exception
    {
        Properties info = (Properties) redisTemplate.execute((RedisCallback<Object>) connection -> connection.info());
        Properties commandStats = (Properties) redisTemplate.execute((RedisCallback<Object>) connection -> connection.info("commandstats"));
        Object dbSize = redisTemplate.execute((RedisCallback<Object>) connection -> connection.dbSize());

        Map<String, Object> result = new HashMap<>(3);
        result.put("info", info);
        result.put("dbSize", dbSize);

        List<Map<String, String>> pieList = new ArrayList<>();
        commandStats.stringPropertyNames().forEach(key -> {
            Map<String, String> data = new HashMap<>(2);
            String property = commandStats.getProperty(key);
            data.put("name", YxStringUtils.removeStart(key, "cmdstat_"));
            data.put("value", YxStringUtils.substringBetween(property, "calls=", ",usec"));
            pieList.add(data);
        });
        result.put("commandStats", pieList);
        return YxAjaxResult.success(result);
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @GetMapping("/getNames")
    public YxAjaxResult cache()
    {
        return YxAjaxResult.success(caches);
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @GetMapping("/getKeys/{cacheName}")
    public YxAjaxResult getCacheKeys(@PathVariable String cacheName)
    {
        Set<String> cacheKeys = redisTemplate.keys(cacheName + "*");
        return YxAjaxResult.success(cacheKeys);
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @GetMapping("/getValue/{cacheName}/{cacheKey}")
    public YxAjaxResult getCacheValue(@PathVariable String cacheName, @PathVariable String cacheKey)
    {
        String cacheValue = redisTemplate.opsForValue().get(cacheKey);
        YxCache sysCache = new YxCache(cacheName, cacheKey, cacheValue);
        return YxAjaxResult.success(sysCache);
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @DeleteMapping("/clearCacheName/{cacheName}")
    public YxAjaxResult clearCacheName(@PathVariable String cacheName)
    {
        Collection<String> cacheKeys = redisTemplate.keys(cacheName + "*");
        redisTemplate.delete(cacheKeys);
        return YxAjaxResult.success();
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @DeleteMapping("/clearCacheKey/{cacheKey}")
    public YxAjaxResult clearCacheKey(@PathVariable String cacheKey)
    {
        redisTemplate.delete(cacheKey);
        return YxAjaxResult.success();
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    @DeleteMapping("/clearCacheAll")
    public YxAjaxResult clearCacheAll()
    {
        Collection<String> cacheKeys = redisTemplate.keys("*");
        redisTemplate.delete(cacheKeys);
        return YxAjaxResult.success();
    }
}
