package com.aspen.middleware.datasource.config;


import com.aspen.middleware.datasource.aspect.ForceMasterAspect;
import com.aspen.middleware.datasource.aspect.ReadWriteSplitAspect;
import jakarta.annotation.PostConstruct;
import org.springframework.aop.aspectj.annotation.AnnotationAwareAspectJAutoProxyCreator;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Role;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;

@Configuration
//@EnableTransactionManagement(order = 0) // 事务设为 0
//@EnableAspectJAutoProxy(exposeProxy = true)
public class AspectAutoConfiguration {
    @PostConstruct
    public void init() {
        System.out.println(">>> AspectAutoConfiguration loaded");
    }

    @Bean
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    public ReadWriteSplitAspect readWriteSplitAspect() {
        return new ReadWriteSplitAspect();
    }

    @Bean
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    public ForceMasterAspect forceMasterAspect() {
        return new ForceMasterAspect();
    }
}

