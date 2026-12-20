package dev.mihiratrey.documind.infrastructure.aws;

import io.awspring.cloud.sqs.operations.SendResult;
import org.springframework.stereotype.Component;

@Component
public class DocumentProcessingPublisher {

    private final SqsMessagingService sqsMessagingService;

    public DocumentProcessingPublisher(SqsMessagingService sqsMessagingService) {
        this.sqsMessagingService = sqsMessagingService;
    }

    public SendResult<DocumentProcessingMessage> publish(DocumentProcessingMessage message) {
        return sqsMessagingService.sendDocumentForProcessing(message);
    }
}
