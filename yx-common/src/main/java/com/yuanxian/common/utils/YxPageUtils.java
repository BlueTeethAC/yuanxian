package com.yuanxian.common.utils;

import com.github.pagehelper.PageHelper;
import com.yuanxian.common.core.page.YxPageDomain;
import com.yuanxian.common.core.page.YxTableSupport;
import com.yuanxian.common.utils.sql.YxSqlUtil;

/**
 * 分页工具类
 * 
 * @author yuanxian
 */
public class YxPageUtils extends PageHelper
{
    /**
     * 设置请求分页数据
     */
    public static void startPage()
    {
        YxPageDomain pageDomain = YxTableSupport.buildPageRequest();
        Integer pageNum = pageDomain.getPageNum();
        Integer pageSize = pageDomain.getPageSize();
        String orderBy = YxSqlUtil.escapeOrderBySql(pageDomain.getOrderBy());
        Boolean reasonable = pageDomain.getReasonable();
        PageHelper.startPage(pageNum, pageSize, orderBy).setReasonable(reasonable);
    }

    /**
     * 清理分页的线程变量
     */
    public static void clearPage()
    {
        PageHelper.clearPage();
    }
}
