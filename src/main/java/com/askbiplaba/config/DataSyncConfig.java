package com.askbiplaba.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@EnableConfigurationProperties(DataSyncProperties.class)
public class DataSyncConfig {

    public static final String EXTERNAL_WEB_CLIENT = "externalWebClient";

    @Bean
    @Qualifier(EXTERNAL_WEB_CLIENT)
    public WebClient externalWebClient(WebClient.Builder builder) {
        return builder
                .defaultHeader(HttpHeaders.USER_AGENT, "AskBiplaba/1.0 (+https://www.biplaba.me)")
                .build();
    }
}
