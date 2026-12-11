package com.yuanxian.system.service.impl;

import java.util.Collection;
import java.util.List;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.yuanxian.common.annotation.YxDataSource;
import com.yuanxian.common.constant.YxCacheConstants;
import com.yuanxian.common.constant.YxUserConstants;
import com.yuanxian.common.core.redis.YxRedisCache;
import com.yuanxian.common.core.text.YxConvert;
import com.yuanxian.common.enums.YxDataSourceType;
import com.yuanxian.common.exception.YxServiceException;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.system.domain.YxConfig;
import com.yuanxian.system.mapper.YxConfigMapper;
import com.yuanxian.system.service.IYxConfigService;

/**
 * 参数配置 服务层实现
 * 
 * @author yuanxian
 */
@Service
public class YxConfigServiceImpl implements IYxConfigService
{
    @Autowired
    private YxConfigMapper configMapper;

    @Autowired
    private YxRedisCache redisCache;

    /**
     * 项目启动时，初始化参数到缓存
     */
    @PostConstruct
    public void init()
    {
        loadingConfigCache();
    }

    /**
     * 查询参数配置信息
     * 
     * @param configId 参数配置ID
     * @return 参数配置信息
     */
    @Override
    @YxDataSource(YxDataSourceType.MASTER)
    public YxConfig selectConfigById(Long configId)
    {
        YxConfig config = new YxConfig();
        config.setConfigId(configId);
        return configMapper.selectConfig(config);
    }

    /**
     * 根据键名查询参数配置信息
     * 
     * @param configKey 参数key
     * @return 参数键值
     */
    @Override
    public String selectConfigByKey(String configKey)
    {
        String configValue = YxConvert.toStr(redisCache.getCacheObject(getCacheKey(configKey)));
        if (YxStringUtils.isNotEmpty(configValue))
        {
            return configValue;
        }
        YxConfig config = new YxConfig();
        config.setConfigKey(configKey);
        YxConfig retConfig = configMapper.selectConfig(config);
        if (YxStringUtils.isNotNull(retConfig))
        {
            redisCache.setCacheObject(getCacheKey(configKey), retConfig.getConfigValue());
            return retConfig.getConfigValue();
        }
        return YxStringUtils.EMPTY;
    }

    /**
     * 获取验证码开关
     * 
     * @return true开启，false关闭
     */
    @Override
    public boolean selectCaptchaEnabled()
    {
        String captchaEnabled = selectConfigByKey("sys.account.captchaEnabled");
        if (YxStringUtils.isEmpty(captchaEnabled))
        {
            return true;
        }
        return YxConvert.toBool(captchaEnabled);
    }

    /**
     * 查询参数配置列表
     * 
     * @param config 参数配置信息
     * @return 参数配置集合
     */
    @Override
    public List<YxConfig> selectConfigList(YxConfig config)
    {
        return configMapper.selectConfigList(config);
    }

    /**
     * 新增参数配置
     * 
     * @param config 参数配置信息
     * @return 结果
     */
    @Override
    public int insertConfig(YxConfig config)
    {
        int row = configMapper.insertConfig(config);
        if (row > 0)
        {
            redisCache.setCacheObject(getCacheKey(config.getConfigKey()), config.getConfigValue());
        }
        return row;
    }

    /**
     * 修改参数配置
     * 
     * @param config 参数配置信息
     * @return 结果
     */
    @Override
    public int updateConfig(YxConfig config)
    {
        YxConfig temp = configMapper.selectConfigById(config.getConfigId());
        if (!YxStringUtils.equals(temp.getConfigKey(), config.getConfigKey()))
        {
            redisCache.deleteObject(getCacheKey(temp.getConfigKey()));
        }

        int row = configMapper.updateConfig(config);
        if (row > 0)
        {
            redisCache.setCacheObject(getCacheKey(config.getConfigKey()), config.getConfigValue());
        }
        return row;
    }

    /**
     * 批量删除参数信息
     * 
     * @param configIds 需要删除的参数ID
     */
    @Override
    public void deleteConfigByIds(Long[] configIds)
    {
        for (Long configId : configIds)
        {
            YxConfig config = selectConfigById(configId);
            if (YxStringUtils.equals(YxUserConstants.YES, config.getConfigType()))
            {
                throw new YxServiceException(String.format("内置参数【%1$s】不能删除 ", config.getConfigKey()));
            }
            configMapper.deleteConfigById(configId);
            redisCache.deleteObject(getCacheKey(config.getConfigKey()));
        }
    }

    /**
     * 加载参数缓存数据
     */
    @Override
    public void loadingConfigCache()
    {
        List<YxConfig> configsList = configMapper.selectConfigList(new YxConfig());
        for (YxConfig config : configsList)
        {
            redisCache.setCacheObject(getCacheKey(config.getConfigKey()), config.getConfigValue());
        }
    }

    /**
     * 清空参数缓存数据
     */
    @Override
    public void clearConfigCache()
    {
        Collection<String> keys = redisCache.keys(YxCacheConstants.SYS_CONFIG_KEY + "*");
        redisCache.deleteObject(keys);
    }

    /**
     * 重置参数缓存数据
     */
    @Override
    public void resetConfigCache()
    {
        clearConfigCache();
        loadingConfigCache();
    }

    /**
     * 校验参数键名是否唯一
     * 
     * @param config 参数配置信息
     * @return 结果
     */
    @Override
    public String checkConfigKeyUnique(YxConfig config)
    {
        Long configId = YxStringUtils.isNull(config.getConfigId()) ? -1L : config.getConfigId();
        YxConfig info = configMapper.checkConfigKeyUnique(config.getConfigKey());
        if (YxStringUtils.isNotNull(info) && info.getConfigId().longValue() != configId.longValue())
        {
            return YxUserConstants.NOT_UNIQUE;
        }
        return YxUserConstants.UNIQUE;
    }

    /**
     * 设置cache key
     * 
     * @param configKey 参数键
     * @return 缓存键key
     */
    private String getCacheKey(String configKey)
    {
        return YxCacheConstants.SYS_CONFIG_KEY + configKey;
    }
}
