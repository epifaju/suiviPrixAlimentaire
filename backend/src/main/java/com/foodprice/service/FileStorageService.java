// ============================================================
// Fichier : backend/src/main/java/com/foodprice/service/FileStorageService.java
// Étape   : P0 – Sécurité uploads (+ images produit)
// Rôle    : Stockage photos avec validation magic bytes + path confinement
// ============================================================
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
import java.util.Arrays;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageService {

    private static final Set<String> ALLOWED = Set.of("image/jpeg", "image/png", "image/webp");

    private static final byte[] JPEG_MAGIC = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG_MAGIC = {
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    };
    private static final byte[] RIFF = {'R', 'I', 'F', 'F'};
    private static final byte[] WEBP = {'W', 'E', 'B', 'P'};

    private final UploadProperties uploadProperties;

    public String storePricePhoto(MultipartFile file) {
        return storeImage(file, "prices");
    }

    /**
     * Stocke une image catalogue produit sous {@code /uploads/products/YYYY/MM/<uuid>.ext}.
     */
    public String storeProductImage(MultipartFile file) {
        return storeImage(file, "products");
    }

    private String storeImage(MultipartFile file, String categoryFolder) {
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

        final byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new UnprocessableValidationException("Failed to read photo", "UPLOAD_FAILED");
        }

        String detectedType = detectImageContentType(bytes);
        if (detectedType == null) {
            throw new UnprocessableValidationException(
                    "File content is not a valid JPEG, PNG or WebP image",
                    "UPLOAD_INVALID_MAGIC"
            );
        }
        if (!detectedType.equalsIgnoreCase(contentType)) {
            throw new UnprocessableValidationException(
                    "Content-Type does not match file magic bytes",
                    "UPLOAD_TYPE_MISMATCH"
            );
        }

        String ext = extensionFor(detectedType);
        LocalDate today = LocalDate.now();
        Path uploadRoot = Path.of(uploadProperties.dir()).toAbsolutePath().normalize();
        Path dir = uploadRoot.resolve(Path.of(
                categoryFolder,
                String.valueOf(today.getYear()),
                String.format("%02d", today.getMonthValue())
        )).normalize();

        try {
            Files.createDirectories(dir);
            String filename = UUID.randomUUID() + ext;
            Path target = dir.resolve(filename).normalize();
            assertPathUnderUploadRoot(uploadRoot, target);
            Files.write(target, bytes);
            return "/uploads/" + categoryFolder + "/" + today.getYear() + "/"
                    + String.format("%02d", today.getMonthValue()) + "/" + filename;
        } catch (IOException e) {
            throw new UnprocessableValidationException("Failed to store photo", "UPLOAD_FAILED");
        }
    }

    static String detectImageContentType(byte[] bytes) {
        if (bytes == null || bytes.length < 12) {
            return null;
        }
        if (startsWith(bytes, JPEG_MAGIC)) {
            return "image/jpeg";
        }
        if (startsWith(bytes, PNG_MAGIC)) {
            return "image/png";
        }
        if (startsWith(bytes, RIFF) && Arrays.equals(bytes, 8, 12, WEBP, 0, 4)) {
            return "image/webp";
        }
        return null;
    }

    private static boolean startsWith(byte[] data, byte[] prefix) {
        if (data.length < prefix.length) {
            return false;
        }
        for (int i = 0; i < prefix.length; i++) {
            if (data[i] != prefix[i]) {
                return false;
            }
        }
        return true;
    }

    private static void assertPathUnderUploadRoot(Path uploadRoot, Path target) {
        if (!target.startsWith(uploadRoot)) {
            throw new UnprocessableValidationException(
                    "Resolved upload path escapes upload directory",
                    "UPLOAD_PATH_TRAVERSAL"
            );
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
