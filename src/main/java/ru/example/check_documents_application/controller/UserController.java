package ru.example.check_documents_application.controller;

import io.minio.errors.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.example.check_documents_application.dto.JwtAuthenticationResponse;
import ru.example.check_documents_application.dto.LoginRequest;
import ru.example.check_documents_application.dto.RegistrationRequest;
import ru.example.check_documents_application.service.impl.AuthenticationService;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Работа с пользователем")
public class UserController {
    @Autowired
    private final AuthenticationService authenticationService;

    @PostMapping("/registration")
    @Operation(summary = "Регистрация пользователя")
    public JwtAuthenticationResponse signUp(@RequestBody @Valid RegistrationRequest request) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        return authenticationService.signUp(request);
    }

    @PostMapping("/login")
    @Operation(summary = "Вход пользователя")
    public JwtAuthenticationResponse signIn(@RequestBody @Valid LoginRequest request) {
        return authenticationService.signIn(request);
    }
}
