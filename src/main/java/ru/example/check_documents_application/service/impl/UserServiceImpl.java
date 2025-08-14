package ru.example.check_documents_application.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ru.example.check_documents_application.exception.UserNotFoundException;
import ru.example.check_documents_application.model.User;
import ru.example.check_documents_application.repository.UserRepository;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserServiceImpl {
    private final UserRepository repository;

    public User save(User user) {
        return repository.save(user);
    }

    public User create(User user) {
        if (repository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Пользователь с таким email уже существует");
        }
        user.setCreatedAt(LocalDateTime.now());
        user.setFailedLoginAttempts(0);
        user.setIsLocked(false);
        return save(user);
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
        // Получение имени пользователя из контекста Spring Security
        var username = SecurityContextHolder.getContext().getAuthentication().getName();
        return getByEmail(username);
    }

}