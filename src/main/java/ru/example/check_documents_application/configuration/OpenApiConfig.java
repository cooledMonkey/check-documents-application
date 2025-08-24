package ru.example.check_documents_application.configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;

@OpenAPIDefinition(info = @Info(
        title = "Сервис проверки ЭТК",
        description = "Публичное API для работы с электронными трудовыми книжками",
        contact = @Contact(name = "Техническая поддержка", email = "support@ds-checker.ru")),
        servers = @Server(description = "Публичное API", url = "http://localhost:8080"))
@SecurityScheme(
        name = "BearerAuth",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "BearerAuth",
        scheme = "bearer"
)
public class OpenApiConfig {

}
