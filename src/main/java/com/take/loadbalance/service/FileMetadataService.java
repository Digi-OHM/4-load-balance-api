package com.take.loadbalance.service;

import com.take.loadbalance.dto.FileDTO;
import com.take.loadbalance.entity.FileMetadataEntity;
import com.take.loadbalance.repository.FileMetadataRepository;
import com.take.loadbalance.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileMetadataService {
    private final FileMetadataRepository fileMetadataRepository;

    public String uploadFileService(MultipartFile file) {
        var lastCode = fileMetadataRepository.findTopByOrderByIdDesc()
                .map(FileMetadataEntity::getFileCode)
                .orElse("FILE000");
        String fileCode = "FILE" + String.format("%03d", Integer.parseInt(lastCode.substring(4)) + 1);
        try {
            String userHome = System.getProperty("user.home");
            Path baseDir = Paths.get(userHome, ".load-balance", "files");
            if (!Files.exists(baseDir)) {
                Files.createDirectories(baseDir);
            }

            String originalFileName = file.getOriginalFilename();
            Path filePath = baseDir.resolve(fileCode + "_" + originalFileName);

            int counter = 1;
            while (Files.exists(filePath)) {
                int dot = originalFileName.lastIndexOf('.');
                String base = (dot == -1) ? originalFileName : originalFileName.substring(0, dot);
                String ext = (dot == -1) ? "" : originalFileName.substring(dot);
                filePath = baseDir.resolve(fileCode + "_" + base + "_" + counter + ext);
                counter++;
            }
            Files.write(filePath, file.getBytes());

            FileMetadataEntity entity = new FileMetadataEntity();
            entity.setFileCode(fileCode);
            entity.setFileName(originalFileName);
            entity.setFilePath(filePath.toString());
            entity.setFileSize(file.getSize());
            entity.setFileOn(SecurityUtils.getActiveProfile());
            entity.setContentType(file.getContentType());
            entity.setBucketName(null);
            entity.setUploadedAt(LocalDateTime.now());
            entity.setUploadedBy(SecurityUtils.getCurrentUsername());
            entity.setIsDelete(0);
            fileMetadataRepository.save(entity);

            return "✅ File uploaded successfully with code: " + fileCode;

        } catch (IOException e) {
            log.error("❌ Failed to save file: ", e);
            return "❌ Failed to save file: " + e.getMessage();
        }
    }

    public Page<FileMetadataEntity> getFilePageableService(Integer page, Integer size, String searchKey){
        Pageable pageable = PageRequest.of(page, size);
        return fileMetadataRepository.searchFiles(0, SecurityUtils.getActiveProfile(), searchKey, pageable);
    }

    public Optional<FileMetadataEntity> deleteFileByCodeService(String fileCode) {
        Optional<FileMetadataEntity> optEntity = fileMetadataRepository.findByFileCodeAndIsDeleteFalse(fileCode);
        if (optEntity.isEmpty()) {
            return Optional.empty();
        }

        FileMetadataEntity existing = optEntity.get();
        existing.setIsDelete(1);
        existing.setUploadedAt(LocalDateTime.now());
        existing.setUploadedBy(SecurityUtils.getCurrentUsername());

        return Optional.of(fileMetadataRepository.save(existing));
    }

    public FileDTO openFileService(String fileCode) throws Exception {
        FileMetadataEntity file = fileMetadataRepository
                .findByFileCodeAndIsDeleteFalse(fileCode)
                .orElseThrow(() -> new Exception("File not found"));

        Path path = Paths.get(file.getFilePath());
        if (!Files.exists(path)) throw new Exception("File not found on disk");

        Resource resource = new UrlResource(path.toUri());
        String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";

        FileDTO dto = new FileDTO();
        dto.setResource(resource);
        dto.setContentType(contentType);
        dto.setFileName(file.getFileName());

        return dto;
    }

}
