package ru.example.check_documents_application.utils;

import org.springframework.data.jpa.domain.Specification;
import ru.example.check_documents_application.model.Document;

public class DocumentSpecification {
    public static Specification<Document> hasUserId(Long userId) {
        return (root, query, cb) ->
                userId == null ? null : cb.equal(root.join("user").get("id"), userId);
    }

    public static Specification<Document> hasStatus(String status) {
        return (root, query, cb) ->
                status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<Document> hasOriginalName(String originalName) {
        return (root, query, cb) ->
                originalName == null ? null : cb.like(cb.lower(root.get("originalName")),
                        "%" + originalName.toLowerCase() + "%");
    }
}
