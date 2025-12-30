package com.flexiblepayroll.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flexiblepayroll.entity.Permission;
import com.flexiblepayroll.mapper.PermissionMapper;
import com.flexiblepayroll.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 权限Service实现类
 */
@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {

    @Autowired
    private PermissionMapper permissionMapper;

    @Override
    public List<Permission> getPermissionsByRoleId(Long roleId) {
        return permissionMapper.selectByRoleId(roleId);
    }

    @Override
    public List<Permission> getPermissionsByUserId(Long userId) {
        return permissionMapper.selectByUserId(userId);
    }

    @Override
    public boolean hasPermission(Long userId, String url, String method) {
        // 获取用户的所有权限
        List<Permission> permissions = getPermissionsByUserId(userId);
        
        // 检查是否有权限访问指定的URL和方法
        for (Permission permission : permissions) {
            // 如果权限URL为空，表示不需要权限验证
            if (permission.getUrl() == null || permission.getUrl().isEmpty()) {
                continue;
            }
            
            // 检查URL匹配
            boolean urlMatch = matchUrl(permission.getUrl(), url);
            // 检查方法匹配（如果权限指定了方法）
            boolean methodMatch = permission.getMethod() == null || permission.getMethod().isEmpty() || 
                                 permission.getMethod().equalsIgnoreCase(method);
            
            if (urlMatch && methodMatch) {
                return true;
            }
        }
        
        return false;
    }

    @Override
    public boolean hasPermissionCode(Long userId, String permissionCode) {
        List<Permission> permissions = getPermissionsByUserId(userId);
        Set<String> permissionCodes = permissions.stream()
                .map(Permission::getPermissionCode)
                .collect(Collectors.toSet());
        return permissionCodes.contains(permissionCode);
    }

    @Override
    public Permission getPermissionByUrlAndMethod(String url, String method) {
        return permissionMapper.selectByUrlAndMethod(url, method);
    }

    /**
     * URL匹配方法，支持通配符
     * @param pattern 权限配置的URL模式
     * @param url 请求的URL
     * @return 是否匹配
     */
    private boolean matchUrl(String pattern, String url) {
        // 精确匹配
        if (pattern.equals(url)) {
            return true;
        }
        
        // 支持Ant风格的路径匹配
        // 例如：/admin/** 匹配 /admin下的所有路径
        if (pattern.endsWith("/**")) {
            String prefix = pattern.substring(0, pattern.length() - 3);
            return url.startsWith(prefix);
        }
        
        // 支持单个路径段的通配符
        // 例如：/user/*/detail 匹配 /user/1/detail, /user/2/detail 等
        String[] patternParts = pattern.split("/");
        String[] urlParts = url.split("/");
        
        if (patternParts.length != urlParts.length) {
            return false;
        }
        
        for (int i = 0; i < patternParts.length; i++) {
            if (patternParts[i].equals("*")) {
                continue;
            }
            if (!patternParts[i].equals(urlParts[i])) {
                return false;
            }
        }
        
        return true;
    }
}
