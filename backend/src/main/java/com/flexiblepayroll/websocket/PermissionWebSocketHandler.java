package com.flexiblepayroll.websocket;

import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * WebSocket权限通知处理器
 * 用于管理WebSocket连接并发送权限更新通知
 */
@Component
public class PermissionWebSocketHandler {
    
    private static final Logger logger = Logger.getLogger(PermissionWebSocketHandler.class.getName());
    
    // 存储用户连接状态
    private final Map<String, LocalDateTime> userConnections = new ConcurrentHashMap<>();
    
    /**
     * 广播权限更新通知给所有用户
     * 注意：由于缺少Spring Messaging依赖，此处记录日志代替实际发送
     */
    public void broadcastPermissionUpdate() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        logger.info("权限更新广播通知 [" + timestamp + "]: 系统权限已更新");
        
        // 实际发送功能需添加Spring Messaging依赖
        // messagingTemplate.convertAndSend("/topic/permission-updates", message);
    }
    
    /**
     * 向特定用户发送权限更新通知
     * 注意：由于缺少Spring Messaging依赖，此处记录日志代替实际发送
     */
    public void sendPermissionUpdateToUser(String userId) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        logger.info("权限更新用户通知 [" + timestamp + "] 用户: " + userId + ": 您的权限已更新");
        
        // 实际发送功能需添加Spring Messaging依赖
        // messagingTemplate.convertAndSendToUser(userId, "/queue/permission-updates", message);
    }
    
    /**
     * 记录用户连接
     */
    public void recordUserConnection(String userId) {
        userConnections.put(userId, LocalDateTime.now());
    }
    
    /**
     * 移除用户连接记录
     */
    public void removeUserConnection(String userId) {
        userConnections.remove(userId);
    }
    
    /**
     * 获取当前在线用户数量
     */
    public int getOnlineUserCount() {
        return userConnections.size();
    }
}
