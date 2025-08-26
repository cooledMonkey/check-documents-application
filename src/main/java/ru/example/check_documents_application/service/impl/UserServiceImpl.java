package ru.example.check_documents_application.service.impl;

import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.errors.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ru.example.check_documents_application.exception.UserAlreadyExists;
import ru.example.check_documents_application.exception.UserNotFoundException;
import ru.example.check_documents_application.model.User;
import ru.example.check_documents_application.repository.UserRepository;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserServiceImpl {
    private final UserRepository repository;

    @Autowired
    private final MinioClient minioClient;
    @Value("${bucket.name.base.minio}")
    String bucketName;

    public User save(User user) {
        return repository.save(user);
    }

    public User create(User user) throws ServerException, InsufficientDataException, ErrorResponseException,
            IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException, XmlParserException,
            InternalException {
        if (repository.existsByEmail(user.getEmail())) {
            throw new UserAlreadyExists();
        }
        user.setCreatedAt(LocalDateTime.now());
        user.setFailedLoginAttempts(0);
        user.setIsLocked(false);
        User newUser = save(user);
        minioClient.makeBucket(
                MakeBucketArgs
                        .builder()
                        .bucket(bucketName + newUser.getId().toString())
                        .build());
        return newUser;
    }

    public User getByEmail(String email) {
        return repository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
    }

    public void incLoginAttempts(String email){
        repository.incFailedLoginAttempts(email);
    }

    public void setToZeroLoginAttempts(String email){
        repository.setToZeroFailedLoginAttempts(email);
    }

    public UserDetailsService userDetailsService() {
        return this::getByEmail;
    }

    public void setLastLogin(String email){
        repository.setLastLogin(email);
    }

    public User updateUser(User user){
        if(!repository.existsByEmail(user.getEmail())){
            throw new UserNotFoundException("User not fond with email " + user.getEmail());
        }
        User newUser = repository.findByEmail(user.getEmail()).get();
        newUser.setPasswordHash(user.getPasswordHash());
        newUser.setIsLocked(user.getIsLocked());
        newUser.setFullName(user.getFullName());
        newUser.setFailedLoginAttempts(user.getFailedLoginAttempts());
        newUser.setLastLogin(user.getLastLogin());
        newUser.setLockedUntil(user.getLockedUntil());
        return repository.save(newUser);
    }

    public User getCurrentUser() {
        var username = SecurityContextHolder.getContext().getAuthentication().getName();
        return getByEmail(username);
    }

}