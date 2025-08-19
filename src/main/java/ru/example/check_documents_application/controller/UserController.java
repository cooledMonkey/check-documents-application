package ru.example.check_documents_application.controller;

import io.minio.errors.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.example.check_documents_application.dto.*;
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
    public JwtAuthenticationResponse signUp(@RequestBody @Valid RegistrationRequest request) throws ServerException,
            InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException,
            InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        return authenticationService.signUp(request);
    }

    @PostMapping("/auth/login")
    @Operation(summary = "Вход пользователя")
    public JwtAuthenticationResponse signIn(@RequestBody @Valid LoginRequest request) {
        return authenticationService.signIn(request);
    }

    @PostMapping("/auth/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Выход из аккаунта", description = "Происходит отзыв токена")
    public void logout(HttpServletRequest request) {
        authenticationService.logOut(request);
    }

    @PostMapping("/auth/change-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Смена пароля", description = "Происходит отзыв токена")
    public void changePassword(HttpServletRequest request, @RequestBody ChangePasswordRequest changePasswordRequest) {
        authenticationService.changePassword(request, changePasswordRequest);
    }

    @GetMapping(value = "users/me")
    @Operation(summary = "Получение профиля пользователя")
    public ResponseEntity<UserProfileResponse> getUserProfile() {
        User user = userService.getCurrentUser();
        return ResponseEntity.ok(new UserProfileResponse(user.getId(), user.getEmail(), user.getFullName(),
                user.getCreatedAt()));
    }
}
