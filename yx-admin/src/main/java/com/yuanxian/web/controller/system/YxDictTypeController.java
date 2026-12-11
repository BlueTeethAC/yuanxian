package com.yuanxian.web.controller.system;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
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
import com.yuanxian.common.annotation.YxLog;
import com.yuanxian.common.constant.YxUserConstants;
import com.yuanxian.common.core.controller.YxBaseController;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.core.domain.entity.YxDictType;
import com.yuanxian.common.core.page.YxTableDataInfo;
import com.yuanxian.common.enums.YxBusinessType;
import com.yuanxian.common.utils.poi.YxExcelUtil;
import com.yuanxian.system.service.IYxDictTypeService;

/**
 * 数据字典信息
 * 
 * @author yuanxian
 */
@RestController
@RequestMapping("/system/dict/type")
public class YxDictTypeController extends YxBaseController
{
    @Autowired
    private IYxDictTypeService dictTypeService;

    @PreAuthorize("@ss.hasPermi('system:dict:list')")
    @GetMapping("/list")
    public YxTableDataInfo list(YxDictType dictType)
    {
        startPage();
        List<YxDictType> list = dictTypeService.selectDictTypeList(dictType);
        return getDataTable(list);
    }

    @YxLog(title = "字典类型", businessType = YxBusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:dict:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, YxDictType dictType)
    {
        List<YxDictType> list = dictTypeService.selectDictTypeList(dictType);
        YxExcelUtil<YxDictType> util = new YxExcelUtil<YxDictType>(YxDictType.class);
        util.exportExcel(response, list, "字典类型");
    }

    /**
     * 查询字典类型详细
     */
    @PreAuthorize("@ss.hasPermi('system:dict:query')")
    @GetMapping(value = "/{dictId}")
    public YxAjaxResult getInfo(@PathVariable Long dictId)
    {
        return success(dictTypeService.selectDictTypeById(dictId));
    }

    /**
     * 新增字典类型
     */
    @PreAuthorize("@ss.hasPermi('system:dict:add')")
    @YxLog(title = "字典类型", businessType = YxBusinessType.INSERT)
    @PostMapping
    public YxAjaxResult add(@Validated @RequestBody YxDictType dict)
    {
        if (YxUserConstants.NOT_UNIQUE.equals(dictTypeService.checkDictTypeUnique(dict)))
        {
            return error("新增字典'" + dict.getDictName() + "'失败，字典类型已存在");
        }
        dict.setCreateBy(getUsername());
        return toAjax(dictTypeService.insertDictType(dict));
    }

    /**
     * 修改字典类型
     */
    @PreAuthorize("@ss.hasPermi('system:dict:edit')")
    @YxLog(title = "字典类型", businessType = YxBusinessType.UPDATE)
    @PutMapping
    public YxAjaxResult edit(@Validated @RequestBody YxDictType dict)
    {
        if (YxUserConstants.NOT_UNIQUE.equals(dictTypeService.checkDictTypeUnique(dict)))
        {
            return error("修改字典'" + dict.getDictName() + "'失败，字典类型已存在");
        }
        dict.setUpdateBy(getUsername());
        return toAjax(dictTypeService.updateDictType(dict));
    }

    /**
     * 删除字典类型
     */
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    @YxLog(title = "字典类型", businessType = YxBusinessType.DELETE)
    @DeleteMapping("/{dictIds}")
    public YxAjaxResult remove(@PathVariable Long[] dictIds)
    {
        dictTypeService.deleteDictTypeByIds(dictIds);
        return success();
    }

    /**
     * 刷新字典缓存
     */
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    @YxLog(title = "字典类型", businessType = YxBusinessType.CLEAN)
    @DeleteMapping("/refreshCache")
    public YxAjaxResult refreshCache()
    {
        dictTypeService.resetDictCache();
        return success();
    }

    /**
     * 获取字典选择框列表
     */
    @GetMapping("/optionselect")
    public YxAjaxResult optionselect()
    {
        List<YxDictType> dictTypes = dictTypeService.selectDictTypeAll();
        return success(dictTypes);
    }
}
