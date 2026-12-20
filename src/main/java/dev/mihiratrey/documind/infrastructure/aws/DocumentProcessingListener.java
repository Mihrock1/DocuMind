package dev.mihiratrey.documind.infrastructure.aws;

import io.awspring.cloud.sqs.annotation.SqsListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class DocumentProcessingListener {

    private static final Logger log = LoggerFactory.getLogger(DocumentProcessingListener.class);

    @SqsListener("${documind.aws.sqs.document-processing-queue}")
    public void onDocumentProcessingRequested(DocumentProcessingMessage message) {
        log.info("Received document processing request: documentId={}, objectKey={}, contentType={}",
                message.documentId(), message.objectKey(), message.contentType());
    }
}
