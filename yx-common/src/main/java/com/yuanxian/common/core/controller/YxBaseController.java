package com.yuanxian.common.core.controller;

import java.beans.PropertyEditorSupport;
import java.util.Date;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yuanxian.common.constant.YxHttpStatus;
import com.yuanxian.common.core.domain.YxAjaxResult;
import com.yuanxian.common.core.domain.model.YxLoginUser;
import com.yuanxian.common.core.page.YxPageDomain;
import com.yuanxian.common.core.page.YxTableDataInfo;
import com.yuanxian.common.core.page.YxTableSupport;
import com.yuanxian.common.utils.YxDateUtils;
import com.yuanxian.common.utils.YxPageUtils;
import com.yuanxian.common.utils.YxSecurityUtils;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.common.utils.sql.YxSqlUtil;

/**
 * web层通用数据处理
 * 
 * @author yuanxian
 */
public class YxBaseController
{
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 将前台传递过来的日期格式的字符串，自动转化为Date类型
     */
    @InitBinder
    public void initBinder(WebDataBinder binder)
    {
        // Date 类型转换
        binder.registerCustomEditor(Date.class, new PropertyEditorSupport()
        {
            @Override
            public void setAsText(String text)
            {
                setValue(YxDateUtils.parseDate(text));
            }
        });
    }

    /**
     * 设置请求分页数据
     */
    protected void startPage()
    {
        YxPageUtils.startPage();
    }

    /**
     * 设置请求排序数据
     */
    protected void startOrderBy()
    {
        YxPageDomain pageDomain = YxTableSupport.buildPageRequest();
        if (YxStringUtils.isNotEmpty(pageDomain.getOrderBy()))
        {
            String orderBy = YxSqlUtil.escapeOrderBySql(pageDomain.getOrderBy());
            PageHelper.orderBy(orderBy);
        }
    }

    /**
     * 清理分页的线程变量
     */
    protected void clearPage()
    {
        YxPageUtils.clearPage();
    }

    /**
     * 响应请求分页数据
     */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    protected YxTableDataInfo getDataTable(List<?> list)
    {
        YxTableDataInfo rspData = new YxTableDataInfo();
        rspData.setCode(YxHttpStatus.SUCCESS);
        rspData.setMsg("查询成功");
        rspData.setRows(list);
        rspData.setTotal(new PageInfo(list).getTotal());
        return rspData;
    }

    /**
     * 返回成功
     */
    public YxAjaxResult success()
    {
        return YxAjaxResult.success();
    }

    /**
     * 返回失败消息
     */
    public YxAjaxResult error()
    {
        return YxAjaxResult.error();
    }

    /**
     * 返回成功消息
     */
    public YxAjaxResult success(String message)
    {
        return YxAjaxResult.success(message);
    }
    
    /**
     * 返回成功消息
     */
    public YxAjaxResult success(Object data)
    {
        return YxAjaxResult.success(data);
    }

    /**
     * 返回失败消息
     */
    public YxAjaxResult error(String message)
    {
        return YxAjaxResult.error(message);
    }

    /**
     * 返回警告消息
     */
    public YxAjaxResult warn(String message)
    {
        return YxAjaxResult.warn(message);
    }

    /**
     * 响应返回结果
     * 
     * @param rows 影响行数
     * @return 操作结果
     */
    protected YxAjaxResult toAjax(int rows)
    {
        return rows > 0 ? YxAjaxResult.success() : YxAjaxResult.error();
    }

    /**
     * 响应返回结果
     * 
     * @param result 结果
     * @return 操作结果
     */
    protected YxAjaxResult toAjax(boolean result)
    {
        return result ? success() : error();
    }

    /**
     * 页面跳转
     */
    public String redirect(String url)
    {
        return YxStringUtils.format("redirect:{}", url);
    }

    /**
     * 获取用户缓存信息
     */
    public YxLoginUser getLoginUser()
    {
        return YxSecurityUtils.getLoginUser();
    }

    /**
     * 获取登录用户id
     */
    public Long getUserId()
    {
        return getLoginUser().getUserId();
    }

    /**
     * 获取登录部门id
     */
    public Long getDeptId()
    {
        return getLoginUser().getDeptId();
    }

    /**
     * 获取登录用户名
     */
    public String getUsername()
    {
        return getLoginUser().getUsername();
    }
}
