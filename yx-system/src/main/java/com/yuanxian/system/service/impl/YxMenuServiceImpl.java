package com.yuanxian.system.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.yuanxian.common.constant.YxConstants;
import com.yuanxian.common.constant.YxUserConstants;
import com.yuanxian.common.core.domain.YxTreeSelect;
import com.yuanxian.common.core.domain.entity.YxMenu;
import com.yuanxian.common.core.domain.entity.YxRole;
import com.yuanxian.common.core.domain.entity.YxUser;
import com.yuanxian.common.utils.YxSecurityUtils;
import com.yuanxian.common.utils.YxStringUtils;
import com.yuanxian.system.domain.vo.YxMetaVo;
import com.yuanxian.system.domain.vo.YxRouterVo;
import com.yuanxian.system.mapper.YxMenuMapper;
import com.yuanxian.system.mapper.YxRoleMapper;
import com.yuanxian.system.mapper.YxRoleMenuMapper;
import com.yuanxian.system.service.IYxMenuService;

/**
 * 菜单 业务层处理
 * 
 * @author yuanxian
 */
@Service
public class YxMenuServiceImpl implements IYxMenuService
{
    public static final String PREMISSION_STRING = "perms[\"{0}\"]";

    @Autowired
    private YxMenuMapper menuMapper;

    @Autowired
    private YxRoleMapper roleMapper;

    @Autowired
    private YxRoleMenuMapper roleMenuMapper;

    /**
     * 根据用户查询系统菜单列表
     * 
     * @param userId 用户ID
     * @return 菜单列表
     */
    @Override
    public List<YxMenu> selectMenuList(Long userId)
    {
        return selectMenuList(new YxMenu(), userId);
    }

    /**
     * 查询系统菜单列表
     * 
     * @param menu 菜单信息
     * @return 菜单列表
     */
    @Override
    public List<YxMenu> selectMenuList(YxMenu menu, Long userId)
    {
        List<YxMenu> menuList = null;
        // 管理员显示所有菜单信息
        if (YxUser.isAdmin(userId))
        {
            menuList = menuMapper.selectMenuList(menu);
        }
        else
        {
            menu.getParams().put("userId", userId);
            menuList = menuMapper.selectMenuListByUserId(menu);
        }
        return menuList;
    }

    /**
     * 根据用户ID查询权限
     * 
     * @param userId 用户ID
     * @return 权限列表
     */
    @Override
    public Set<String> selectMenuPermsByUserId(Long userId)
    {
        List<String> perms = menuMapper.selectMenuPermsByUserId(userId);
        Set<String> permsSet = new HashSet<>();
        for (String perm : perms)
        {
            if (YxStringUtils.isNotEmpty(perm))
            {
                permsSet.addAll(Arrays.asList(perm.trim().split(",")));
            }
        }
        return permsSet;
    }

    /**
     * 根据角色ID查询权限
     * 
     * @param roleId 角色ID
     * @return 权限列表
     */
    @Override
    public Set<String> selectMenuPermsByRoleId(Long roleId)
    {
        List<String> perms = menuMapper.selectMenuPermsByRoleId(roleId);
        Set<String> permsSet = new HashSet<>();
        for (String perm : perms)
        {
            if (YxStringUtils.isNotEmpty(perm))
            {
                permsSet.addAll(Arrays.asList(perm.trim().split(",")));
            }
        }
        return permsSet;
    }

    /**
     * 根据用户ID查询菜单
     * 
     * @param userId 用户名称
     * @return 菜单列表
     */
    @Override
    public List<YxMenu> selectMenuTreeByUserId(Long userId)
    {
        List<YxMenu> menus = null;
        if (YxSecurityUtils.isAdmin(userId))
        {
            menus = menuMapper.selectMenuTreeAll();
        }
        else
        {
            menus = menuMapper.selectMenuTreeByUserId(userId);
        }
        return getChildPerms(menus, 0);
    }

