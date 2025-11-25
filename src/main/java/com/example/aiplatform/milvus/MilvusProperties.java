package com.example.aiplatform.milvus;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "milvus")
@Data
public class MilvusProperties {
    private String uri;
    private String username;
    private String password;
    private DDL ddl;
    private String database;
}
