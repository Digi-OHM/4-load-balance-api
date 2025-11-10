package com.take.loadbalance.controller;

import com.take.loadbalance.dto.FileDTO;
import com.take.loadbalance.entity.FileMetadataEntity;
import com.take.loadbalance.service.FileMetadataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/file")
public class FileMetadataController {

    private final FileMetadataService fileMetadataService;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(fileMetadataService.uploadFileService(file));
    }

    @DeleteMapping("/delete/{fileCode}")
    public ResponseEntity<String> deleteFile(@PathVariable String fileCode) {
        return fileMetadataService.deleteFileByCodeService(fileCode)
                .map(saved -> ResponseEntity.ok("File deleted with code: " + saved.getFileCode()))
                .orElseGet(() -> ResponseEntity.badRequest().body("File not found: " + fileCode));
    }

    @GetMapping("/page") // input Integer page, Integer size, String searchKey
    public ResponseEntity<Page<FileMetadataEntity>> getCategoryPageable(@RequestParam(defaultValue = "0") Integer page, @RequestParam(defaultValue = "10") Integer size, @RequestParam(required = false) String searchKey ) {
        return ResponseEntity.ok(fileMetadataService.getFilePageableService(page, size, searchKey));
    }

    @GetMapping("/open/{fileCode}")
    public ResponseEntity<Resource> openFile(@PathVariable String fileCode) throws Exception {
        FileDTO fileDTO = fileMetadataService.openFileService(fileCode);

        String fileName = fileDTO.getFileName();
        String safeFileName = fileName.replaceAll("[\\\\/:*?\"<>|]", "_");

        System.out.println("fileName: " + fileName);
        System.out.println("safeFileName: " + safeFileName);

        return ResponseEntity.ok()
                .header("Content-Disposition", "inline; filename=\"" + safeFileName + "\"")
                .header("Access-Control-Expose-Headers", "Content-Disposition") // <-- เพิ่มบรรทัดนี้
                .header("Cache-Control", "no-cache, no-store, must-revalidate")
                .header("Pragma", "no-cache")
                .header("Expires", "0")
                .contentType(MediaType.parseMediaType(fileDTO.getContentType()))
                .body(fileDTO.getResource());
    }

}
