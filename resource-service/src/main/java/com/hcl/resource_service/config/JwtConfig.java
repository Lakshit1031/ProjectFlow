package com.hcl.resource_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.io.InputStream;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.interfaces.RSAPublicKey;

@Configuration
public class JwtConfig {

    @Value("${jwt.public-key}")
    private Resource publicKeyResource;

    @Value("${jwt.issuer}")
    private String issuer;

    @Bean
    public JwtDecoder jwtDecoder() throws Exception {

        CertificateFactory factory =
                CertificateFactory.getInstance("X.509");

        try (InputStream inputStream =
                     publicKeyResource.getInputStream()) {

            X509Certificate certificate =
                    (X509Certificate) factory
                            .generateCertificate(inputStream);

            RSAPublicKey publicKey =
                    (RSAPublicKey) certificate.getPublicKey();

            NimbusJwtDecoder decoder =
                    NimbusJwtDecoder
                            .withPublicKey(publicKey)
                            .build();

            decoder.setJwtValidator(
                    JwtValidators.createDefaultWithIssuer(issuer)
            );

            return decoder;
        }
    }
}