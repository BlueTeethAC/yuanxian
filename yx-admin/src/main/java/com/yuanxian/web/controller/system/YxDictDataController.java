package com.yuanxian.web.controller.system;

import java.util.ArrayList;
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
import com.yuanxian.common.core.controller.YxBaseController;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.core.domain.entity.YxDictData;
import com.yuanxian.common.core.page.YxTableDataInfo;
import com.yuanxian.common.enums.YxBusinessType;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.common.utils.poi.YxExcelUtil;
import com.yuanxian.system.service.IYxDictDataService;
import com.yuanxian.system.service.IYxDictTypeService;

/**
 * 数据字典信息
 * 
 * @author yuanxian
 */
@RestController
@RequestMapping("/system/dict/data")
public class YxDictDataController extends YxBaseController
{
    @Autowired
    private IYxDictDataService dictDataService;

    @Autowired
    private IYxDictTypeService dictTypeService;

    @PreAuthorize("@ss.hasPermi('system:dict:list')")
    @GetMapping("/list")
    public YxTableDataInfo list(YxDictData dictData)
    {
        startPage();
        List<YxDictData> list = dictDataService.selectDictDataList(dictData);
        return getDataTable(list);
    }

    @YxLog(title = "字典数据", businessType = YxBusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('system:dict:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, YxDictData dictData)
    {
        List<YxDictData> list = dictDataService.selectDictDataList(dictData);
        YxExcelUtil<YxDictData> util = new YxExcelUtil<YxDictData>(YxDictData.class);
        util.exportExcel(response, list, "字典数据");
    }

    /**
     * 查询字典数据详细
     */
    @PreAuthorize("@ss.hasPermi('system:dict:query')")
    @GetMapping(value = "/{dictCode}")
    public YxAjaxResult getInfo(@PathVariable Long dictCode)
    {
        return success(dictDataService.selectDictDataById(dictCode));
    }

    /**
     * 根据字典类型查询字典数据信息
     */
    @GetMapping(value = "/type/{dictType}")
    public YxAjaxResult dictType(@PathVariable String dictType)
    {
        List<YxDictData> data = dictTypeService.selectDictDataByType(dictType);
        if (YxStringUtils.isNull(data))
        {
            data = new ArrayList<YxDictData>();
        }
        return success(data);
    }

    /**
     * 新增字典类型
     */
    @PreAuthorize("@ss.hasPermi('system:dict:add')")
    @YxLog(title = "字典数据", businessType = YxBusinessType.INSERT)
    @PostMapping
    public YxAjaxResult add(@Validated @RequestBody YxDictData dict)
    {
        dict.setCreateBy(getUsername());
        return toAjax(dictDataService.insertDictData(dict));
    }

    /**
     * 修改保存字典类型
     */
    @PreAuthorize("@ss.hasPermi('system:dict:edit')")
    @YxLog(title = "字典数据", businessType = YxBusinessType.UPDATE)
    @PutMapping
    public YxAjaxResult edit(@Validated @RequestBody YxDictData dict)
    {
        dict.setUpdateBy(getUsername());
        return toAjax(dictDataService.updateDictData(dict));
    }

    /**
     * 删除字典类型
     */
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    @YxLog(title = "字典类型", businessType = YxBusinessType.DELETE)
    @DeleteMapping("/{dictCodes}")
    public YxAjaxResult remove(@PathVariable Long[] dictCodes)
    {
        dictDataService.deleteDictDataByIds(dictCodes);
        return success();
    }
}
