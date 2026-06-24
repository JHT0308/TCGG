package org.example.code20232122035.config;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus分页插件配置（适配mybatis-plus-spring-boot3-starter 3.5.16）
 */
@Configuration
public class MyBatisPlusConfig {
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 分页拦截器，3.5.x与4.x此类包路径完全一致
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor());
        return interceptor;
    }
}