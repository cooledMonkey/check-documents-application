package ru.example.check_documents_application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VerificationTask {
    private String taskId;
    private byte[] files;  // Байты файлов (не сохраняем на диск)
    private String fileNames;
}
