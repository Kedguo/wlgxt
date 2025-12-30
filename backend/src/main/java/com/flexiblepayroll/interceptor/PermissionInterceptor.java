package com.flexiblepayroll.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flexiblepayroll.entity.SysUser;
import com.flexiblepayroll.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 权限拦截器
 * 用于验证用户是否有权限访问API
 */
@Component
public class PermissionInterceptor implements HandlerInterceptor {

    @Autowired
    private PermissionService permissionService;

    @Autowired
    private ObjectMapper objectMapper;

    // 不需要权限验证的路径
    private static final String[] EXCLUDED_PATHS = {
            "/login", "/logout", "/register", 
            "/error", "/static/**", "/public/**",
            "/swagger-ui/**", "/v3/api-docs/**",
            "/api/permission/menus", "/api/permission/permissions", "/api/permission/check"
    };
    
    // 权限缓存，使用ConcurrentHashMap保证线程安全
    private final ConcurrentHashMap<String, Boolean> permissionCache = new ConcurrentHashMap<>();
    // 缓存过期时间（10分钟）
    private static final long CACHE_EXPIRE_TIME = 10 * 60 * 1000;
    // 缓存最后清理时间
    private long lastCleanTime = System.currentTimeMillis();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestUri = request.getRequestURI();
        String method = request.getMethod();

        // 定期清理过期缓存
        cleanExpiredCache();

        // 检查是否为排除路径
        for (String excludedPath : EXCLUDED_PATHS) {
            if (requestUri.equals(excludedPath) || excludedPath.endsWith("/**") && 
                requestUri.startsWith(excludedPath.substring(0, excludedPath.length() - 3))) {
                return true;
            }
        }

        // 从session中获取用户信息
        SysUser user = (SysUser) request.getSession().getAttribute("user");
        if (user == null) {
            // 用户未登录
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("application/json;charset=UTF-8");
            Map<String, Object> result = new HashMap<>();
            result.put("code", 401);
            result.put("message", "用户未登录");
            objectMapper.writeValue(response.getWriter(), result);
            return false;
        }

        // 生成缓存键
        String cacheKey = generateCacheKey(user.getId(), requestUri, method);
        
        // 尝试从缓存获取权限结果
        Boolean cachedResult = permissionCache.get(cacheKey);
        if (cachedResult != null) {
            if (!cachedResult) {
                // 缓存显示无权限
                response.setStatus(HttpStatus.FORBIDDEN.value());
                response.setContentType("application/json;charset=UTF-8");
                Map<String, Object> result = new HashMap<>();
                result.put("code", 403);
                result.put("message", "抱歉，您没有权限访问此功能");
                objectMapper.writeValue(response.getWriter(), result);
            }
            return cachedResult;
        }

        // 缓存未命中，检查用户是否有权限访问该API
        boolean hasPermission = permissionService.hasPermission(user.getId(), requestUri, method);
        
        // 更新缓存
        permissionCache.put(cacheKey, hasPermission);
        
        if (!hasPermission) {
            // 无权限访问
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType("application/json;charset=UTF-8");
            Map<String, Object> result = new HashMap<>();
            result.put("code", 403);
            result.put("message", "抱歉，您没有权限访问此功能");
            objectMapper.writeValue(response.getWriter(), result);
            return false;
        }

        return true;
    }
    
    /**
     * 生成缓存键
     */
    private String generateCacheKey(Long userId, String url, String method) {
        return userId + ":" + url + ":" + method;
    }
    
    /**
     * 清理过期缓存
     */
    private void cleanExpiredCache() {
        long currentTime = System.currentTimeMillis();
        // 每10分钟清理一次缓存
        if (currentTime - lastCleanTime > CACHE_EXPIRE_TIME) {
            permissionCache.clear();
            lastCleanTime = currentTime;
        }
    }
    
    /**
     * 清除指定用户的权限缓存
     * @param userId 用户ID
     */
    public void clearUserPermissionCache(Long userId) {
        permissionCache.keySet().removeIf(key -> key.startsWith(userId + ":"));
    }
    
    /**
     * 清除所有权限缓存
     */
    public void clearAllPermissionCache() {
        permissionCache.clear();
        lastCleanTime = System.currentTimeMillis();
    }
}
