package com.tuanstran.tenant_management.services;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.StringJoiner;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.tuanstran.tenant_management.dto.request.AuthenticationRequest;
import com.tuanstran.tenant_management.dto.request.IntrospectRequest;
import com.tuanstran.tenant_management.dto.request.LogOutRequest;
import com.tuanstran.tenant_management.dto.request.RefreshTokenRequest;
import com.tuanstran.tenant_management.dto.response.AuthenticationResponse;
import com.tuanstran.tenant_management.dto.response.IntrospectResponse;
import com.tuanstran.tenant_management.dto.response.RefreshTokenResponse;
import com.tuanstran.tenant_management.entity.InvalidatedToken;
import com.tuanstran.tenant_management.entity.User;
import com.tuanstran.tenant_management.exception.AppException;
import com.tuanstran.tenant_management.exception.ErrorCode;
import com.tuanstran.tenant_management.repository.InvalidatedTokenRepository;
import com.tuanstran.tenant_management.repository.UserRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationService {

    private static final String TOKEN_ISSUER = "tuanstran";
    private static final String ROLE_PREFIX = "ROLE_";

    UserRepository userRepository;
    InvalidatedTokenRepository invalidatedTokenRepository;
    PasswordEncoder passwordEncoder;

    @NonFinal
    @Value("${jwt.signerKey}")
    protected String signerKey;

    @NonFinal
    @Value("${jwt.refreshTokenExpiration}")
    protected long refreshableTime;

    @NonFinal
    @Value("${jwt.expiration}")
    protected long tokenDuration;

    public AuthenticationResponse logIn(AuthenticationRequest request) {
        User user = userRepository.findUserByUsername(request.getUsername())
                .orElseThrow(() -> new AppException(ErrorCode.NO_USER_FOUND));
        boolean isAuthenticated = passwordEncoder.matches(request.getPassword(), user.getPassword());
        if (!isAuthenticated) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        return AuthenticationResponse.builder()
                .authenticated(true)
                .token(generateToken(user))
                .build();
    }

    public String generateToken(User user) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);
        JWTClaimsSet jwtClaimSet = new JWTClaimsSet.Builder()
                .subject(user.getUsername())
                .issuer(TOKEN_ISSUER)
                .issueTime(new Date())
                .expirationTime(toDate(Instant.now().plus(tokenDuration, ChronoUnit.SECONDS)))
                .jwtID(UUID.randomUUID().toString())
                .claim("scope", buildScope(user))
                .build();

        Payload payload = new Payload(jwtClaimSet.toJSONObject());

        JWSObject jwsObject = new JWSObject(header, payload);
        try {
            jwsObject.sign(new MACSigner(signerKey.getBytes()));
            return jwsObject.serialize();

        } catch (JOSEException e) {
            log.error("Cannot create token", e);
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
    }

    public SignedJWT verifyToken(String token, boolean isRefreshToken) throws JOSEException, ParseException {

        JWSVerifier verifier = new MACVerifier(signerKey.getBytes());
        SignedJWT signedJWT = SignedJWT.parse(token);
        Date expiredTime = getTokenExpiry(signedJWT, isRefreshToken);
        boolean verified = signedJWT.verify(verifier);

        if (!(verified && expiredTime.after(new Date()) && !isInvalidated(signedJWT))) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        return signedJWT;

    }

    public RefreshTokenResponse refreshToken(RefreshTokenRequest request) throws JOSEException, ParseException {
        SignedJWT jwt = verifyToken(request.getToken(), true);
        invalidateToken(jwt, true);
        String username = jwt.getJWTClaimsSet().getSubject();
        String newToken = generateToken(userRepository.findUserByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.NO_USER_FOUND)));
        return RefreshTokenResponse.builder().token(newToken).build();
    }

    public void logOut(LogOutRequest request) throws JOSEException, ParseException {
        SignedJWT signedJwt = verifyToken(request.getToken(), true);
        invalidateToken(signedJwt, true);
    }

    public IntrospectResponse introspect(IntrospectRequest request) throws JOSEException, ParseException {
        try {
            verifyToken(request.getToken(), false);
        } catch (AppException e) {
            return IntrospectResponse.builder().valid(false).build();
        }
        return IntrospectResponse.builder().valid(true).build();
    }

    private String buildScope(User user) {
        StringJoiner stringJoiner = new StringJoiner(" ");
        if (!CollectionUtils.isEmpty(user.getRoles())) {
            user.getRoles().forEach(role -> {
                stringJoiner.add(ROLE_PREFIX + role.getName());
                if (!CollectionUtils.isEmpty(role.getPermissions())) {
                    role.getPermissions().forEach(permission -> stringJoiner.add(permission.getName()));
                }
            });

        }
        return stringJoiner.toString();
    }

    private boolean isInvalidated(SignedJWT signedJWT) throws ParseException {
        return invalidatedTokenRepository.existsById(signedJWT.getJWTClaimsSet().getJWTID());
    }

    private void invalidateToken(SignedJWT signedJwt, boolean isRefreshToken) throws ParseException {
        invalidatedTokenRepository.save(InvalidatedToken.builder()
                .id(signedJwt.getJWTClaimsSet().getJWTID())
                .expiryDate(getTokenExpiry(signedJwt, isRefreshToken))
                .build());
    }

    private Date getTokenExpiry(SignedJWT signedJWT, boolean isRefreshToken) throws ParseException {
        if (isRefreshToken) {
            Instant refreshExpiry = signedJWT.getJWTClaimsSet().getIssueTime().toInstant()
                    .plus(refreshableTime, ChronoUnit.SECONDS);
            return toDate(refreshExpiry);
        }

        return signedJWT.getJWTClaimsSet().getExpirationTime();
    }

    private Date toDate(Instant instant) {
        return Date.from(instant);
    }

}
