package ru.example.check_documents_application.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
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

}