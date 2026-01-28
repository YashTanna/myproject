package com.Backend.Management.App.integration.config;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;

public class SanityIT extends BaseIntegrationTest {

    @Autowired
    private Environment environment;

    @Test
    void contextLoads() {
        System.out.println(">>> Datasource URL = " + environment.getProperty("spring.datasource.url"));
        System.out.println(">>> config files = " + environment.getProperty("spring.config.location"));
    }
}
