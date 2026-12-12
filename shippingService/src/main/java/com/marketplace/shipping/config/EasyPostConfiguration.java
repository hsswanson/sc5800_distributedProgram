package com.marketplace.shipping.config;

import com.easypost.exception.General.MissingParameterError;
import com.easypost.service.EasyPostClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EasyPostConfiguration {

    @Bean
    public EasyPostClient easyPostClient(
            @Value("${easypost.api-key}") String apiKey
    ) throws MissingParameterError {
        return new EasyPostClient(apiKey);
    }
}