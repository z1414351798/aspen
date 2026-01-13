package com.aspen.middleware.datasource.config;


import com.aspen.middleware.datasource.aspect.ForceMasterAspect;
import com.aspen.middleware.datasource.enums.DbType;
import com.aspen.middleware.datasource.holder.DbContextHolder;
import com.aspen.middleware.datasource.properties.ReadBaseDataSourceProperties;
import com.aspen.middleware.datasource.properties.WriteBaseDataSourceProperties;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.LazyConnectionDataSourceProxy;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

import javax.sql.DataSource;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Configuration
@ConditionalOnClass(DataSource.class)
@EnableConfigurationProperties({
        ReadBaseDataSourceProperties.class,
        WriteBaseDataSourceProperties.class
})
public class DataSourceConfig {

    private final ReadBaseDataSourceProperties readProps;

    private final WriteBaseDataSourceProperties writeProps;

    public DataSourceConfig(ReadBaseDataSourceProperties readProps,
                            WriteBaseDataSourceProperties writeProps) {
        this.readProps = readProps;
        this.writeProps = writeProps;
    }

    @Bean
    public List<DataSource> readDataSources() {
        return readProps.getUrls().stream()
                .map(url -> DataSourceBuilder.create()
                        .url(url)
                        .username(readProps.getUsername())
                        .password(readProps.getPassword())
                        .driverClassName(readProps.getDriverClassName())
                        .build())
                .collect(Collectors.toList());
    }

    @Bean(name = "writeDataSource")
    public DataSource writeDataSource() {
        return DataSourceBuilder.create()
                .url(writeProps.getUrl())
                .username(writeProps.getUsername())
                .password(writeProps.getPassword())
                .driverClassName(writeProps.getDriverClassName())
                .build();
    }


    @Bean(name = "routingDataSource")
    @Primary
    public DataSource rawRoutingDataSource(DataSource writeDataSource, List<DataSource> readDataSources) {
        Map<Object, Object> targetDataSources = new HashMap<>();
        targetDataSources.put("WRITE", writeDataSource);

        // 从库负载均衡
        for (int i = 0; i < readDataSources.size(); i++) {
            targetDataSources.put("READ" + i, readDataSources.get(i));
        }

        AbstractRoutingDataSource routingDataSource = new AbstractRoutingDataSource() {
            @Override
            protected Object determineCurrentLookupKey() {
                if (ForceMasterAspect.isForceMaster()) {
                    System.out.println(
                            "Routing called, force=" + ForceMasterAspect.isForceMaster() +
                                    ", db=" + "WRITE"
                    );

                    return "WRITE";
                }
                DbType dbType = DbContextHolder.peek();
                if (DbType.READ.equals(dbType) && !readDataSources.isEmpty()) {
                    int idx = ThreadLocalRandom.current().nextInt(readDataSources.size());
                    System.out.println(
                            "Routing called, force=" + ForceMasterAspect.isForceMaster() +
                                    ", db=" + "READ" + idx
                    );

                    return "READ" + idx;
                }
                System.out.println(
                        "Routing called, force=" + ForceMasterAspect.isForceMaster() +
                                ", db=" + "WRITE"
                );
                return "WRITE";
            }
        };

        routingDataSource.setDefaultTargetDataSource(writeDataSource);
        routingDataSource.setTargetDataSources(targetDataSources);
        return routingDataSource;
    }


}
