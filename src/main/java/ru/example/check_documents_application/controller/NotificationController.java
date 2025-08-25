package ru.example.check_documents_application.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.example.check_documents_application.dto.DocumentHistoryResponse;
import ru.example.check_documents_application.dto.HistoryItem;
import ru.example.check_documents_application.dto.NotificationItem;
import ru.example.check_documents_application.dto.NotificationResponse;
import ru.example.check_documents_application.model.Notification;
import ru.example.check_documents_application.service.impl.NotificationService;
import ru.example.check_documents_application.service.impl.UserServiceImpl;

@RestController
@RequestMapping("/v1/notifications")
public class NotificationController {
    @Autowired
    NotificationService notificationService;
    @Autowired
    UserServiceImpl userService;

    @SecurityRequirement(name = "BearerAuth")
    @Tag(name = "Уведомления", description = "Системные оповещения")
    @Operation(summary = "Получение уведомлений")
    @GetMapping(value = "")
    @ApiResponse(responseCode = "200", description = "Список уведомлений", content = {@Content(mediaType = "application/json",
            schema = @Schema(implementation = NotificationResponse.class))})
    @ApiResponse(responseCode = "401", description = "Требуется аутентификация", content = {@Content()})
    public ResponseEntity<NotificationResponse> getNotifications(
            @Parameter(description = "Фильтр по прочитанным/непрочитанным уведомлениям, если не указать то вернутся все ")
            @RequestParam(value = "is_read", required = false)Boolean isRead,
            @Parameter(description = "Количество уведомлений")
            @Schema(defaultValue = "20")
            @RequestParam(value = "limit", required = false) Integer limit){
        Page<Notification> notifications = notificationService.getUnreadNotificationsByUser(userService.getCurrentUser(),
                isRead, limit);
        NotificationResponse notificationResponse = new NotificationResponse();
        notifications.getContent().forEach(x -> notificationResponse.getNotifications().add(new NotificationItem(x)));
        return ResponseEntity.ok(notificationResponse);
    }
}
