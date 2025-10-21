package com.example.ojt_prj.presantation.controller;

import com.example.ojt_prj.domain.document.component.FileMetadata;
import com.example.ojt_prj.presantation.dto.FileUploadResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value; // ✅ THÊM IMPORT
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
// Bỏ import ServletUriComponentsBuilder vì không dùng nữa

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/files")
@Slf4j
public class FileController {

    private final Path rootLocation = Paths.get(System.getProperty("user.dir"));

    // ✅ THÊM DÒNG NÀY: Tiêm giá trị từ application.properties vào
    @Value("${app.server.address}")
    private String serverAddress;

    private static final List<String> ALLOWED_DOCUMENT_TYPES = Arrays.asList(
            "application/pdf", "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document", // .docx
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", // .xlsx
            "application/zip"
    );

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Please select a file to upload.");
        }

        try {
            String originalFileName = file.getOriginalFilename();
            String contentType = file.getContentType();
            long fileSize = file.getSize();

            Path subDir;
            if (contentType != null && contentType.startsWith("image/")) {
                subDir = Paths.get("uploads", "images");
            } else if (contentType != null && contentType.startsWith("audio/")) {
                subDir = Paths.get("uploads", "audio");
            } else if (ALLOWED_DOCUMENT_TYPES.contains(contentType)) {
                subDir = Paths.get("uploads", "documents");
            } else {
                log.warn("Upload rejected: Unsupported file type '{}'", contentType);
                return ResponseEntity.badRequest().body("Unsupported file type: " + contentType);
            }

            Path uploadPath = rootLocation.resolve(subDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String fileExtension = "";
            if (originalFileName != null && originalFileName.contains(".")) {
                fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
            }
            String newFileName = UUID.randomUUID().toString() + fileExtension;

            Path destinationFile = uploadPath.resolve(newFileName).normalize().toAbsolutePath();
            file.transferTo(destinationFile);
            log.info("Saved file to: {}", destinationFile);

            // ✅ SỬA ĐỔI LOGIC TẠO URL:
            // Xây dựng URL bằng địa chỉ IP đã cấu hình
            String path = "/" + subDir.toString().replace(File.separator, "/") + "/" + newFileName;
            String fileDownloadUri = serverAddress + path;

            log.info("Generated file URL: {}", fileDownloadUri);

            FileMetadata metadata = new FileMetadata(originalFileName, fileSize, contentType);
            FileUploadResponse response = new FileUploadResponse(fileDownloadUri, metadata);

            return ResponseEntity.ok(response);

        } catch (IOException e) {
            log.error("Failed to store file", e);
            return ResponseEntity.status(500).body("Failed to upload file: " + e.getMessage());
        }
    }
}

