package dev.mihiratrey.documind.infrastructure.aws;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.awspring.cloud.s3.ObjectMetadata;
import io.awspring.cloud.s3.S3Operations;
import io.awspring.cloud.s3.S3Resource;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class S3StorageServiceTest {

    private static final String BUCKET = "documind-documents";

    private S3Operations s3Operations;
    private S3StorageService service;

    @BeforeEach
    void setUp() {
        s3Operations = mock(S3Operations.class);
        AwsProperties properties = new AwsProperties(
                new AwsProperties.S3(BUCKET),
                new AwsProperties.Sqs("documind-document-processing"),
                new AwsProperties.Bootstrap(true));
        service = new S3StorageService(s3Operations, properties);
    }

    @Test
    void uploadsObjectWithContentTypeMetadata() {
        var input = new ByteArrayInputStream("hello".getBytes());
        S3Resource resource = mock(S3Resource.class);
        when(s3Operations.upload(eq(BUCKET), eq("docs/a.txt"), eq(input), any(ObjectMetadata.class)))
                .thenReturn(resource);

        S3Resource result = service.upload("docs/a.txt", input, "text/plain");

        assertThat(result).isSameAs(resource);
        ArgumentCaptor<ObjectMetadata> metadataCaptor = ArgumentCaptor.forClass(ObjectMetadata.class);
        verify(s3Operations).upload(eq(BUCKET), eq("docs/a.txt"), eq(input), metadataCaptor.capture());
        assertThat(metadataCaptor.getValue().getContentType()).isEqualTo("text/plain");
    }

    @Test
    void delegatesDownloadDeleteExistsAndSignedUrlToConfiguredBucket() throws Exception {
        S3Resource resource = mock(S3Resource.class);
        when(s3Operations.download(BUCKET, "docs/a.txt")).thenReturn(resource);
        when(s3Operations.objectExists(BUCKET, "docs/a.txt")).thenReturn(true);
        var url = URI.create("http://localhost:4566/documind-documents/docs/a.txt").toURL();
        when(s3Operations.createSignedGetURL(BUCKET, "docs/a.txt", Duration.ofMinutes(5))).thenReturn(url);

        assertThat(service.download("docs/a.txt")).isSameAs(resource);
        assertThat(service.exists("docs/a.txt")).isTrue();
        assertThat(service.createSignedGetUrl("docs/a.txt", Duration.ofMinutes(5))).isEqualTo(url);

        service.delete("docs/a.txt");
        verify(s3Operations).deleteObject(BUCKET, "docs/a.txt");
    }
}