    /**
     * 根据角色ID查询菜单树信息
     * 
     * @param roleId 角色ID
     * @return 选中菜单列表
     */
    @Override
    public List<Long> selectMenuListByRoleId(Long roleId)
    {
        YxRole role = roleMapper.selectRoleById(roleId);
        return menuMapper.selectMenuListByRoleId(roleId, role.isMenuCheckStrictly());
    }

    /**
     * 构建前端路由所需要的菜单
     * 
     * @param menus 菜单列表
     * @return 路由列表
     */
    @Override
    public List<YxRouterVo> buildMenus(List<YxMenu> menus)
    {
        List<YxRouterVo> routers = new LinkedList<YxRouterVo>();
        for (YxMenu menu : menus)
        {
            YxRouterVo router = new YxRouterVo();
            router.setHidden("1".equals(menu.getVisible()));
            router.setName(getRouteName(menu));
            router.setPath(getRouterPath(menu));
            router.setComponent(getComponent(menu));
            router.setQuery(menu.getQuery());
            router.setMeta(new YxMetaVo(menu.getMenuName(), menu.getIcon(), YxStringUtils.equals("1", menu.getIsCache()), menu.getPath()));
            List<YxMenu> cMenus = menu.getChildren();
            if (!cMenus.isEmpty() && cMenus.size() > 0 && YxUserConstants.TYPE_DIR.equals(menu.getMenuType()))
            {
                router.setAlwaysShow(true);
                router.setRedirect("noRedirect");
                router.setChildren(buildMenus(cMenus));
            }
            else if (isMenuFrame(menu))
            {
                router.setMeta(null);
                List<YxRouterVo> childrenList = new ArrayList<YxRouterVo>();
                YxRouterVo children = new YxRouterVo();
                children.setPath(menu.getPath());
                children.setComponent(menu.getComponent());
                children.setName(YxStringUtils.capitalize(menu.getPath()));
                children.setMeta(new YxMetaVo(menu.getMenuName(), menu.getIcon(), YxStringUtils.equals("1", menu.getIsCache()), menu.getPath()));
                children.setQuery(menu.getQuery());
                childrenList.add(children);
                router.setChildren(childrenList);
            }
            else if (menu.getParentId().intValue() == 0 && isInnerLink(menu))
            {
                router.setMeta(new YxMetaVo(menu.getMenuName(), menu.getIcon()));
                router.setPath("/");
                List<YxRouterVo> childrenList = new ArrayList<YxRouterVo>();
                YxRouterVo children = new YxRouterVo();
                String routerPath = innerLinkReplaceEach(menu.getPath());
                children.setPath(routerPath);
                children.setComponent(YxUserConstants.INNER_LINK);
                children.setName(YxStringUtils.capitalize(routerPath));
                children.setMeta(new YxMetaVo(menu.getMenuName(), menu.getIcon(), menu.getPath()));
                childrenList.add(children);
                router.setChildren(childrenList);
            }
            routers.add(router);
        }
        return routers;
    }

    /**
     * 构建前端所需要树结构
     * 
     * @param menus 菜单列表
     * @return 树结构列表
     */
    @Override
    public List<YxMenu> buildMenuTree(List<YxMenu> menus)
    {
        List<YxMenu> returnList = new ArrayList<YxMenu>();
        List<Long> tempList = menus.stream().map(YxMenu::getMenuId).collect(Collectors.toList());
        for (Iterator<YxMenu> iterator = menus.iterator(); iterator.hasNext();)
        {
            YxMenu menu = (YxMenu) iterator.next();
            // 如果是顶级节点, 遍历该父节点的所有子节点
            if (!tempList.contains(menu.getParentId()))
            {
                recursionFn(menus, menu);
                returnList.add(menu);
            }
        }
        if (returnList.isEmpty())
        {
            returnList = menus;
        }
        return returnList;
    }

