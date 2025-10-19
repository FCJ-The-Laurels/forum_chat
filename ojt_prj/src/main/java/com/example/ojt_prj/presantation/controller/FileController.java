package com.example.ojt_prj.presantation.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/files")
@Slf4j
public class FileController {

    // Xác định thư mục để lưu file upload.
    // System.getProperty("user.dir") sẽ lấy thư mục gốc của project.
    private final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads";

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Please select a file to upload.");
        }

        try {
            // Tạo thư mục 'uploads' nếu nó chưa tồn tại
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdir();
            }

            // Tạo một tên file duy nhất để tránh trùng lặp
            String originalFileName = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFileName != null && originalFileName.contains(".")) {
                fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
            }
            String newFileName = UUID.randomUUID().toString() + fileExtension;

            // Lấy đường dẫn đầy đủ và lưu file
            Path path = Paths.get(UPLOAD_DIR + File.separator + newFileName);
            Files.write(path, file.getBytes());
            log.info("Saved file to: {}", path.toString());

            // Tạo URL để client có thể truy cập file
            // Ví dụ: http://localhost:8080/uploads/ten_file_moi.jpg
            String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/uploads/")
                    .path(newFileName)
                    .toUriString();

            // Trả về URL của file đã upload
            return ResponseEntity.ok(fileDownloadUri);

        } catch (IOException e) {
            log.error("Failed to store file", e);
            return ResponseEntity.status(500).body("Failed to upload file: " + e.getMessage());
        }
    }
}
