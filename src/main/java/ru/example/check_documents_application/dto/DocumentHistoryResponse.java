package ru.example.check_documents_application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class DocumentHistoryResponse {
    Long total;
    Integer page;
    Integer limit;
    List<HistoryItem> items;
}

