package dev.mihiratrey.documind.infrastructure.aws;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.awspring.cloud.s3.S3Operations;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.CreateQueueRequest;
import software.amazon.awssdk.services.sqs.model.CreateQueueResponse;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlResponse;
import software.amazon.awssdk.services.sqs.model.QueueDoesNotExistException;

class LocalStackResourceInitializerTest {

    private static final String BUCKET = "documind-documents";
    private static final String QUEUE = "documind-document-processing";

    private S3Operations s3Operations;
    private SqsAsyncClient sqsAsyncClient;
    private LocalStackResourceInitializer initializer;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        s3Operations = mock(S3Operations.class);
        sqsAsyncClient = mock(SqsAsyncClient.class);
        AwsProperties properties = new AwsProperties(
                new AwsProperties.S3(BUCKET),
                new AwsProperties.Sqs(QUEUE),
                new AwsProperties.Bootstrap(true));
        initializer = new LocalStackResourceInitializer(s3Operations, sqsAsyncClient, properties);
    }

    @Test
    @SuppressWarnings("unchecked")
    void createsBucketAndQueueWhenMissing() {
        when(s3Operations.bucketExists(BUCKET)).thenReturn(false);
        when(sqsAsyncClient.getQueueUrl(any(GetQueueUrlRequest.class)))
                .thenReturn(CompletableFuture.failedFuture(QueueDoesNotExistException.builder().build()));
        when(sqsAsyncClient.createQueue(any(Consumer.class)))
                .thenReturn(CompletableFuture.completedFuture(
                        CreateQueueResponse.builder().queueUrl("http://localhost:4566/000000000000/" + QUEUE).build()));

        initializer.run(null);

        verify(s3Operations).createBucket(BUCKET);
        verify(sqsAsyncClient).createQueue(any(Consumer.class));
    }

    @Test
    @SuppressWarnings("unchecked")
    void doesNotRecreateExistingBucketAndQueue() {
        when(s3Operations.bucketExists(BUCKET)).thenReturn(true);
        when(sqsAsyncClient.getQueueUrl(any(GetQueueUrlRequest.class)))
                .thenReturn(CompletableFuture.completedFuture(
                        GetQueueUrlResponse.builder().queueUrl("http://localhost:4566/000000000000/" + QUEUE).build()));

        initializer.run(null);

        verify(s3Operations, never()).createBucket(any());
        verify(sqsAsyncClient, never()).createQueue(any(Consumer.class));
    }

    @Test
    @SuppressWarnings("unchecked")
    void propagatesUnexpectedQueueLookupErrors() {
        when(s3Operations.bucketExists(BUCKET)).thenReturn(true);
        when(sqsAsyncClient.getQueueUrl(any(GetQueueUrlRequest.class)))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("connection refused")));

        assertThatThrownBy(() -> initializer.run(null))
                .isInstanceOf(CompletionException.class)
                .hasCauseInstanceOf(IllegalStateException.class)
                .hasMessageContaining("connection refused");
        verify(sqsAsyncClient, never()).createQueue(any(Consumer.class));
    }
}
