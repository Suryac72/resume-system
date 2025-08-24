package com.java.resumesystemservices.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.java.resumesystemservices.services.LambdaService;
import com.java.resumesystemservices.services.S3Service;
import com.java.resumesystemservices.services.SesService;
import com.java.resumesystemservices.services.SqsService;

@RestController
@RequestMapping("/aws")
public class AwsController {

    private final S3Service s3Service;
    private final LambdaService lambdaService;
    private final SqsService sqsService;
    private final SesService sesService;

    public AwsController(S3Service s3Service, LambdaService lambdaService,
                         SqsService sqsService, SesService sesService) {
        this.s3Service = s3Service;
        this.lambdaService = lambdaService;
        this.sqsService = sqsService;
        this.sesService = sesService;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            String response = s3Service.uploadFile(file);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error uploading file: " + e.getMessage());
        }
    }

    @GetMapping("/lambda/invoke")
    public String invokeLambda() {
        return lambdaService.invokeLambda("ResumeSystemStack-PresignLambdaA8F6CE4C-1whBiC8UTZv7", "{}");
    }

    @PostMapping("/sqs/send")
    public String sendSqs() {
        sqsService.sendMessage("Hello SQS");
        return "Message sent!";
    }

    @PostMapping("/ses/send")
    public String sendEmail() {
        sesService.sendEmail("suryac72@gmail.com", "suryafeb082000@gmail.com", "Test Subject", "Test Body");
        return "Email sent!";
    }
}
