package com.example.aiplatform.milvus;

import io.milvus.v2.client.ConnectConfig;
import io.milvus.v2.client.MilvusClientV2;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@EnableConfigurationProperties(MilvusProperties.class)
@Slf4j
public class MilvusAutoconfiguration {

    private final MilvusProperties milvusProperties;

    public MilvusAutoconfiguration(MilvusProperties milvusProperties) {
        this.milvusProperties = milvusProperties;
    }

    @Bean
    public MilvusClientV2 client() {
        if (StringUtils.isBlank(milvusProperties.getUri())) {
            throw new IllegalArgumentException("Missing uri config for Milvus");
        }
        ConnectConfig config = ConnectConfig.builder()
                .uri(milvusProperties.getUri())
                .username(milvusProperties.getUsername())
                .password(milvusProperties.getPassword())
                .build();
        int retry = 0;
        while (retry < 3) {
            if (retry > 0) {
                log.error("Trying to connect to Milvus ({} times)", retry);
            }
            MilvusClientV2 client = new MilvusClientV2(config);
            if (!client.clientIsReady()) {
                log.error("Cannot connect to Milvus or Milvus is not ready.");
            } else {
                return client;
            }
            ++retry;
        }
        throw new RuntimeException("Unable to connect to Milvus");
    }

}
