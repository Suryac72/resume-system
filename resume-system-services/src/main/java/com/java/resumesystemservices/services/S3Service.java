package com.java.resumesystemservices.services;

import java.io.File;
import java.io.IOException;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
public class S3Service {
     private final S3Client s3Client;
    private final String bucketName = "resumesystemstack-resumebucketd07ccf44-rutx3vjckpib";

    public S3Service(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    public String uploadFile(MultipartFile file) throws IOException {
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(file.getOriginalFilename())
                .build();

        s3Client.putObject(putObjectRequest, RequestBody.fromBytes(file.getBytes()));

        return "File uploaded successfully: " + file.getOriginalFilename();
    }

    public void downloadFile(String key, File destFile) {
        s3Client.getObject(GetObjectRequest.builder().bucket(bucketName).key(key).build(),
                destFile.toPath());
    }
}

