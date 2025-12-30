package com.flexiblepayroll;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication(exclude = {SecurityAutoConfiguration.class})
@MapperScan("com.flexiblepayroll.mapper")
@ComponentScan(basePackages = {"com.flexiblepayroll"})
public class FlexiblePayrollApplication {

    public static void main(String[] args) {
        SpringApplication.run(FlexiblePayrollApplication.class, args);
    }

}