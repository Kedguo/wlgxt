package com.flexiblepayroll.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flexiblepayroll.entity.Menu;
import com.flexiblepayroll.mapper.MenuMapper;
import com.flexiblepayroll.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 菜单Service实现类
 */
@Service
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements MenuService {

    @Autowired
    private MenuMapper menuMapper;

    @Override
    public List<Menu> getMenusByUserId(Long userId) {
        List<Menu> menus = menuMapper.selectByUserId(userId);
        return buildMenuTree(menus);
    }

    @Override
    public List<Menu> getMenusByRoleId(Long roleId) {
        List<Menu> menus = menuMapper.selectByRoleId(roleId);
        return buildMenuTree(menus);
    }

    @Override
    public List<Menu> getEnabledMenus() {
        return menuMapper.selectEnabledMenus();
    }

    @Override
    public List<Menu> buildMenuTree(List<Menu> menus) {
        // 将菜单按父ID分组
        Map<Long, List<Menu>> menuMap = new HashMap<>();
        List<Menu> rootMenus = new ArrayList<>();

        // 初始化分组并找到根菜单
        for (Menu menu : menus) {
            Long parentId = menu.getParentId();
            if (parentId == null || parentId == 0) {
                rootMenus.add(menu);
            } else {
                menuMap.computeIfAbsent(parentId, k -> new ArrayList<>()).add(menu);
            }
        }

        // 递归构建菜单树
        for (Menu rootMenu : rootMenus) {
            buildChildMenus(rootMenu, menuMap);
        }

        // 按排序号排序
        return sortMenus(rootMenus);
    }

    /**
     * 递归构建子菜单
     */
    private void buildChildMenus(Menu parentMenu, Map<Long, List<Menu>> menuMap) {
        List<Menu> childMenus = menuMap.get(parentMenu.getId());
        if (childMenus != null && !childMenus.isEmpty()) {
            // 对子菜单进行排序
            List<Menu> sortedChildMenus = sortMenus(childMenus);
            parentMenu.setChildren(sortedChildMenus);
            
            // 递归处理子菜单的子菜单
            for (Menu childMenu : sortedChildMenus) {
                buildChildMenus(childMenu, menuMap);
            }
        }
    }

    /**
     * 对菜单列表按排序号排序
     */
    private List<Menu> sortMenus(List<Menu> menus) {
        return menus.stream()
                .sorted((m1, m2) -> {
                    Integer sort1 = m1.getSort() != null ? m1.getSort() : 0;
                    Integer sort2 = m2.getSort() != null ? m2.getSort() : 0;
                    return sort1.compareTo(sort2);
                })
                .collect(Collectors.toList());
    }
}
