package com.shashanktrading.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({
        AppBrokerProperties.class,
        UpstoxProperties.class,
        BotProperties.class,
        AppSecurityProperties.class,
        ApiKeyProperties.class
})
public class PropertiesConfig {
}
