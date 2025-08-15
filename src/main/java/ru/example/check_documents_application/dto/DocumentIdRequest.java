package ru.example.check_documents_application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@AllArgsConstructor
@Data
public class DocumentIdRequest {
    List<String> document_ids;
}
