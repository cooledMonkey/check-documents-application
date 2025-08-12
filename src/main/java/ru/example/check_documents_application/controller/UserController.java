package ru.example.check_documents_application.controller;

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

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class UserController {
    @Autowired
    private final AuthenticationService authenticationService;

    @PostMapping("/registration")
    public JwtAuthenticationResponse signUp(@RequestBody @Valid RegistrationRequest request) {
        return authenticationService.signUp(request);
    }

    @PostMapping("/login")
    public JwtAuthenticationResponse signIn(@RequestBody @Valid LoginRequest request) {
        return authenticationService.signIn(request);
    }
}
