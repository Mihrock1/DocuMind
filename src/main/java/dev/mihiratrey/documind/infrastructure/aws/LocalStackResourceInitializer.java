package dev.mihiratrey.documind.infrastructure.aws;

import io.awspring.cloud.s3.S3Operations;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.QueueDoesNotExistException;

@Component
@ConditionalOnProperty(prefix = "documind.aws.bootstrap", name = "enabled", havingValue = "true", matchIfMissing = true)
public class LocalStackResourceInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(LocalStackResourceInitializer.class);

    private final S3Operations s3Operations;
    private final SqsAsyncClient sqsAsyncClient;
    private final AwsProperties properties;

    public LocalStackResourceInitializer(S3Operations s3Operations, SqsAsyncClient sqsAsyncClient,
            AwsProperties properties) {
        this.s3Operations = s3Operations;
        this.sqsAsyncClient = sqsAsyncClient;
        this.properties = properties;
    }

    @Override
    public void run(ApplicationArguments args) {
        createBucketIfMissing();
        createQueueIfMissing();
    }

    private void createBucketIfMissing() {
        String bucket = properties.s3().bucket();
        if (s3Operations.bucketExists(bucket)) {
            log.info("S3 bucket '{}' already exists", bucket);
            return;
        }
        s3Operations.createBucket(bucket);
        log.info("Created S3 bucket '{}'", bucket);
    }

    private void createQueueIfMissing() {
        String queueName = properties.sqs().documentProcessingQueue();
        try {
            String queueUrl = sqsAsyncClient.getQueueUrl(GetQueueUrlRequest.builder().queueName(queueName).build())
                    .join()
                    .queueUrl();
            log.info("SQS queue '{}' already exists at {}", queueName, queueUrl);
        } catch (Exception ex) {
            if (!isQueueNotFound(ex)) {
                throw ex;
            }
            String queueUrl = sqsAsyncClient.createQueue(builder -> builder.queueName(queueName))
                    .join()
                    .queueUrl();
            log.info("Created SQS queue '{}' at {}", queueName, queueUrl);
        }
    }

    private boolean isQueueNotFound(Throwable ex) {
        Throwable cause = ex;
        while (cause != null) {
            if (cause instanceof QueueDoesNotExistException) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }
}
