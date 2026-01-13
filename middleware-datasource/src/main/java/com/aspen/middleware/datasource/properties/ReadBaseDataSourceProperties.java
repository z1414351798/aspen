package com.aspen.middleware.datasource.properties;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@ConfigurationProperties(prefix = "middleware.datasource.read")
public class ReadBaseDataSourceProperties extends BaseDataSourceProperties {
    private List<String> urls;

}
