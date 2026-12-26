package com.hcl.people_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.*;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyStore;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

@Configuration
public class JwtConfig {

    @Value("${jwt.issuer}")
    private String issuer;

    @Value("${jwt.keystore.path}")
    private String keystorePath;

    @Value("${jwt.keystore.password}")
    private String keystorePassword;

    @Value("${jwt.keystore.alias}")
    private String alias;

    @Bean
    public KeyPair keyPair() throws Exception {

        KeyStore keyStore = KeyStore.getInstance("PKCS12");

        char[] password = keystorePassword.toCharArray();

        try (InputStream inputStream =
                     Files.newInputStream(Path.of(keystorePath))) {

            keyStore.load(inputStream, password);
        }

        if (!keyStore.isKeyEntry(alias)) {
            throw new IllegalStateException(
                    "JWT signing key not found in keystore"
            );
        }

        RSAPrivateKey privateKey =
                (RSAPrivateKey) keyStore.getKey(alias, password);

        RSAPublicKey publicKey =
                (RSAPublicKey) keyStore
                        .getCertificate(alias)
                        .getPublicKey();

        return new KeyPair(publicKey, privateKey);
    }

    @Bean
    public JwtEncoder jwtEncoder(KeyPair keyPair) {

        return NimbusJwtEncoder.withKeyPair(
                (RSAPublicKey) keyPair.getPublic(),
                (RSAPrivateKey) keyPair.getPrivate()
        ).build();
    }

    @Bean
    public JwtDecoder jwtDecoder(KeyPair keyPair) {

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withPublicKey(
                        (RSAPublicKey) keyPair.getPublic()
                )
                .build();

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(issuer)
        );

        return decoder;
    }
}