package dev.mihiratrey.documind.infrastructure.aws;

public record DocumentProcessingMessage(
        String documentId,
        String objectKey,
        String contentType
) {
}
