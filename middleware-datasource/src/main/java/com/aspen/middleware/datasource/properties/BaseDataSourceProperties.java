package com.aspen.middleware.datasource.properties;

import lombok.Data;
@Data
public class BaseDataSourceProperties {
    private String username;
    private String password;
    private String driverClassName;
}
