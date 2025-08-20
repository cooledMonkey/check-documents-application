package ru.example.check_documents_application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class DocumentHistoryResponse {
    @Schema(example = "100")
    Long total;
    @Schema(example = "1")
    Integer page;
    @Schema(example = "20")
    Integer limit;
    List<HistoryItem> items;
}

