package ru.example.check_documents_application.controller;

import io.minio.errors.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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
public class UserController {
    @Autowired
    private final AuthenticationService authenticationService;
    @Autowired
    private final UserServiceImpl userService;

    @PostMapping("/auth/registration")
    @Operation(summary = "Регистрация пользователя")
    @Tag(name = "Аутентификация", description = "Управление доступом пользователей")
    public JwtAuthenticationResponse signUp(@RequestBody @Valid RegistrationRequest request) throws ServerException,
            InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException,
            InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        return authenticationService.signUp(request);
    }

    @PostMapping("/auth/login")
    @Operation(summary = "Аутентификация пользователя")
    @Tag(name = "Аутентификация", description = "Управление доступом пользователей")
    @ApiResponse(responseCode = "200", description = "Успешная аутентификация", content =
            {@Content(mediaType = "application/json", schema = @Schema(implementation = JwtAuthenticationResponse.class))})
    @ApiResponse(responseCode = "400", description = "Неверный формат запроса", content = {@Content()})
    @ApiResponse(responseCode = "401", description = "Неверные учетные данные", content = {@Content()})
    @ApiResponse(responseCode = "423", description = "Аккаунт заблокирован", content = {@Content(mediaType =
            "application/json", schema = @Schema(implementation = UserLockedResponse.class))})
    public JwtAuthenticationResponse signIn(@RequestBody @Valid LoginRequest request) {
        return authenticationService.signIn(request);
    }

    @SecurityRequirement(name = "BearerAuth")
    @PostMapping("/auth/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Выход из системы")
    @ApiResponse(responseCode = "401", description = "Требуется аутентификация", content = {@Content()})
    @Tag(name = "Аутентификация", description = "Управление доступом пользователей")
    public void logout(HttpServletRequest request) {
        authenticationService.logOut(request);
    }

    @SecurityRequirement(name = "BearerAuth")
    @PostMapping("/auth/change-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Смена пароля")
    @ApiResponse(responseCode = "204", description = "Пароль успешно изменен", content = {@Content(schema = @Schema())})
    @ApiResponse(responseCode = "400", description = "Неверный формат запроса", content = {@Content()})
    @ApiResponse(responseCode = "401", description = "Требуется аутентификация", content = {@Content()})
    @Tag(name = "Аутентификация", description = "Управление доступом пользователей")
    public void changePassword(HttpServletRequest request, @RequestBody @Valid ChangePasswordRequest changePasswordRequest) {
        authenticationService.changePassword(request, changePasswordRequest);
    }

    @SecurityRequirement(name = "BearerAuth")
    @Tag(name = "Пользователь", description = "Управление профилем")
    @GetMapping(value = "users/me")
    @ApiResponse(responseCode = "200", description = "Успешный запрос", content =
            {@Content(mediaType = "application/json", schema = @Schema(implementation = UserProfileResponse.class))})
    @ApiResponse(responseCode = "401", description = "Требуется аутентификация", content = {@Content()})
    @Operation(summary = "Информация о текущем пользователе")
    public ResponseEntity<UserProfileResponse> getUserProfile() {
        User user = userService.getCurrentUser();
        return ResponseEntity.ok(new UserProfileResponse(user.getId(), user.getEmail(), user.getFullName(),
                user.getCreatedAt()));
    }
}
