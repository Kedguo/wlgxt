package com.flexiblepayroll.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.flexiblepayroll.entity.Permission;

import java.util.List;

/**
 * 权限Service接口
 */
public interface PermissionService extends IService<Permission> {

    /**
     * 根据角色ID获取权限列表
     * @param roleId 角色ID
     * @return 权限列表
     */
    List<Permission> getPermissionsByRoleId(Long roleId);

    /**
     * 根据用户ID获取权限列表
     * @param userId 用户ID
     * @return 权限列表
     */
    List<Permission> getPermissionsByUserId(Long userId);

    /**
     * 检查用户是否有权限访问指定的URL和方法
     * @param userId 用户ID
     * @param url URL
     * @param method 方法
     * @return 是否有权限
     */
    boolean hasPermission(Long userId, String url, String method);

    /**
     * 检查用户是否有指定的权限编码
     * @param userId 用户ID
     * @param permissionCode 权限编码
     * @return 是否有权限
     */
    boolean hasPermissionCode(Long userId, String permissionCode);

    /**
     * 根据URL和方法获取权限
     * @param url URL
     * @param method 方法
     * @return 权限信息
     */
    Permission getPermissionByUrlAndMethod(String url, String method);
}
