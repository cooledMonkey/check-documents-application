package ru.example.check_documents_application.controller;

import io.minio.errors.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.example.check_documents_application.dto.JwtAuthenticationResponse;
import ru.example.check_documents_application.dto.LoginRequest;
import ru.example.check_documents_application.dto.RegistrationRequest;
import ru.example.check_documents_application.dto.UserProfileResponse;
import ru.example.check_documents_application.model.User;
import ru.example.check_documents_application.service.impl.AuthenticationService;
import ru.example.check_documents_application.service.impl.UserServiceImpl;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1")
@Tag(name = "Работа с пользователем")
public class UserController {
    @Autowired
    private final AuthenticationService authenticationService;
    @Autowired
    private final UserServiceImpl userService;

    @PostMapping("/auth/registration")
    @Operation(summary = "Регистрация пользователя")
    public JwtAuthenticationResponse signUp(@RequestBody @Valid RegistrationRequest request) throws ServerException, InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        return authenticationService.signUp(request);
    }

    @PostMapping("/auth/login")
    @Operation(summary = "Вход пользователя")
    public JwtAuthenticationResponse signIn(@RequestBody @Valid LoginRequest request) {
        return authenticationService.signIn(request);
    }

    @GetMapping(value = "users/me")
    @Operation(summary = "Получение профиля пользователя")
    public ResponseEntity<UserProfileResponse> getUserProfile(){
        User user = userService.getCurrentUser();
        return ResponseEntity.ok(new UserProfileResponse(user.getId(), user.getEmail(), user.getFullName(),
                user.getCreatedAt()));
    }
}
