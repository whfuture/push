package com.future.message.infrastructure.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("prod")
@MapperScan("com.future.message.infrastructure.persistence.mybatisplus.mapper")
public class MyBatisPlusConfig {
}
