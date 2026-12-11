package com.yuanxian.system.service.impl;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.yuanxian.common.constant.YxUserConstants;
import com.yuanxian.common.core.domain.entity.YxDictData;
import com.yuanxian.common.core.domain.entity.YxDictType;
import com.yuanxian.common.exception.YxServiceException;
import com.yuanxian.common.utils.YxDictUtils;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.system.mapper.YxDictDataMapper;
import com.yuanxian.system.mapper.YxDictTypeMapper;
import com.yuanxian.system.service.IYxDictTypeService;

/**
 * 字典 业务层处理
 * 
 * @author yuanxian
 */
@Service
public class YxDictTypeServiceImpl implements IYxDictTypeService
{
    @Autowired
    private YxDictTypeMapper dictTypeMapper;

    @Autowired
    private YxDictDataMapper dictDataMapper;

    /**
     * 项目启动时，初始化字典到缓存
     */
    @PostConstruct
    public void init()
    {
        loadingDictCache();
    }

    /**
     * 根据条件分页查询字典类型
     * 
     * @param dictType 字典类型信息
     * @return 字典类型集合信息
     */
    @Override
    public List<YxDictType> selectDictTypeList(YxDictType dictType)
    {
        return dictTypeMapper.selectDictTypeList(dictType);
    }

    /**
     * 根据所有字典类型
     * 
     * @return 字典类型集合信息
     */
    @Override
    public List<YxDictType> selectDictTypeAll()
    {
        return dictTypeMapper.selectDictTypeAll();
    }

    /**
     * 根据字典类型查询字典数据
     * 
     * @param dictType 字典类型
     * @return 字典数据集合信息
     */
    @Override
    public List<YxDictData> selectDictDataByType(String dictType)
    {
        List<YxDictData> dictDatas = YxDictUtils.getDictCache(dictType);
        if (YxStringUtils.isNotEmpty(dictDatas))
        {
            return dictDatas;
        }
        dictDatas = dictDataMapper.selectDictDataByType(dictType);
        if (YxStringUtils.isNotEmpty(dictDatas))
        {
            YxDictUtils.setDictCache(dictType, dictDatas);
            return dictDatas;
        }
        return null;
    }

    /**
     * 根据字典类型ID查询信息
     * 
     * @param dictId 字典类型ID
     * @return 字典类型
     */
    @Override
    public YxDictType selectDictTypeById(Long dictId)
    {
        return dictTypeMapper.selectDictTypeById(dictId);
    }

    /**
     * 根据字典类型查询信息
     * 
     * @param dictType 字典类型
     * @return 字典类型
     */
    @Override
    public YxDictType selectDictTypeByType(String dictType)
    {
        return dictTypeMapper.selectDictTypeByType(dictType);
    }

    /**
     * 批量删除字典类型信息
     * 
     * @param dictIds 需要删除的字典ID
     */
    @Override
    public void deleteDictTypeByIds(Long[] dictIds)
    {
        for (Long dictId : dictIds)
        {
            YxDictType dictType = selectDictTypeById(dictId);
            if (dictDataMapper.countDictDataByType(dictType.getDictType()) > 0)
            {
                throw new YxServiceException(String.format("%1$s已分配,不能删除", dictType.getDictName()));
            }
            dictTypeMapper.deleteDictTypeById(dictId);
            YxDictUtils.removeDictCache(dictType.getDictType());
        }
    }

    /**
     * 加载字典缓存数据
     */
    @Override
    public void loadingDictCache()
    {
        YxDictData dictData = new YxDictData();
        dictData.setStatus("0");
        Map<String, List<YxDictData>> dictDataMap = dictDataMapper.selectDictDataList(dictData).stream().collect(Collectors.groupingBy(YxDictData::getDictType));
        for (Map.Entry<String, List<YxDictData>> entry : dictDataMap.entrySet())
        {
            YxDictUtils.setDictCache(entry.getKey(), entry.getValue().stream().sorted(Comparator.comparing(YxDictData::getDictSort)).collect(Collectors.toList()));
        }
    }

    /**
     * 清空字典缓存数据
     */
    @Override
    public void clearDictCache()
    {
        YxDictUtils.clearDictCache();
    }

    /**
     * 重置字典缓存数据
     */
    @Override
    public void resetDictCache()
    {
        clearDictCache();
        loadingDictCache();
    }

    /**
     * 新增保存字典类型信息
     * 
     * @param dict 字典类型信息
     * @return 结果
     */
    @Override
    public int insertDictType(YxDictType dict)
    {
        int row = dictTypeMapper.insertDictType(dict);
        if (row > 0)
        {
            YxDictUtils.setDictCache(dict.getDictType(), null);
        }
        return row;
    }

    /**
     * 修改保存字典类型信息
     * 
     * @param dict 字典类型信息
     * @return 结果
     */
    @Override
    @Transactional
    public int updateDictType(YxDictType dict)
    {
        YxDictType oldDict = dictTypeMapper.selectDictTypeById(dict.getDictId());
        dictDataMapper.updateDictDataType(oldDict.getDictType(), dict.getDictType());
        int row = dictTypeMapper.updateDictType(dict);
        if (row > 0)
        {
            List<YxDictData> dictDatas = dictDataMapper.selectDictDataByType(dict.getDictType());
            YxDictUtils.setDictCache(dict.getDictType(), dictDatas);
        }
        return row;
    }

    /**
     * 校验字典类型称是否唯一
     * 
     * @param dict 字典类型
     * @return 结果
     */
    @Override
    public String checkDictTypeUnique(YxDictType dict)
    {
        Long dictId = YxStringUtils.isNull(dict.getDictId()) ? -1L : dict.getDictId();
        YxDictType dictType = dictTypeMapper.checkDictTypeUnique(dict.getDictType());
        if (YxStringUtils.isNotNull(dictType) && dictType.getDictId().longValue() != dictId.longValue())
        {
            return YxUserConstants.NOT_UNIQUE;
        }
        return YxUserConstants.UNIQUE;
    }
}
