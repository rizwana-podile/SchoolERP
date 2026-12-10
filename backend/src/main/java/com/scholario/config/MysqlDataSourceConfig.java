package com.scholario.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.util.UriComponentsBuilder;

import javax.sql.DataSource;

@Configuration
@Profile("mysql")
public class MysqlDataSourceConfig {

    @Value("${app.datasource.url:}")
    private String explicitUrl;

    @Value("${app.datasource.host:localhost}")
    private String host;

    @Value("${app.datasource.port:3306}")
    private int port;

    @Value("${app.datasource.database:scholario_db}")
    private String database;

    @Value("${app.datasource.username:scholario}")
    private String username;

    @Value("${app.datasource.password:}")
    private String password;

    @Bean
    public DataSource dataSource() {
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("DB_PASSWORD environment variable must be set for the mysql profile");
        }
        String jdbcUrl = (explicitUrl != null && !explicitUrl.isBlank())
                ? explicitUrl
                : "jdbc:" + UriComponentsBuilder.newInstance()
                        .scheme("mysql")
                        .host(host)
                        .port(port)
                        .pathSegment(database)
                        .queryParam("createDatabaseIfNotExist", "true")
                        .queryParam("useSSL", "false")
                        .queryParam("allowPublicKeyRetrieval", "true")
                        .build()
                        .toUriString();
        return DataSourceBuilder.create()
                .driverClassName("com.mysql.cj.jdbc.Driver")
                .url(jdbcUrl)
                .username(username)
                .password(password)
                .build();
    }
}
