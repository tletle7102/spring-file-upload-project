package com.example.fileupload.service;

import com.example.fileupload.model.dto.FileResponseDTO;
import com.example.fileupload.model.entity.FileEntity;
import com.example.fileupload.repository.FileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;


@Service
@Transactional(readOnly = true)
public class FileService {

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "gif", "webp");
    private static final List<String> ALLOWED_MIME_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp"
    );

    private final FileRepository fileRepository;
    private final Path uploadPath;

    public FileService(FileRepository fileRepository,
                       @Value("${file.upload-dir}") String uploadDir) {
        this.fileRepository = fileRepository;
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        createUploadDirectory();
    }

    private void createUploadDirectory() {
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new RuntimeException("업로드 디렉토리를 생성할 수 없습니다: " + uploadPath, e);
        }
    }

    @Transactional
    public FileResponseDTO uploadFile(MultipartFile file) {
        validateFile(file);

        String originalName = file.getOriginalFilename();
        String extension = getExtension(originalName);
        String storedName = UUID.randomUUID().toString() + "." + extension;

        Path targetPath = uploadPath.resolve(storedName);
        try {
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("파일 저장 중 오류가 발생했습니다: " + e.getMessage(), e);
        }

        FileEntity fileEntity = new FileEntity(
                originalName,
                storedName,
                targetPath.toString(),
                file.getContentType(),
                file.getSize()
        );
        fileRepository.save(fileEntity);

        return new FileResponseDTO(fileEntity);
    }

    public Resource downloadFile(Long fileId) {
        FileEntity fileEntity = fileRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("파일을 찾을 수 없습니다: id=" + fileId));

        try {
            Path filePath = Paths.get(fileEntity.getFilePath());
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("파일을 읽을 수 없습니다: " + fileEntity.getStoredName());
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("잘못된 파일 경로입니다: " + fileEntity.getFilePath(), e);
        }
    }

    public FileResponseDTO getFileInfo(Long fileId) {
        FileEntity fileEntity = fileRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("파일을 찾을 수 없습니다: id=" + fileId));
        return new FileResponseDTO(fileEntity);
    }

    public List<FileResponseDTO> getAllFiles() {
        return fileRepository.findAll().stream()
                .map(FileResponseDTO::new)
                .toList();
    }

    @Transactional
    public void deleteFile(Long fileId) {
        FileEntity fileEntity = fileRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("파일을 찾을 수 없습니다: id=" + fileId));

        try {
            Path filePath = Paths.get(fileEntity.getFilePath());
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            // 물리적 파일 삭제 실패는 로그만 남기고 진행
        }

        fileRepository.delete(fileEntity);
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("파일이 비어있습니다");
        }

        String originalName = file.getOriginalFilename();
        String extension = getExtension(originalName).toLowerCase();
        String contentType = file.getContentType();

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException(
                    "허용되지 않은 파일 형식입니다. 허용된 형식: " + String.join(", ", ALLOWED_EXTENSIONS));
        }

        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("허용되지 않은 파일 형식입니다. 이미지 파일만 업로드 가능합니다");
        }
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }
}
