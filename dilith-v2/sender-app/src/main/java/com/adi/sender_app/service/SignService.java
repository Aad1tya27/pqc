package com.adi.sender_app.service;

import org.springframework.stereotype.Service;

import java.security.Signature;

@Service
public class SignService {

    private final KeyService keyService;

    public SignService(KeyService keyService) {
        this.keyService = keyService;
    }

    public byte[] sign(String message) throws Exception {

        Signature sig = Signature.getInstance("Dilithium", "BC");
        sig.initSign(keyService.getPrivateKey());

        sig.update(message.getBytes());
        return sig.sign();
    }
}