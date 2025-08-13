package ru.example.check_documents_application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JwtAuthenticationResponse {
    @Schema(example = "UzI1NiJ9eyJwYXNzd29yZCI6IiQyYSQxMCQyUmlFTjBwZThlV2RQTC5LTnZMdUlDcGLCJlbWFpbCI6ImhlbGxvMU")
    private String token;
}
