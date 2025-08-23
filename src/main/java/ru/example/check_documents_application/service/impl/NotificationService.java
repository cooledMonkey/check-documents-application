package ru.example.check_documents_application.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.example.check_documents_application.model.Notification;
import ru.example.check_documents_application.model.User;
import ru.example.check_documents_application.repository.NotificationRepository;
import ru.example.check_documents_application.utils.NotificationSpecification;

import java.util.List;
import java.util.UUID;

@Service
public class NotificationService {
    @Autowired
    NotificationRepository notificationRepository;

    public Notification save(Notification notification){
        return notificationRepository.save(notification);
    }

    @Transactional
    @SuppressWarnings("removal")
    public Page<Notification> getUnreadNotificationsByUser(User user, Boolean isRead, Integer limit){
        if(limit == null){
            limit = 20;
        }
        Specification<Notification> notificationsByUser =
                Specification.where(NotificationSpecification.getByUser(user.getId()));
        Specification<Notification> isReadNotificationByUser =
                Specification.where(NotificationSpecification.isRead(isRead)).and(notificationsByUser);
        Page<Notification> notifications;
        if(isRead == null){
            notifications = notificationRepository.findAll(notificationsByUser, PageRequest.of(0, limit));
            List<Long> ids = notifications.stream().map(Notification::getId).toList();
            notificationRepository.updateIsReadByUser(true, user.getId(), ids);
            return notifications;
        }
        if(isRead){
            try{
                notifications = notificationRepository.findAll(isReadNotificationByUser,
                        PageRequest.of(0, limit));
                return notifications;
            } catch(Throwable e){
                System.out.println(e.getClass() + "  " + e.getMessage());
            }
            return null;
        }
        else {
            notifications = notificationRepository.findAll(isReadNotificationByUser, PageRequest.of(0, limit));
            List<Long> ids = notifications.stream().map(Notification::getId).toList();
            notificationRepository.updateIsReadByUser(true, user.getId(), ids);
            return notifications;
        }
    }

    public void setNotificationRelatedDocumentIdNull(UUID id){
        notificationRepository.setNullOnRelatedDocument(id);
    }
}
