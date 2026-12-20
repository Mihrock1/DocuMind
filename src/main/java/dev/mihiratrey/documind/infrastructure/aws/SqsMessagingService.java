package dev.mihiratrey.documind.infrastructure.aws;

import io.awspring.cloud.sqs.operations.SendResult;
import io.awspring.cloud.sqs.operations.SqsOperations;
import org.springframework.stereotype.Service;

@Service
public class SqsMessagingService {

    private final SqsOperations sqsOperations;
    private final AwsProperties properties;

    public SqsMessagingService(SqsOperations sqsOperations, AwsProperties properties) {
        this.sqsOperations = sqsOperations;
        this.properties = properties;
    }

    public SendResult<DocumentProcessingMessage> sendDocumentForProcessing(DocumentProcessingMessage message) {
        return sqsOperations.send(options -> options
                .queue(properties.sqs().documentProcessingQueue())
                .payload(message));
    }
}
