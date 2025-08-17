package ru.example.check_documents_application.dto;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
@AllArgsConstructor
public class CheckResult{
    @Schema(example = "report.xml")
    private String fileName;
    @Schema(example = "XML подпись недействительна.")
    private String checkResult;
}