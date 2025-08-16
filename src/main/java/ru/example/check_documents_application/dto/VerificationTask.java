package ru.example.check_documents_application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class VerificationTask {
    private String taskId;
    private byte[] files;
    private String fileNames;
}
