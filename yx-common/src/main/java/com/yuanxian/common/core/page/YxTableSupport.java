package com.yuanxian.common.core.page;

import com.yuanxian.common.core.text.YxConvert;
import com.yuanxian.common.utils.YxServletUtils;

/**
 * 表格数据处理
 * 
 * @author yuanxian
 */
public class YxTableSupport
{
    /**
     * 当前记录起始索引
     */
    public static final String PAGE_NUM = "pageNum";

    /**
     * 每页显示记录数
     */
    public static final String PAGE_SIZE = "pageSize";

    /**
     * 排序列
     */
    public static final String ORDER_BY_COLUMN = "orderByColumn";

    /**
     * 排序的方向 "desc" 或者 "asc".
     */
    public static final String IS_ASC = "isAsc";

    /**
     * 分页参数合理化
     */
    public static final String REASONABLE = "reasonable";

    /**
     * 封装分页对象
     */
    public static YxPageDomain getPageDomain()
    {
        YxPageDomain pageDomain = new YxPageDomain();
        pageDomain.setPageNum(YxConvert.toInt(YxServletUtils.getParameter(PAGE_NUM), 1));
        pageDomain.setPageSize(YxConvert.toInt(YxServletUtils.getParameter(PAGE_SIZE), 10));
        pageDomain.setOrderByColumn(YxServletUtils.getParameter(ORDER_BY_COLUMN));
        pageDomain.setIsAsc(YxServletUtils.getParameter(IS_ASC));
        pageDomain.setReasonable(YxServletUtils.getParameterToBool(REASONABLE));
        return pageDomain;
    }

    public static YxPageDomain buildPageRequest()
    {
        return getPageDomain();
    }
}
