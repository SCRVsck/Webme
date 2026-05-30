package com.webme.file;

import com.webme.user.User;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
public class FileController {
    private final FileStorageService storageService;
    private final FileRepository fileRepo;

    public FileController(FileStorageService s, FileRepository r) { storageService = s; fileRepo = r; }

    @PostMapping("/upload")
    public ResponseEntity<?> upload(@AuthenticationPrincipal User me, @RequestParam("file") MultipartFile file) throws IOException {
        String cat = file.getContentType() != null && file.getContentType().startsWith("image/") ? "images" : "files";
        String storedPath = storageService.store(file, cat);
        FileEntity entity = new FileEntity();
        entity.setUploaderId(me.getId());
        entity.setOriginalFilename(file.getOriginalFilename());
        entity.setStoredFilename(storedPath);
        entity.setMimeType(file.getContentType());
        entity.setSizeBytes(file.getSize());
        entity.setStoragePath(storedPath);
        FileEntity saved = fileRepo.save(entity);
        return ResponseEntity.ok(Map.of("id", saved.getId(), "url", "/api/files/" + saved.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> serve(@PathVariable Long id) {
        FileEntity fe = fileRepo.findById(id).orElseThrow();
        Path path = storageService.getPath(fe.getStoragePath());
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(fe.getMimeType()))
            .body(new FileSystemResource(path));
    }
}
