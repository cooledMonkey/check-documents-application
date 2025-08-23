package ru.example.check_documents_application.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ru.example.check_documents_application.model.Document;
import ru.example.check_documents_application.model.Notification;

import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long>,
        JpaSpecificationExecutor<Notification> {
    @Query(value = "select * from notification where iss_read = false and user_id = ?1", nativeQuery = true)
    public List<Notification> getUnreadNotificationsByUser(Long userId);

    @Modifying
    @Query(value = "update notification SET iss_read = true WHERE user_id = ?1 ", nativeQuery = true)
    public void setAllNotificationsAsReadByUser(Long userId);

    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.issRead = ?1 WHERE n.user.id = ?2 AND n.id IN ?3")
    int updateIsReadByUser(Boolean isRead, Long id, List<Long> ids);
}
