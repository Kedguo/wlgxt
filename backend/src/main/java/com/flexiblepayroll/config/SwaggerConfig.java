package com.flexiblepayroll.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger配置类
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "微灵工API文档",
        description = "微灵工后端API接口文档",
                version = "1.0.0",
                contact = @Contact(name = "技术支持", email = "support@flexiblepayroll.com"),
                license = @License(name = "Apache 2.0", url = "https://www.apache.org/licenses/LICENSE-2.0")
        ),
        servers = @Server(url = "http://localhost:8080/api", description = "本地开发环境")
)
public class SwaggerConfig {

}