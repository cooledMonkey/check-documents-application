package ru.example.check_documents_application.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.example.check_documents_application.dto.VerificationTask;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class KafkaProducerService {
    private final KafkaTemplate<String, VerificationTask> kafkaTemplate;

    public void sendVerificationTask(String taskId, MultipartFile files) throws IOException {
        byte[] fileBytes = files.getBytes();

        String fileNames = files.getOriginalFilename();

        VerificationTask task = new VerificationTask(taskId, fileBytes, fileNames);
        kafkaTemplate.send("verification-topic", task);
    }
}