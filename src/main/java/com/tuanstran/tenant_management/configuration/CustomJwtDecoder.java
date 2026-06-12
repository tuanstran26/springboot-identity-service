package com.tuanstran.tenant_management.configuration;

import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import com.tuanstran.tenant_management.dto.request.IntrospectRequest;
import com.tuanstran.tenant_management.dto.response.IntrospectResponse;
import com.tuanstran.tenant_management.exception.AppException;
import com.tuanstran.tenant_management.exception.ErrorCode;
import com.tuanstran.tenant_management.services.AuthenticationService;

@Component
public class CustomJwtDecoder implements JwtDecoder {

    private final AuthenticationService authenticationService;

    private final NimbusJwtDecoder jwtDecoder;

    public CustomJwtDecoder(AuthenticationService authenticationService, @Value("${jwt.signerKey}") String signerKey) {
        this.authenticationService = authenticationService;
        SecretKeySpec secretKeySpec = new SecretKeySpec(signerKey.getBytes(), "HS512");
        this.jwtDecoder = NimbusJwtDecoder.withSecretKey(secretKeySpec).macAlgorithm(MacAlgorithm.HS512).build();
    }

    @Override
    public Jwt decode(String token) throws JwtException {
        try {
            IntrospectResponse response = authenticationService.introspect(
                    IntrospectRequest.builder().token(token).build());
            if (!response.isValid()) {
                throw new AppException(ErrorCode.UNAUTHENTICATED);
            }
        } catch (Exception e) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        return jwtDecoder.decode(token);
    }

}
