package com.adi.receiver_app.config;

import jakarta.annotation.PostConstruct;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.context.annotation.Configuration;

import java.security.Security;

@Configuration
public class PQCConfig {

    @PostConstruct
    public void init() {
        Security.addProvider(new BouncyCastleProvider());
        System.out.println("BC provider registered (receiver)");
    }
}