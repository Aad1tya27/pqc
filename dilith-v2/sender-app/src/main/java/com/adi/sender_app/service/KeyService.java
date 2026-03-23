package com.adi.sender_app.service;

import jakarta.annotation.PostConstruct;
import org.bouncycastle.pqc.jcajce.spec.DilithiumParameterSpec;
import org.springframework.stereotype.Service;

import javax.crypto.spec.SecretKeySpec;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

@Service
public class KeyService {

    // Using v6 - if v5 returned null, it's permanently 'non-extractable' in the HSM database
    private static final String PRIV_ALIAS = "dilithium-priv-v6";
    private static final String PUB_ALIAS = "dilithium-pub-v6";
    private static final String PIN = "admin";

    private final Provider pkcs11Provider;
    private PublicKey publicKey;

    public KeyService(Provider pkcs11Provider) {
        this.pkcs11Provider = pkcs11Provider;
    }

    @PostConstruct
    public void init() {
        try {
            KeyStore ks = loadHSM();

            if (!ks.containsAlias(PRIV_ALIAS)) {
                System.out.println("No keys found at " + PRIV_ALIAS + ". Generating new pair...");
                generateAndStoreKey(ks);
            } else {
                System.out.println("Keys found. Loading...");
                loadExistingKeys(ks);
            }
        } catch (Exception e) {
            throw new RuntimeException("HSM Init Failed: " + e.getMessage(), e);
        }
    }

    private void generateAndStoreKey(KeyStore ks) throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("Dilithium", "BC");
        kpg.initialize(DilithiumParameterSpec.dilithium2);
        KeyPair kp = kpg.generateKeyPair();
        this.publicKey = kp.getPublic();

        // 1. Wrap and Store Private Key
        byte[] privBytes = kp.getPrivate().getEncoded();
        SecretKeySpec privSpec = new SecretKeySpec(privBytes, "Generic");
        KeyStore.SecretKeyEntry privEntry = new KeyStore.SecretKeyEntry(privSpec);
        ks.setEntry(PRIV_ALIAS, privEntry, new KeyStore.PasswordProtection(PIN.toCharArray()));

        // 2. Wrap and Store Public Key
        byte[] pubBytes = kp.getPublic().getEncoded();
        SecretKeySpec pubSpec = new SecretKeySpec(pubBytes, "Generic");
        KeyStore.SecretKeyEntry pubEntry = new KeyStore.SecretKeyEntry(pubSpec);
        ks.setEntry(PUB_ALIAS, pubEntry, new KeyStore.PasswordProtection(PIN.toCharArray()));
        
        // 3. IMMEDIATE VERIFICATION
        Key checkKey = ks.getKey(PRIV_ALIAS, PIN.toCharArray());
        if (checkKey.getEncoded() == null) {
            throw new RuntimeException("CRITICAL: HSM created v6 key but still refuses extraction. Check pkcs11.cfg permissions.");
        }
        
        System.out.println("SUCCESS: Dilithium v6 generated and verified as extractable.");
    }

    private void loadExistingKeys(KeyStore ks) throws Exception {
        Key pubSecret = ks.getKey(PUB_ALIAS, PIN.toCharArray());
        if (pubSecret != null && pubSecret.getEncoded() != null) {
            KeyFactory kf = KeyFactory.getInstance("Dilithium", "BC");
            this.publicKey = kf.generatePublic(new X509EncodedKeySpec(pubSecret.getEncoded()));
        }
    }

    public PrivateKey getPrivateKey() {
        try {
            KeyStore ks = loadHSM();
            Key secretKey = ks.getKey(PRIV_ALIAS, PIN.toCharArray());
            byte[] encoded = (secretKey != null) ? secretKey.getEncoded() : null;

            if (encoded == null) {
                throw new RuntimeException("HSM returned null for key bytes.");
            }

            KeyFactory kf = KeyFactory.getInstance("Dilithium", "BC");
            return kf.generatePrivate(new PKCS8EncodedKeySpec(encoded));
        } catch (Exception e) {
            throw new RuntimeException("Retrieve failed: " + e.getMessage());
        }
    }

    public PublicKey getPublicKey() {
        return this.publicKey;
    }

    private KeyStore loadHSM() throws Exception {
        KeyStore ks = KeyStore.getInstance("PKCS11", pkcs11Provider);
        ks.load(null, PIN.toCharArray());
        return ks;
    }
}