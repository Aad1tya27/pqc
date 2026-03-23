package com.adi.sender_app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.Provider;
import java.security.Security;

@Configuration
public class PKCS11Config {

    @Bean
    public Provider pkcs11Provider() {
        try {
            String configPath = "/home/adi/pkcs11.cfg";

            // Load and configure the SunPKCS11 provider
            Provider p = Security.getProvider("SunPKCS11");
            p = p.configure(configPath);
            
            // Add to system providers so it can be found by name "SunPKCS11-SoftHSM"
            Security.addProvider(p);

            System.out.println("SoftHSM Provider registered: " + p.getName());
            return p;
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize SoftHSM Provider. Check your pkcs11.cfg file.", e);
        }
    }
}