package com.adi.sender_app.controller;

import com.adi.sender_app.service.KeyService;
import com.adi.sender_app.service.SignService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.Map;

@RestController
public class SendController {

    private final SignService signService;
    private final KeyService keyService;

    public SendController(SignService signService, KeyService keyService) {
        this.signService = signService;
        this.keyService = keyService;
    }

    @GetMapping("/send")
    public Map<String, String> send() throws Exception {

        String message = "hello";

        byte[] signature = signService.sign(message);

        String sigBase64 = Base64.getEncoder().encodeToString(signature);
        String pubKeyBase64 = Base64.getEncoder()
                .encodeToString(keyService.getPublicKey().getEncoded());

        return Map.of(
                "message", message,
                "signature", sigBase64,
                "publicKey", pubKeyBase64
        );
    }
}