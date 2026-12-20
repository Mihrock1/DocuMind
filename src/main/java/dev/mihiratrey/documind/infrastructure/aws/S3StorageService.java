package dev.mihiratrey.documind.infrastructure.aws;

import io.awspring.cloud.s3.ObjectMetadata;
import io.awspring.cloud.s3.S3Operations;
import io.awspring.cloud.s3.S3Resource;
import java.io.InputStream;
import java.net.URL;
import java.time.Duration;
import org.springframework.stereotype.Service;

@Service
public class S3StorageService {

    private final S3Operations s3Operations;
    private final AwsProperties properties;

    public S3StorageService(S3Operations s3Operations, AwsProperties properties) {
        this.s3Operations = s3Operations;
        this.properties = properties;
    }

    public S3Resource upload(String objectKey, InputStream inputStream, String contentType) {
        ObjectMetadata metadata = ObjectMetadata.builder()
                .contentType(contentType)
                .build();
        return s3Operations.upload(properties.s3().bucket(), objectKey, inputStream, metadata);
    }

    public S3Resource download(String objectKey) {
        return s3Operations.download(properties.s3().bucket(), objectKey);
    }

    public void delete(String objectKey) {
        s3Operations.deleteObject(properties.s3().bucket(), objectKey);
    }

    public boolean exists(String objectKey) {
        return s3Operations.objectExists(properties.s3().bucket(), objectKey);
    }

    public URL createSignedGetUrl(String objectKey, Duration expiration) {
        return s3Operations.createSignedGetURL(properties.s3().bucket(), objectKey, expiration);
    }
}
