package com.tuanstran.tenant_management.controller;

import java.text.ParseException;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nimbusds.jose.JOSEException;
import com.tuanstran.tenant_management.dto.request.AuthenticationRequest;
import com.tuanstran.tenant_management.dto.request.IntrospectRequest;
import com.tuanstran.tenant_management.dto.request.LogOutRequest;
import com.tuanstran.tenant_management.dto.request.RefreshTokenRequest;
import com.tuanstran.tenant_management.dto.response.ApiResponse;
import com.tuanstran.tenant_management.dto.response.AuthenticationResponse;
import com.tuanstran.tenant_management.dto.response.IntrospectResponse;
import com.tuanstran.tenant_management.dto.response.RefreshTokenResponse;
import com.tuanstran.tenant_management.services.AuthenticationService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationController {

    AuthenticationService authenticationService;

    @PostMapping("/log-in")
    ApiResponse<AuthenticationResponse> login(@RequestBody AuthenticationRequest request) {
        return ApiResponse.<AuthenticationResponse>builder()
                .code(200)
                .result(authenticationService.logIn(request))
                .build();
    }

    @PostMapping("/introspect")
    ApiResponse<IntrospectResponse> introspect(@RequestBody IntrospectRequest request)
            throws JOSEException, ParseException {
        return ApiResponse.<IntrospectResponse>builder()
                .code(200)
                .result(authenticationService.introspect(request))
                .build();
    }

    @PostMapping("/refresh-token")
    ApiResponse<RefreshTokenResponse> refreshToken(@RequestBody RefreshTokenRequest request)
            throws JOSEException, ParseException {
        return ApiResponse.<RefreshTokenResponse>builder()
                .code(201)
                .result(authenticationService.refreshToken(request))
                .build();
    }

    @PostMapping("/log-out")
    ApiResponse<String> logOut(@RequestBody LogOutRequest request) throws JOSEException, ParseException {
        authenticationService.logOut(request);
        return ApiResponse.<String>builder()
                .code(200)
                .result("Logged out.")
                .build();
    }
}
