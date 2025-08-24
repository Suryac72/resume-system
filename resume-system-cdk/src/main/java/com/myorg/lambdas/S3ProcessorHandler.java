package com.myorg.lambdas;


import com.amazonaws.services.lambda.runtime.events.S3Event;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;

import java.util.UUID;

public class S3ProcessorHandler implements RequestHandler<S3Event, String> {

    private final String queueUrl = System.getenv("QUEUE_URL");

    @Override
    public String handleRequest(S3Event s3event, Context context) {
        try (SqsClient sqsClient = SqsClient.builder()
                .region(Region.of(System.getenv("AWS_REGION")))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build()) {

            s3event.getRecords().forEach(record -> {
                String bucket = record.getS3().getBucket().getName();
                String key = record.getS3().getObject().getKey();

                String messageBody = "{ \"bucket\": \"" + bucket + "\", \"key\": \"" + key + "\", \"resumeId\": \"" + UUID.randomUUID() + "\" }";

                SendMessageRequest sendMsgRequest = SendMessageRequest.builder()
                        .queueUrl(queueUrl)
                        .messageBody(messageBody)
                        .build();

                sqsClient.sendMessage(sendMsgRequest);
                context.getLogger().log("Sent message to SQS: " + messageBody);
            });

            return "Success";
        } catch (Exception e) {
            context.getLogger().log("Error: " + e.getMessage());
            return "Error: " + e.getMessage();
        }
    }
}

