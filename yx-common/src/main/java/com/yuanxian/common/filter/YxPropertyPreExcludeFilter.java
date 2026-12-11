package com.yuanxian.common.filter;

import com.alibaba.fastjson2.filter.SimplePropertyPreFilter;

/**
 * 排除JSON敏感属性
 * 
 * @author yuanxian
 */
public class YxPropertyPreExcludeFilter extends SimplePropertyPreFilter
{
    public YxPropertyPreExcludeFilter()
    {
    }

    public YxPropertyPreExcludeFilter addExcludes(String... filters)
    {
        for (int i = 0; i < filters.length; i++)
        {
            this.getExcludes().add(filters[i]);
        }
        return this;
    }
}
