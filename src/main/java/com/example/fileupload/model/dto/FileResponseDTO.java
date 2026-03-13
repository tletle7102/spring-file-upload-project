package com.example.fileupload.model.dto;

import com.example.fileupload.model.entity.FileEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

import java.time.LocalDateTime;

@Schema(description = "파일 응답 정보")
@Getter
public class FileResponseDTO {

    @Schema(description = "파일 ID", example = "1")
    private Long id;

    @Schema(description = "원본 파일명", example = "profile.jpg")
    private String originalName;

    @Schema(description = "저장된 파일명", example = "550e8400-e29b-41d4-a716-446655440000.jpg")
    private String storedName;

    @Schema(description = "MIME 타입", example = "image/jpeg")
    private String contentType;

    @Schema(description = "파일 크기 (bytes)", example = "102400")
    private Long fileSize;

    @Schema(description = "다운로드 URL", example = "/api/files/1")
    private String downloadUrl;

    @Schema(description = "생성일시")
    private LocalDateTime createdAt;

    public FileResponseDTO(FileEntity entity) {
        this.id = entity.getId();
        this.originalName = entity.getOriginalName();
        this.storedName = entity.getStoredName();
        this.contentType = entity.getContentType();
        this.fileSize = entity.getFileSize();
        this.downloadUrl = "/api/files/" + entity.getId();
        this.createdAt = entity.getCreatedAt();
    }
}
