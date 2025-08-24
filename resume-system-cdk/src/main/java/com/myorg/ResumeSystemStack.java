package com.myorg;

import java.util.List;
import java.util.Map;

import com.myorg.infra.ResumeSystemStackProps;

import software.amazon.awscdk.Duration;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.services.apigateway.LambdaIntegration;
import software.amazon.awscdk.services.apigateway.RestApi;
import software.amazon.awscdk.services.lambda.Code;
import software.amazon.awscdk.services.lambda.Function;
import software.amazon.awscdk.services.lambda.Runtime;
import software.amazon.awscdk.services.lambda.eventsources.S3EventSource;
import software.amazon.awscdk.services.s3.Bucket;
import software.amazon.awscdk.services.sqs.Queue;
import software.constructs.Construct;


public class ResumeSystemStack extends Stack {
    public ResumeSystemStack(final Construct scope, final String id) {
        this(scope, id, null);
    }

    public ResumeSystemStack(final Construct scope, final String id, final ResumeSystemStackProps props) {
        super(scope, id, props);

        // 1. S3 bucket for resumes
        Bucket resumeBucket = Bucket.Builder.create(this, "ResumeBucket")
                .versioned(true)
                .build();

        // 2. SQS queue for processing
        Queue resumeQueue = Queue.Builder.create(this, "ResumeQueue")
                .visibilityTimeout(Duration.seconds(30))
                .build();

        // 3. Lambda: PresignHandler (API Gateway integration)
        Function presignLambda = Function.Builder.create(this, "PresignLambda")
                .runtime(Runtime.JAVA_17)
                .handler("com.myorg.lambdas.PresignHandler::handleRequest")
                .code(Code.fromAsset("target/cdk-lambdas.jar")) // package your lambdas jar
                .environment(Map.of(
                        "BUCKET_NAME", resumeBucket.getBucketName()
                ))
                .memorySize(512)
                .timeout(Duration.seconds(10))
                .build();

        // Grant S3 put permissions to presign Lambda
        resumeBucket.grantReadWrite(presignLambda);

        // 4. Lambda: S3ProcessorHandler
        Function s3ProcessorLambda = Function.Builder.create(this, "S3ProcessorLambda")
                .runtime(Runtime.JAVA_17)
                .handler("com.myorg.lambdas.S3ProcessorHandler::handleRequest")
                .code(Code.fromAsset("target/cdk-lambdas.jar"))
                .environment(Map.of(
                        "QUEUE_URL", resumeQueue.getQueueUrl()
                ))
                .memorySize(512)
                .timeout(Duration.seconds(20))
                .build();

        // Grant permissions
        resumeBucket.grantRead(s3ProcessorLambda);
        resumeQueue.grantSendMessages(s3ProcessorLambda);

        // 5. Connect S3 → S3Processor Lambda (event trigger)
        s3ProcessorLambda.addEventSource(S3EventSource.Builder.create(resumeBucket)
                .events(List.of(software.amazon.awscdk.services.s3.EventType.OBJECT_CREATED))
                .build());

        // 6. API Gateway for presign URL
        RestApi api = RestApi.Builder.create(this, "ResumeApi")
                .restApiName("Resume Upload Service")
                .build();

        api.getRoot().addResource("presign")
                .addMethod("GET", new LambdaIntegration(presignLambda));
    }
}
