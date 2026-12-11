// ============================================================
// Fichier : backend/src/test/java/com/foodprice/service/FileStorageServiceTest.java
// Étape   : P0 – Sécurité uploads
// Rôle    : Tests détection magic bytes JPEG/PNG/WebP
// ============================================================
package com.foodprice.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FileStorageServiceTest {

    @Test
    void should_detect_jpeg_magic() {
        byte[] jpeg = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        assertThat(FileStorageService.detectImageContentType(jpeg)).isEqualTo("image/jpeg");
    }

    @Test
    void should_detect_png_magic() {
        byte[] png = new byte[]{
                (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
                0x00, 0x00, 0x00, 0x00
        };
        assertThat(FileStorageService.detectImageContentType(png)).isEqualTo("image/png");
    }

    @Test
    void should_detect_webp_magic() {
        byte[] webp = new byte[]{
                'R', 'I', 'F', 'F', 0x10, 0x00, 0x00, 0x00,
                'W', 'E', 'B', 'P'
        };
        assertThat(FileStorageService.detectImageContentType(webp)).isEqualTo("image/webp");
    }

    @Test
    void should_reject_unknown_bytes() {
        byte[] junk = new byte[16];
        assertThat(FileStorageService.detectImageContentType(junk)).isNull();
        assertThat(FileStorageService.detectImageContentType(null)).isNull();
        assertThat(FileStorageService.detectImageContentType(new byte[]{1, 2, 3})).isNull();
    }
}
