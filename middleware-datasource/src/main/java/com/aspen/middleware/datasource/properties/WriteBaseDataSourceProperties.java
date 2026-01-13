package com.aspen.middleware.datasource.properties;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@EqualsAndHashCode(callSuper = true)
@Data
@ConfigurationProperties(prefix = "middleware.datasource.write")
public class WriteBaseDataSourceProperties extends BaseDataSourceProperties {
    private String url;

}
