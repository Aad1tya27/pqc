package com.adi.receiver_app.controller;

import com.adi.receiver_app.service.VerifyService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class VerifyController {

    private final VerifyService verifyService;

    public VerifyController(VerifyService verifyService) {
        this.verifyService = verifyService;
    }

    @PostMapping("/verify")
    public String verify(@RequestBody Map<String, String> payload) throws Exception {

        boolean valid = verifyService.verify(
            payload.get("message"),
            payload.get("signature"),
            payload.get("publicKey")
        );

        return "Signature valid: " + valid;
    }
}