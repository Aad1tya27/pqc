package com.adi.receiver_app.service;

import org.springframework.stereotype.Service;

import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Service
public class VerifyService {

    public boolean verify(String message, String signatureBase64, String publicKeyBase64) throws Exception {

        byte[] signature = Base64.getDecoder().decode(signatureBase64);
        byte[] pubKeyBytes = Base64.getDecoder().decode(publicKeyBase64);

        KeyFactory kf = KeyFactory.getInstance("Dilithium", "BC");
        PublicKey publicKey = kf.generatePublic(new X509EncodedKeySpec(pubKeyBytes));

        Signature sig = Signature.getInstance("Dilithium", "BC");
        sig.initVerify(publicKey);
        sig.update(message.getBytes());

        return sig.verify(signature);
    }
}