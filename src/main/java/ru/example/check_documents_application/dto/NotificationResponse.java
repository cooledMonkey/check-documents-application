package ru.example.check_documents_application.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class NotificationResponse {
    List<NotificationItem> notifications = new ArrayList<>();
}
