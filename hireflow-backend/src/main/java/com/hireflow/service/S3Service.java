package com.hireflow.service;

import com.hireflow.exception.BadRequestException;
import com.hireflow.util.FileUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

/**
 * Talks to Amazon S3 for profile photo storage.
 *
 * Flow:
 *   Spring Boot → S3 (upload bytes) → returns object URL → MySQL stores URL only
 */
@Service
@RequiredArgsConstructor
public class S3Service {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket}")
    private String bucket;

    @Value("${aws.s3.region}")
    private String region;

    /**
     * Uploads the image and returns a publicly addressable object URL.
     * (Bucket/object ACL or policy must allow the intended read access.)
     */
    public String uploadImage(MultipartFile file) {
        FileUtil.validateImage(file);
        ensureBucketConfigured();

        String key = FileUtil.buildObjectKey(file);

        try {
            PutObjectRequest putRequest = PutObjectRequest.builder()
                    .bucket(bucket)
                    .key(key)
                    .contentType(file.getContentType())
                    .build();

            s3Client.putObject(putRequest, RequestBody.fromBytes(file.getBytes()));
            return generateUrl(key);
        } catch (BadRequestException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BadRequestException("Failed to upload photo to S3: " + ex.getMessage());
        }
    }

    /**
     * Deletes the S3 object referenced by a stored photo URL.
     * No-ops gracefully if the URL is blank or the key cannot be parsed.
     */
    public void deleteImage(String photoUrl) {
        if (photoUrl == null || photoUrl.isBlank()) {
            return;
        }
        ensureBucketConfigured();

        String key = extractKeyFromUrl(photoUrl);
        if (key == null) {
            return;
        }

        try {
            s3Client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(bucket)
                    .key(key)
                    .build());
        } catch (Exception ex) {
            throw new BadRequestException("Failed to delete photo from S3: " + ex.getMessage());
        }
    }

    /** Builds https://{bucket}.s3.{region}.amazonaws.com/{key} (stored in MySQL). */
    public String generateUrl(String key) {
        return "https://" + bucket + ".s3." + region + ".amazonaws.com/" + key;
    }

    /**
     * Downloads object bytes for the Flutter photo proxy.
     * Needed because private S3 URLs cannot be loaded directly in the browser.
     */
    public S3ObjectData downloadImage(String photoUrl) {
        ensureBucketConfigured();
        String key = extractKeyFromUrl(photoUrl);
        if (key == null) {
            throw new BadRequestException("Invalid photo URL stored for employee");
        }

        try {
            ResponseBytes<GetObjectResponse> objectBytes = s3Client.getObjectAsBytes(
                    GetObjectRequest.builder().bucket(bucket).key(key).build());
            String contentType = objectBytes.response().contentType();
            if (contentType == null || contentType.isBlank()) {
                contentType = guessContentType(key);
            }
            return new S3ObjectData(objectBytes.asByteArray(), contentType);
        } catch (BadRequestException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BadRequestException("Failed to download photo from S3: " + ex.getMessage());
        }
    }

    private String guessContentType(String key) {
        String lower = key.toLowerCase();
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".webp")) return "image/webp";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        return "application/octet-stream";
    }

    public record S3ObjectData(byte[] bytes, String contentType) {
    }

    private void ensureBucketConfigured() {
        if (bucket == null || bucket.isBlank()) {
            throw new BadRequestException(
                    "AWS_S3_BUCKET is not configured. Set the environment variable before uploading.");
        }
    }

    /**
     * Extracts the object key from a virtual-hosted–style S3 URL.
     */
    private String extractKeyFromUrl(String photoUrl) {
        String marker = ".amazonaws.com/";
        int idx = photoUrl.indexOf(marker);
        if (idx < 0) {
            return null;
        }
        return photoUrl.substring(idx + marker.length());
    }
}
