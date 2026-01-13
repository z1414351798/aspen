package com.aspen.middleware.datasource.config;

import com.aspen.middleware.datasource.interceptor.SqlRoutingInterceptor;
import com.aspen.middleware.datasource.properties.MyBatisMiddlewareProperties;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import javax.sql.DataSource;

@Configuration
@ConditionalOnClass(SqlSessionFactory.class)
@AutoConfigureAfter(DataSourceConfig.class)
@EnableConfigurationProperties(MyBatisMiddlewareProperties.class)
public class MyBatisMiddlewareAutoConfiguration {

    @Bean
    public Interceptor sqlRoutingInterceptor() {
        return new SqlRoutingInterceptor();
    }

    @Bean
    @Primary
    public SqlSessionFactory sqlSessionFactory(
            @Qualifier("routingDataSource") DataSource routingDataSource,
            MyBatisMiddlewareProperties props,
            Interceptor sqlRoutingInterceptor) throws Exception {

        SqlSessionFactoryBean factory = new SqlSessionFactoryBean();
        factory.setDataSource(routingDataSource);
        // ⭐ 关键：显式注册插件
        factory.setPlugins(sqlRoutingInterceptor);

        // mapper xml
        if (props.getMapperLocations() != null) {
            factory.setMapperLocations(
                new PathMatchingResourcePatternResolver()
                    .getResources(String.join(",", props.getMapperLocations()))
            );
        }

        // 实体别名
        factory.setTypeAliasesPackage(props.getTypeAliasesPackage());

        return factory.getObject();
    }
}
