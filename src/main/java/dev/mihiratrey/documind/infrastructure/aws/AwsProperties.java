package dev.mihiratrey.documind.infrastructure.aws;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "documind.aws")
public record AwsProperties(
        S3 s3,
        Sqs sqs,
        Bootstrap bootstrap
) {

    public record S3(String bucket) {
    }

    public record Sqs(String documentProcessingQueue) {
    }

    public record Bootstrap(boolean enabled) {
    }
}
