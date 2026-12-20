package dev.mihiratrey.documind.infrastructure.aws;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;
import static org.mockito.Mockito.verify;

import io.awspring.cloud.sqs.operations.SendResult;
import io.awspring.cloud.sqs.operations.SqsOperations;
import io.awspring.cloud.sqs.operations.SqsSendOptions;
import java.util.UUID;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class SqsMessagingServiceTest {

    private static final String QUEUE = "documind-document-processing";

    private SqsOperations sqsOperations;
    private SqsMessagingService service;

    @BeforeEach
    void setUp() {
        sqsOperations = mock(SqsOperations.class);
        AwsProperties properties = new AwsProperties(
                new AwsProperties.S3("documind-documents"),
                new AwsProperties.Sqs(QUEUE),
                new AwsProperties.Bootstrap(true));
        service = new SqsMessagingService(sqsOperations, properties);
    }

    @Test
    void sendsDocumentProcessingMessageToConfiguredQueue() {
        var message = new DocumentProcessingMessage("doc-1", "docs/doc-1.pdf", "application/pdf");
        SendResult<DocumentProcessingMessage> expected = new SendResult<>(
                UUID.randomUUID(), QUEUE, null, java.util.Map.of());
        doReturn(expected).when(sqsOperations).send(any());

        SendResult<DocumentProcessingMessage> result = service.sendDocumentForProcessing(message);

        assertThat(result).isSameAs(expected);
        ArgumentCaptor<Consumer<SqsSendOptions<DocumentProcessingMessage>>> captor = ArgumentCaptor.forClass(Consumer.class);
        verify(sqsOperations).send(captor.capture());

        SqsSendOptions<DocumentProcessingMessage> options = mock(SqsSendOptions.class, withSettings().defaultAnswer(RETURNS_SELF));
        captor.getValue().accept(options);
        verify(options).queue(QUEUE);
        verify(options).payload(message);
    }
}
