package com.foodprice.service;

import com.foodprice.config.UploadProperties;
import com.foodprice.exception.UnprocessableValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageService {

    private static final Set<String> ALLOWED = Set.of("image/jpeg", "image/png", "image/webp");

    private final UploadProperties uploadProperties;

    public String storePricePhoto(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new UnprocessableValidationException("Photo file is required", "UPLOAD_EMPTY");
        }
        if (file.getSize() > uploadProperties.maxBytes()) {
            throw new UnprocessableValidationException("Photo exceeds maximum size", "UPLOAD_TOO_LARGE");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED.contains(contentType.toLowerCase())) {
            throw new UnprocessableValidationException("Unsupported image type", "UPLOAD_INVALID_TYPE");
        }

        String ext = extensionFor(contentType);
        LocalDate today = LocalDate.now();
        Path dir = Path.of(uploadProperties.dir(), "prices", String.valueOf(today.getYear()),
                String.format("%02d", today.getMonthValue()));
        try {
            Files.createDirectories(dir);
            String filename = UUID.randomUUID() + ext;
            Path target = dir.resolve(filename).normalize();
            file.transferTo(target);
            return "/uploads/prices/" + today.getYear() + "/"
                    + String.format("%02d", today.getMonthValue()) + "/" + filename;
        } catch (IOException e) {
            throw new UnprocessableValidationException("Failed to store photo", "UPLOAD_FAILED");
        }
    }

    private static String extensionFor(String contentType) {
        return switch (contentType.toLowerCase()) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
    }
}