    /**
     * 构建前端所需要下拉树结构
     * 
     * @param menus 菜单列表
     * @return 下拉树结构列表
     */
    @Override
    public List<YxTreeSelect> buildMenuTreeSelect(List<YxMenu> menus)
    {
        List<YxMenu> menuTrees = buildMenuTree(menus);
        return menuTrees.stream().map(YxTreeSelect::new).collect(Collectors.toList());
    }

    /**
     * 根据菜单ID查询信息
     * 
     * @param menuId 菜单ID
     * @return 菜单信息
     */
    @Override
    public YxMenu selectMenuById(Long menuId)
    {
        return menuMapper.selectMenuById(menuId);
    }

    /**
     * 是否存在菜单子节点
     * 
     * @param menuId 菜单ID
     * @return 结果
     */
    @Override
    public boolean hasChildByMenuId(Long menuId)
    {
        int result = menuMapper.hasChildByMenuId(menuId);
        return result > 0;
    }

    /**
     * 查询菜单使用数量
     * 
     * @param menuId 菜单ID
     * @return 结果
     */
    @Override
    public boolean checkMenuExistRole(Long menuId)
    {
        int result = roleMenuMapper.checkMenuExistRole(menuId);
        return result > 0;
    }

    /**
     * 新增保存菜单信息
     * 
     * @param menu 菜单信息
     * @return 结果
     */
    @Override
    public int insertMenu(YxMenu menu)
    {
        return menuMapper.insertMenu(menu);
    }

    /**
     * 修改保存菜单信息
     * 
     * @param menu 菜单信息
     * @return 结果
     */
    @Override
    public int updateMenu(YxMenu menu)
    {
        return menuMapper.updateMenu(menu);
    }

    /**
     * 删除菜单管理信息
     * 
     * @param menuId 菜单ID
     * @return 结果
     */
    @Override
    public int deleteMenuById(Long menuId)
    {
        return menuMapper.deleteMenuById(menuId);
    }

    /**
     * 校验菜单名称是否唯一
     * 
     * @param menu 菜单信息
     * @return 结果
     */
    @Override
    public String checkMenuNameUnique(YxMenu menu)
    {
        Long menuId = YxStringUtils.isNull(menu.getMenuId()) ? -1L : menu.getMenuId();
        YxMenu info = menuMapper.checkMenuNameUnique(menu.getMenuName(), menu.getParentId());
        if (YxStringUtils.isNotNull(info) && info.getMenuId().longValue() != menuId.longValue())
        {
            return YxUserConstants.NOT_UNIQUE;
        }
        return YxUserConstants.UNIQUE;
    }

    /**
     * 获取路由名称
     * 
     * @param menu 菜单信息
     * @return 路由名称
     */
    public String getRouteName(YxMenu menu)
    {
        String routerName = YxStringUtils.capitalize(menu.getPath());
        // 非外链并且是一级目录（类型为目录）
        if (isMenuFrame(menu))
        {
            routerName = YxStringUtils.EMPTY;
        }
        return routerName;
    }

    /**
     * 获取路由地址
     * 
     * @param menu 菜单信息
     * @return 路由地址
     */
    public String getRouterPath(YxMenu menu)
    {
        String routerPath = menu.getPath();
        // 内链打开外网方式
        if (menu.getParentId().intValue() != 0 && isInnerLink(menu))
        {
            routerPath = innerLinkReplaceEach(routerPath);
        }
        // 非外链并且是一级目录（类型为目录）
        if (0 == menu.getParentId().intValue() && YxUserConstants.TYPE_DIR.equals(menu.getMenuType())
                && YxUserConstants.NO_FRAME.equals(menu.getIsFrame()))
        {
            routerPath = "/" + menu.getPath();
        }
        // 非外链并且是一级目录（类型为菜单）
        else if (isMenuFrame(menu))
        {
            routerPath = "/";
        }
        return routerPath;
    }

