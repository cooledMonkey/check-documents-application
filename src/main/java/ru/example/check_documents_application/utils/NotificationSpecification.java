package ru.example.check_documents_application.utils;

import org.springframework.data.jpa.domain.Specification;
import ru.example.check_documents_application.model.Document;
import ru.example.check_documents_application.model.Notification;

public class NotificationSpecification {
    public static Specification<Notification> isRead(Boolean isRead) {
        return (root, query, cb) ->
                isRead == null ? null : cb.equal(root.get("issRead"), isRead);
    }
    public static Specification<Notification> getByUser(Long userId) {
        return (root, query, cb) ->
                userId == null ? null : cb.equal(root.get("user").get("id"), userId);
    }
}
