package ru.example.check_documents_application.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;
import ru.example.check_documents_application.service.impl.CheckDocumentsServiceImpl;

@RestController()
public class CheckDocumentsController {
    @Autowired
    private CheckDocumentsServiceImpl serviceCryptoPro;

    @PostMapping(value = "/verify/signatures")
    ResponseEntity<Mono<String>> sendSms(@RequestParam("file") MultipartFile[] filePartMono){
        return ResponseEntity.ok(serviceCryptoPro.sendSms(filePartMono));
    }

    @GetMapping(value = "/policy")
    ResponseEntity<String> get(){
        return serviceCryptoPro.getPolicy();
    }
}

