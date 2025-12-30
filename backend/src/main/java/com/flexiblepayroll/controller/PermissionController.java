package com.flexiblepayroll.controller;

import com.flexiblepayroll.entity.Menu;
import com.flexiblepayroll.entity.Permission;
import com.flexiblepayroll.entity.SysUser;
import com.flexiblepayroll.interceptor.PermissionInterceptor;
import com.flexiblepayroll.service.MenuService;
import com.flexiblepayroll.service.PermissionService;
import com.flexiblepayroll.websocket.PermissionWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 权限Controller
 * 提供权限相关的API接口
 */
@RestController
@RequestMapping("/api/permission")
public class PermissionController {

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private MenuService menuService;
    
    @Autowired
    private PermissionInterceptor permissionInterceptor;
    
    @Autowired
    private PermissionWebSocketHandler permissionWebSocketHandler;
    
    // 记录用户权限最后更新时间
    private static final Map<Long, Long> userPermissionLastUpdateTime = new ConcurrentHashMap<>();
    
    // 全局权限更新时间戳
    private static volatile long globalPermissionUpdateTime = System.currentTimeMillis();

    /**
     * 获取当前用户的菜单列表
     * @param session HttpSession
     * @return 菜单列表
     */
    @GetMapping("/menus")
    public Map<String, Object> getMenus(HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("user");
        if (user == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 401);
            result.put("message", "用户未登录");
            return result;
        }

        List<Menu> menus = menuService.getMenusByUserId(user.getId());
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", menus);
        return result;
    }

    /**
     * 获取当前用户的权限列表
     * @param session HttpSession
     * @return 权限列表
     */
    @GetMapping("/permissions")
    public Map<String, Object> getPermissions(HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("user");
        if (user == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 401);
            result.put("message", "用户未登录");
            return result;
        }

        List<Permission> permissions = permissionService.getPermissionsByUserId(user.getId());
        
        // 更新最后访问时间
        userPermissionLastUpdateTime.put(user.getId(), System.currentTimeMillis());
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", permissions);
        return result;
    }

    /**
     * 检查用户是否有指定权限
     * @param permissionCode 权限编码
     * @param session HttpSession
     * @return 是否有权限
     */
    @GetMapping("/check")
    public Map<String, Object> checkPermission(String permissionCode, HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("user");
        if (user == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 401);
            result.put("message", "用户未登录");
            return result;
        }

        boolean hasPermission = permissionService.hasPermissionCode(user.getId(), permissionCode);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", hasPermission);
        return result;
    }
    
    /**
     * 检查权限是否有更新
     * 用于前端轮询检测权限变更
     */
    @GetMapping("/check-update")
    public Map<String, Object> checkPermissionUpdate(HttpSession session, Long lastUpdateTime) {
        SysUser user = (SysUser) session.getAttribute("user");
        if (user == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 401);
            result.put("message", "用户未登录");
            return result;
        }
        
        try {
            // 如果没有提供上次更新时间，默认为0
            if (lastUpdateTime == null) {
                lastUpdateTime = 0L;
            }
            
            // 检查全局权限是否有更新
            boolean hasUpdate = globalPermissionUpdateTime > lastUpdateTime;
            
            // 如果全局没有更新，检查用户特定的更新时间
            if (!hasUpdate) {
                Long userLastUpdate = userPermissionLastUpdateTime.get(user.getId());
                if (userLastUpdate != null) {
                    hasUpdate = userLastUpdate > lastUpdateTime;
                }
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", hasUpdate);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "检查权限更新失败: " + e.getMessage());
            result.put("data", null);
            return result;
        }
    }
    
    /**
     * 手动刷新当前用户的权限缓存
     */
    @PostMapping("/refresh-cache")
    public Map<String, Object> refreshPermissionCache(HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("user");
        if (user == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 401);
            result.put("message", "用户未登录");
            return result;
        }
        
        try {
            // 清除用户的权限缓存
            permissionInterceptor.clearUserPermissionCache(user.getId());
            
            // 更新用户权限最后更新时间
            userPermissionLastUpdateTime.put(user.getId(), System.currentTimeMillis());
            
            // 重新加载权限数据
            permissionService.getPermissionsByUserId(user.getId());
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", true);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "刷新权限缓存失败: " + e.getMessage());
            result.put("data", null);
            return result;
        }
    }
    
    /**
     * 通知系统权限有更新（供管理员调用）
     * 此接口需要管理员权限
     */
    @PostMapping("/notify-update")
    public Map<String, Object> notifyPermissionUpdate(HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("user");
        if (user == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 401);
            result.put("message", "用户未登录");
            return result;
        }
        
        try {
            // 检查调用者是否有权限执行此操作
            boolean hasAdminPermission = permissionService.hasPermissionCode(user.getId(), "system:config");
            if (!hasAdminPermission) {
                Map<String, Object> result = new HashMap<>();
                result.put("code", 403);
                result.put("message", "无权限执行此操作");
                result.put("data", null);
                return result;
            }
            
            // 更新全局权限更新时间戳
            globalPermissionUpdateTime = System.currentTimeMillis();
            
            // 清除所有权限缓存
            permissionInterceptor.clearAllPermissionCache();
            
            // 清空用户权限最后更新时间缓存
            userPermissionLastUpdateTime.clear();
            
            // 发送WebSocket广播通知
            permissionWebSocketHandler.broadcastPermissionUpdate();
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", true);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "通知权限更新失败: " + e.getMessage());
            result.put("data", null);
            return result;
        }
    }
    
    /**
     * 通知特定用户权限更新
     * @param userId 用户ID
     * @param session HttpSession
     * @return 操作结果
     */
    @PostMapping("/notify-user-update/{userId}")
    public Map<String, Object> notifyUserPermissionUpdate(@PathVariable Long userId, HttpSession session) {
        SysUser user = (SysUser) session.getAttribute("user");
        if (user == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 401);
            result.put("message", "用户未登录");
            return result;
        }
        
        try {
            // 检查调用者是否有权限执行此操作
            boolean hasAdminPermission = permissionService.hasPermissionCode(user.getId(), "system:config");
            if (!hasAdminPermission) {
                Map<String, Object> result = new HashMap<>();
                result.put("code", 403);
                result.put("message", "无权限执行此操作");
                result.put("data", null);
                return result;
            }
            
            // 更新特定用户的权限时间戳
            userPermissionLastUpdateTime.put(userId, System.currentTimeMillis());
            
            // 清除用户的权限缓存
            permissionInterceptor.clearUserPermissionCache(userId);
            
            // 发送WebSocket用户通知
            permissionWebSocketHandler.sendPermissionUpdateToUser(userId.toString());
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", true);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "通知用户权限更新失败: " + e.getMessage());
            result.put("data", null);
            return result;
        }
    }
    
    /**
     * 获取当前在线用户数量
     * @return 在线用户数
     */
    @GetMapping("/online-count")
    public Map<String, Object> getOnlineUserCount() {
        try {
            int count = permissionWebSocketHandler.getOnlineUserCount();
            
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", count);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "获取在线用户数失败: " + e.getMessage());
            result.put("data", null);
            return result;
        }
    }
}
