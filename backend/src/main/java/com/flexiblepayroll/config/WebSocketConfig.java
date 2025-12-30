package com.flexiblepayroll.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import javax.websocket.server.ServerEndpointConfig;

/**
 * WebSocket配置类
 * 用于支持权限实时更新通知
 */
@Configuration
public class WebSocketConfig {
    
    /**
     * 配置WebSocket端点
     * 使用标准JSR-356 WebSocket API
     */
    @Bean
    public ServerEndpointConfig.Configurator configurator() {
        return new ServerEndpointConfig.Configurator() {
            @Override
            public <T> T getEndpointInstance(Class<T> endpointClass) throws InstantiationException {
                return endpointClass.newInstance();
            }
        };
    }
    
    /**
     * 注意：由于缺少Spring WebSocket依赖，该配置已简化
     * 生产环境应添加相应依赖或使用标准WebSocket API实现
}