    /**
     * 获取组件信息
     * 
     * @param menu 菜单信息
     * @return 组件信息
     */
    public String getComponent(YxMenu menu)
    {
        String component = YxUserConstants.LAYOUT;
        if (YxStringUtils.isNotEmpty(menu.getComponent()) && !isMenuFrame(menu))
        {
            component = menu.getComponent();
        }
        else if (YxStringUtils.isEmpty(menu.getComponent()) && menu.getParentId().intValue() != 0 && isInnerLink(menu))
        {
            component = YxUserConstants.INNER_LINK;
        }
        else if (YxStringUtils.isEmpty(menu.getComponent()) && isParentView(menu))
        {
            component = YxUserConstants.PARENT_VIEW;
        }
        return component;
    }

    /**
     * 是否为菜单内部跳转
     * 
     * @param menu 菜单信息
     * @return 结果
     */
    public boolean isMenuFrame(YxMenu menu)
    {
        return menu.getParentId().intValue() == 0 && YxUserConstants.TYPE_MENU.equals(menu.getMenuType())
                && menu.getIsFrame().equals(YxUserConstants.NO_FRAME);
    }

    /**
     * 是否为内链组件
     * 
     * @param menu 菜单信息
     * @return 结果
     */
    public boolean isInnerLink(YxMenu menu)
    {
        return menu.getIsFrame().equals(YxUserConstants.NO_FRAME) && YxStringUtils.ishttp(menu.getPath());
    }

    /**
     * 是否为parent_view组件
     * 
     * @param menu 菜单信息
     * @return 结果
     */
    public boolean isParentView(YxMenu menu)
    {
        return menu.getParentId().intValue() != 0 && YxUserConstants.TYPE_DIR.equals(menu.getMenuType());
    }

    /**
     * 根据父节点的ID获取所有子节点
     * 
     * @param list 分类表
     * @param parentId 传入的父节点ID
     * @return String
     */
    public List<YxMenu> getChildPerms(List<YxMenu> list, int parentId)
    {
        List<YxMenu> returnList = new ArrayList<YxMenu>();
        for (Iterator<YxMenu> iterator = list.iterator(); iterator.hasNext();)
        {
            YxMenu t = (YxMenu) iterator.next();
            // 一、根据传入的某个父节点ID,遍历该父节点的所有子节点
            if (t.getParentId() == parentId)
            {
                recursionFn(list, t);
                returnList.add(t);
            }
        }
        return returnList;
    }

    /**
     * 递归列表
     * 
     * @param list 分类表
     * @param t 子节点
     */
    private void recursionFn(List<YxMenu> list, YxMenu t)
    {
        // 得到子节点列表
        List<YxMenu> childList = getChildList(list, t);
        t.setChildren(childList);
        for (YxMenu tChild : childList)
        {
            if (hasChild(list, tChild))
            {
                recursionFn(list, tChild);
            }
        }
    }

    /**
     * 得到子节点列表
     */
    private List<YxMenu> getChildList(List<YxMenu> list, YxMenu t)
    {
        List<YxMenu> tlist = new ArrayList<YxMenu>();
        Iterator<YxMenu> it = list.iterator();
        while (it.hasNext())
        {
            YxMenu n = (YxMenu) it.next();
            if (n.getParentId().longValue() == t.getMenuId().longValue())
            {
                tlist.add(n);
            }
        }
        return tlist;
    }

    /**
     * 判断是否有子节点
     */
    private boolean hasChild(List<YxMenu> list, YxMenu t)
    {
        return getChildList(list, t).size() > 0;
    }

    /**
     * 内链域名特殊字符替换
     * 
     * @return 替换后的内链域名
     */
    public String innerLinkReplaceEach(String path)
    {
        return YxStringUtils.replaceEach(path, new String[] { YxConstants.HTTP, YxConstants.HTTPS, YxConstants.WWW, "." },
                new String[] { "", "", "", "/" });
    }
}
