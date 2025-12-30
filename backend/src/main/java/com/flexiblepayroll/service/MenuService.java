package com.flexiblepayroll.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.flexiblepayroll.entity.Menu;

import java.util.List;

/**
 * 菜单Service接口
 */
public interface MenuService extends IService<Menu> {

    /**
     * 根据用户ID获取菜单列表
     * @param userId 用户ID
     * @return 菜单列表
     */
    List<Menu> getMenusByUserId(Long userId);

    /**
     * 根据角色ID获取菜单列表
     * @param roleId 角色ID
     * @return 菜单列表
     */
    List<Menu> getMenusByRoleId(Long roleId);

    /**
     * 获取所有启用的菜单
     * @return 菜单列表
     */
    List<Menu> getEnabledMenus();

    /**
     * 构建菜单树
     * @param menus 菜单列表
     * @return 菜单树列表
     */
    List<Menu> buildMenuTree(List<Menu> menus);
}
