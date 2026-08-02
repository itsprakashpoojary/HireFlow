package com.hireflow.util;

import com.hireflow.exception.BadRequestException;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Helpers for validating and naming uploaded profile photos.
 */
public final class FileUtil {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/jpg",
            "image/png",
            "image/webp",
            "image/gif"
    );

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".jpg",
            ".jpeg",
            ".png",
            ".webp",
            ".gif"
    );

    private FileUtil() {
    }

    public static void validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Profile photo is required");
        }

        String contentType = file.getContentType();
        if (contentType != null) {
            // Browsers sometimes send "image/png; charset=..." — take the media type only
            contentType = contentType.split(";")[0].trim().toLowerCase(Locale.ROOT);
        }

        boolean typeOk = contentType != null && ALLOWED_CONTENT_TYPES.contains(contentType);
        // Flutter Web may send application/octet-stream — fall back to file extension
        boolean extensionOk = hasAllowedExtension(file.getOriginalFilename());

        if (!typeOk && !extensionOk) {
            throw new BadRequestException("Profile photo must be JPEG, PNG, WEBP, or GIF");
        }
    }

    /**
     * Builds a unique S3 object key, e.g. employees/photos/a1b2c3d4.jpg
     */
    public static String buildObjectKey(MultipartFile file) {
        String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "photo.png";
        String extension = extensionOf(original);
        if (extension.isEmpty()) {
            extension = ".png";
        }
        return "employees/photos/" + UUID.randomUUID() + extension;
    }

    private static boolean hasAllowedExtension(String filename) {
        String extension = extensionOf(filename);
        return !extension.isEmpty() && ALLOWED_EXTENSIONS.contains(extension);
    }

    private static String extensionOf(String filename) {
        if (filename == null || filename.isBlank()) {
            return "";
        }
        int dot = filename.lastIndexOf('.');
        if (dot < 0) {
            return "";
        }
        return filename.substring(dot).toLowerCase(Locale.ROOT);
    }
}
