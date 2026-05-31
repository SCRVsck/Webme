package com.webme.voice;

import com.webme.file.FileStorageService;
import com.webme.file.FileEntity;
import com.webme.file.FileRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@Service
public class VoiceService {
    private final FileStorageService storageService;
    private final FileRepository fileRepo;

    public VoiceService(FileStorageService s, FileRepository r) {
        storageService = s; fileRepo = r;
    }

    public FileEntity uploadVoice(MultipartFile file, Long userId) throws IOException {
        String path = storageService.store(file, "voice");
        FileEntity entity = new FileEntity();
        entity.setUploaderId(userId);
        entity.setOriginalFilename(file.getOriginalFilename());
        entity.setStoredFilename(path);
        entity.setMimeType(file.getContentType());
        entity.setSizeBytes(file.getSize());
        entity.setStoragePath(path);
        return fileRepo.save(entity);
    }
}
