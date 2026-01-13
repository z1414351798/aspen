package com.aspen.middleware.datasource.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "mybatis.middleware")
@Data
public class MyBatisMiddlewareProperties {

    /**
     * mapper xml 路径
     * 支持多个
     */
    private String[] mapperLocations;

    /**
     * 实体别名包
     * 支持多个
     */
    private String typeAliasesPackage;

    // getter / setter
}
