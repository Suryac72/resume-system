package com.java.resumesystemservices.services;

import org.springframework.stereotype.Service;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

@Service
public class SqsService {
    private final SqsClient sqs = SqsClient.create();
    private final String queueUrl = "https://sqs.ap-south-1.amazonaws.com/779585062598/ResumeSystemStack-ResumeQueue192FCAF5-KcWG1bRcuunA";

    public void sendMessage(String message) {
        sqs.sendMessage(SendMessageRequest.builder()
                .queueUrl(queueUrl)
                .messageBody(message)
                .build());
    }
}

