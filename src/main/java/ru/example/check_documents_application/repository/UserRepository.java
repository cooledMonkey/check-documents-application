package ru.example.check_documents_application.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.example.check_documents_application.model.User;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long>{
    boolean existsByEmail(String email);
    Optional<User> findByEmail(String email);

    @Transactional
    @Modifying
    @Query("UPDATE User SET failedLoginAttempts = failedLoginAttempts + 1 WHERE email = ?1")
    void incFailedLoginAttempts(String email);

    @Transactional
    @Modifying
    @Query("UPDATE User u SET u.failedLoginAttempts = 0 WHERE u.email = ?1")
    void setToZeroFailedLoginAttempts(String email);

    @Transactional
    @Modifying
    @Query("UPDATE User u SET u.lastLogin = CURRENT_TIMESTAMP() WHERE u.email = ?1")
    void setLastLogin(String email);

//    @Transactional
//    @Modifying
//    @Query("UPDATE User u SET u.unlockTime = current_time() + 300 WHERE u.email = ?1")
//    void setUnlockTime(String email);

}
