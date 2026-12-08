package com.tinotenda.transfers.config;

import com.tinotenda.transfers.domain.FeePolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public FeePolicy feePolicy() {
        return new FeePolicy();
    }
}
