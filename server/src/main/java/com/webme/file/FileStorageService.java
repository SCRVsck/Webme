package com.webme.file;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageService {
    private final Path basePath;
    private static final long MAX_SIZE = 50L * 1024 * 1024;

    public FileStorageService() throws IOException {
        this.basePath = Paths.get("./uploads").toAbsolutePath().normalize();
        Files.createDirectories(basePath.resolve("images"));
        Files.createDirectories(basePath.resolve("voice"));
        Files.createDirectories(basePath.resolve("video"));
        Files.createDirectories(basePath.resolve("files"));
    }

    public String store(MultipartFile file, String category) throws IOException {
        if (file.getSize() > MAX_SIZE) throw new IllegalArgumentException("File too large");
        String ext = "";
        String orig = file.getOriginalFilename();
        if (orig != null && orig.contains(".")) ext = orig.substring(orig.lastIndexOf('.'));
        String stored = UUID.randomUUID() + ext;
        Path dir = basePath.resolve(category);
        Files.createDirectories(dir);
        Path target = dir.resolve(stored);
        file.transferTo(target.toFile());
        return target.toString();
    }

    public Path getPath(String storagePath) { return Paths.get(storagePath); }
}
