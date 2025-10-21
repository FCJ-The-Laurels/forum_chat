package com.example.ojt_prj.presantation.dto;

import com.example.ojt_prj.domain.document.component.FileMetadata;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadResponse {
    private String fileUrl;
    private FileMetadata metadata;
}

