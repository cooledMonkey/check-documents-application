package ru.example.check_documents_application.exception;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import io.swagger.v3.oas.annotations.Hidden;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.example.check_documents_application.dto.ExceptionResponse;
import ru.example.check_documents_application.dto.UploadDocumentsValidationResponse;
import ru.example.check_documents_application.dto.UserLockedResponse;

import java.time.LocalDateTime;

@Hidden
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ExceptionResponse> handleException(BadCredentialsException e) {
        ExceptionResponse response = new ExceptionResponse("Неверные учетные данные");
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }
    @ExceptionHandler(UserBlockedException.class)
    public ResponseEntity<UserLockedResponse> handleException(UserBlockedException e) {
        UserLockedResponse userLockedResponse = new UserLockedResponse();
        userLockedResponse.setLockedUntil(LocalDateTime.now().plusHours(1L));
        return new ResponseEntity<>(userLockedResponse, HttpStatus.LOCKED);
    }
    @ExceptionHandler(VerifyJobNotPending.class)
    public ResponseEntity<ExceptionResponse> handleException(VerifyJobNotPending e) {
        ExceptionResponse response = new ExceptionResponse("Невозможно отправить одну из задач или нескольно в работу," +
                "потому что они не в состоянии ожидания");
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
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ExceptionResponse> handleException(UsernameNotFoundException e) {
        ExceptionResponse response = new ExceptionResponse("Неверные учетные данные");
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }
    @ExceptionHandler(DocumentNotFoundException.class)
    public ResponseEntity<ExceptionResponse> handleException(DocumentNotFoundException e) {
        ExceptionResponse response = new ExceptionResponse("Документ не найден");
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ExceptionResponse> handleException(UserNotFoundException e) {
        ExceptionResponse response = new ExceptionResponse("Пользователь не найден");
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
    @ExceptionHandler(VerificationJobNotFoundException.class)
    public ResponseEntity<ExceptionResponse> handleException(VerificationJobNotFoundException e) {
        ExceptionResponse response = new ExceptionResponse("Задача обработки документа не найдена");
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }
    @ExceptionHandler(NotAuthorizedException.class)
    public ResponseEntity<ExceptionResponse> handleException(NotAuthorizedException e) {
        ExceptionResponse response = new ExceptionResponse(e.getMessage());
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }
    @ExceptionHandler(NotSupportedContentFile.class)
    public ResponseEntity<ExceptionResponse> handleException(NotSupportedContentFile e) {
        ExceptionResponse response = new ExceptionResponse(e.getMessage());
        return new ResponseEntity<>(response, HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }
    @ExceptionHandler(UserAlreadyExists.class)
    public ResponseEntity<ExceptionResponse> handleException(UserAlreadyExists e) {
        ExceptionResponse response = new ExceptionResponse("Пользователь с таким email уже существует");
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(UploadDocumentValidationException.class)
    public ResponseEntity<UploadDocumentsValidationResponse> handleValidationExceptions(UploadDocumentValidationException e) {
        return ResponseEntity.badRequest().body(e.getUploadDocumentsValidationResponse());
    }
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ExceptionResponse> handleException(BadRequestException e) {
        ExceptionResponse response = new ExceptionResponse(e.getMessage());
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(AccessDeniedToDocument.class)
    public ResponseEntity<ExceptionResponse> handleException(AccessDeniedToDocument e) {
        ExceptionResponse response = new ExceptionResponse(e.getMessage());
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }
    @ExceptionHandler(Throwable.class)
    public ResponseEntity<ExceptionResponse> handleException(Throwable e) {
        ExceptionResponse response = new ExceptionResponse("Непредвиденная ошибка");
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
