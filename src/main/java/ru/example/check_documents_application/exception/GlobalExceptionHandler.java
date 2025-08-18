package ru.example.check_documents_application.exception;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.example.check_documents_application.dto.ExceptionResponse;

@Hidden
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ExceptionResponse> handleException(BadCredentialsException e) {
        ExceptionResponse response = new ExceptionResponse(e.getMessage());
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }
    @ExceptionHandler(UserBlockedException.class)
    public ResponseEntity<ExceptionResponse> handleException(UserBlockedException e) {
        ExceptionResponse response = new ExceptionResponse(e.getMessage());
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }
    @ExceptionHandler(VerifyJobNotPending.class)
    public ResponseEntity<ExceptionResponse> handleException(VerifyJobNotPending e) {
        ExceptionResponse response = new ExceptionResponse("Невозможно отправить одну из задач в работу");
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
    @ExceptionHandler(VerificationReportNotFoundException.class)
    public ResponseEntity<ExceptionResponse> handleException(VerificationReportNotFoundException e) {
        ExceptionResponse response = new ExceptionResponse("Отчет проверки не найден");
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ExceptionResponse> handleException(ExpiredJwtException e) {
        ExceptionResponse response = new ExceptionResponse("Просроченный JWT токен");
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }
    @ExceptionHandler(SignatureException.class)
    public ResponseEntity<ExceptionResponse> handleException(SignatureException e) {
        ExceptionResponse response = new ExceptionResponse("Подпись JWT не совпадает с локально вычисленной подписью");
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }
    @ExceptionHandler(WrongOldPasswordException.class)
    public ResponseEntity<ExceptionResponse> handleException(WrongOldPasswordException e) {
        ExceptionResponse response = new ExceptionResponse("Неправильный старый пароль");
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ExceptionResponse> handleException(UsernameNotFoundException e) {
        ExceptionResponse response = new ExceptionResponse("Неправильный старый пароль");
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }
}
