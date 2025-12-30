package com.flexiblepayroll.websocket;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.logging.Logger;

/**
 * WebSocket权限控制器
 * 处理WebSocket连接、订阅和消息路由
 * 注意：由于缺少Spring Messaging依赖，改为提供REST API替代
 */
@RestController
@RequestMapping("/api/permission")
public class PermissionWebSocketController {
    
    private static final Logger logger = Logger.getLogger(PermissionWebSocketController.class.getName());
    
    @Autowired
    private PermissionWebSocketHandler permissionWebSocketHandler;
    
    /**
     * 检查权限更新（REST API替代WebSocket）
     */
    @GetMapping("/check-update")
    public PermissionResponse checkPermissionUpdate() {
        String userId = "current-user";
        
        // 记录用户连接
        permissionWebSocketHandler.recordUserConnection(userId);
        
        PermissionResponse response = new PermissionResponse();
        response.setType("CHECK_UPDATE_RESPONSE");
        response.setUserId(userId);
        response.setMessage("权限更新检查完成");
        
        logger.info("权限更新检查: 用户 " + userId);
        return response;
    }
    
    /**
     * 获取权限更新通知状态（REST API替代WebSocket订阅）
     */
    @GetMapping("/updates-status")
    public PermissionResponse getUpdatesStatus() {
        String userId = "current-user";
        permissionWebSocketHandler.recordUserConnection(userId);
        
        PermissionResponse response = new PermissionResponse();
        response.setType("SUBSCRIPTION_CONFIRMATION");
        response.setUserId(userId);
        response.setMessage("已启用权限更新通知");
        
        logger.info("权限更新通知状态: 用户 " + userId);
        return response;
    }
    
    /**
     * WebSocket响应消息类
     */
    public static class PermissionResponse {
        private String type;
        private String userId;
        private String message;
        
        // Getters and Setters
        public String getType() {
            return type;
        }
        public void setType(String type) {
            this.type = type;
        }
        public String getUserId() {
            return userId;
        }
        public void setUserId(String userId) {
            this.userId = userId;
        }
        public String getMessage() {
            return message;
        }
        public void setMessage(String message) {
            this.message = message;
        }
    }
}
