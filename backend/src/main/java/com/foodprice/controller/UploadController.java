package com.foodprice.controller;

import com.foodprice.common.ApiResponse;
import com.foodprice.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/uploads")
@RequiredArgsConstructor
@Tag(name = "Uploads", description = "Téléversement de fichiers (photos de preuve)")
public class UploadController {

    private final FileStorageService fileStorageService;

    @PostMapping(value = "/price-photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Téléverser une photo de preuve pour un relevé de prix")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadPricePhoto(
            @RequestPart("file") MultipartFile file
    ) {
        String url = fileStorageService.storePricePhoto(file);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("url", url)));
    }
}
