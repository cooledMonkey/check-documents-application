package ru.example.check_documents_application.service.impl;

import io.minio.errors.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.example.check_documents_application.dto.ChangePasswordRequest;
import ru.example.check_documents_application.dto.JwtAuthenticationResponse;
import ru.example.check_documents_application.dto.LoginRequest;
import ru.example.check_documents_application.dto.RegistrationRequest;
import ru.example.check_documents_application.exception.NotAuthorizedException;
import ru.example.check_documents_application.exception.UserBlockedException;
import ru.example.check_documents_application.model.User;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String HEADER_NAME = "Authorization";
    private final UserServiceImpl userService;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public JwtAuthenticationResponse signUp(RegistrationRequest request) throws ServerException,
            InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException,
            InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        var user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .build();

        userService.create(user);

        var jwt = jwtService.generateToken(user);
        return new JwtAuthenticationResponse(jwt, 86400L);
    }

    public JwtAuthenticationResponse signIn(LoginRequest request) {
        String userEmail = request.getEmail();
        User singningUser = userService.getByEmail(userEmail);
        if (singningUser.getIsLocked() == true) {
            if (singningUser.getLockedUntil().isBefore(LocalDateTime.now())) {
                singningUser.setIsLocked(false);
                singningUser.setFailedLoginAttempts(0);
            } else {
                throw new UserBlockedException("User blocked for 1 hour");
            }
        } else if (singningUser.getFailedLoginAttempts() >= 5) {
            singningUser.setIsLocked(true);
            singningUser.setLockedUntil(LocalDateTime.now().plusMinutes(60));
            userService.updateUser(singningUser);
            throw new UserBlockedException("User blocked for 1 hour");
        }
        userService.incLoginAttempts(userEmail);
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                userEmail,
                request.getPassword()
        ));
        var user = userService
                .userDetailsService()
                .loadUserByUsername(userEmail);
        userService.setToZeroLoginAttempts(userEmail);
        userService.setLastLogin(userEmail);
        var jwt = jwtService.generateToken(user);
        return new JwtAuthenticationResponse(jwt, 86400L);
    }

    public void logOut(HttpServletRequest request) {
        if (request.getHeader(HEADER_NAME) == null) {
            throw new NotAuthorizedException();
        }
        jwtService.revokeToken(request.getHeader(HEADER_NAME).substring(BEARER_PREFIX.length()));
    }

    public void changePassword(HttpServletRequest request, ChangePasswordRequest changePasswordRequest) {
        if (request.getHeader(HEADER_NAME) == null) {
            throw new NotAuthorizedException();
        }
        User user = userService.getCurrentUser();
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                user.getEmail(),
                changePasswordRequest.getOldPassword()
        ));
        user.setPasswordHash(passwordEncoder.encode(changePasswordRequest.getNewPassword()));
        userService.updateUser(user);
        jwtService.revokeToken(request.getHeader(HEADER_NAME).substring(BEARER_PREFIX.length()));
    }
}
