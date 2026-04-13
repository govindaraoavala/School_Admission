package com.admitease.util;

import org.springframework.web.multipart.MultipartFile;
import java.util.Arrays;
import java.util.UUID;

public class FileUtil {

    public static void validateFileType(MultipartFile file, String... allowedTypes) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }
        String contentType = file.getContentType();
        if (contentType == null || Arrays.stream(allowedTypes).noneMatch(contentType::equals)) {
            throw new RuntimeException("Invalid file type. Allowed: " + String.join(", ", allowedTypes));
        }
    }

    public static void validateFileSize(MultipartFile file, long maxSizeBytes) {
        if (file != null && file.getSize() > maxSizeBytes) {
            throw new RuntimeException("File size exceeds maximum limit of " + (maxSizeBytes / (1024 * 1024)) + "MB");
        }
    }

    public static String generateUniqueFileName(String originalFileName) {
        String extension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }
        return UUID.randomUUID().toString() + extension;
    }
}
