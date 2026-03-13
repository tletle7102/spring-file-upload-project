package com.example.fileupload.controller;

import com.example.fileupload.model.dto.FileResponseDTO;
import com.example.fileupload.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.awt.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Tag(name = "파일 API", description = "파일 업로드/다운로드 REST API")
@RestController
@RequestMapping("/api/files")
public class FileRestController {

    private final FileService fileService;

    public FileRestController(FileService fileService) {
        this.fileService = fileService;
    }

    @Operation(summary = "파일 업로드", description = "이미지 파일을 업로드합니다 (jpg, jpeg, png, gif, webp)")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileResponseDTO> uploadFile(
            @Parameter(description = "업로드할 이미지 파일")
            @RequestParam("file") MultipartFile file) {
        FileResponseDTO response = fileService.uploadFile(file);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "파일 다운로드", description = "파일을 다운로드합니다")
    @GetMapping("/{id}")
    public ResponseEntity<Resource> downloadFile(
            @Parameter(description = "파일 ID")
            @PathVariable Long id) {
        Resource resource = fileService.downloadFile(id);
        FileResponseDTO fileInfo = fileService.getFileInfo(id);

        String encodedFileName = URLEncoder.encode(fileInfo.getOriginalName(), StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(fileInfo.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename*=UTF-8''" + encodedFileName)
                .body(resource);

    }

    @Operation(summary = "파일 삭제", description = "파일을 삭제합니다")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFile(
            @Parameter(description = "삭제할 파일 ID")
            @PathVariable Long id) {
        fileService.deleteFile(id);
        return ResponseEntity.noContent().build();
    }
}
