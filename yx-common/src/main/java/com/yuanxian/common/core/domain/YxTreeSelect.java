package com.yuanxian.common.core.domain;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.yuanxian.common.core.domain.entity.YxDept;
import com.yuanxian.common.core.domain.entity.YxMenu;

/**
 * Treeselect树结构实体类
 * 
 * @author yuanxian
 */
public class YxTreeSelect implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 节点ID */
    private Long id;

    /** 节点名称 */
    private String label;

    /** 子节点 */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<YxTreeSelect> children;

    public YxTreeSelect()
    {

    }

    public YxTreeSelect(YxDept dept)
    {
        this.id = dept.getDeptId();
        this.label = dept.getDeptName();
        this.children = dept.getChildren().stream().map(YxTreeSelect::new).collect(Collectors.toList());
    }

    public YxTreeSelect(YxMenu menu)
    {
        this.id = menu.getMenuId();
        this.label = menu.getMenuName();
        this.children = menu.getChildren().stream().map(YxTreeSelect::new).collect(Collectors.toList());
    }

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getLabel()
    {
        return label;
    }

    public void setLabel(String label)
    {
        this.label = label;
    }

    public List<YxTreeSelect> getChildren()
    {
        return children;
    }

    public void setChildren(List<YxTreeSelect> children)
    {
        this.children = children;
    }
}
