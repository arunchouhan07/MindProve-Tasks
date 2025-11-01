package com.example.mindprove.services;

import com.example.mindprove.response.FileUploadResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class FileStorageService {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${file.max-size:5242880}") // 5MB default
    private long maxFileSize;

    private Path fileStorageLocation;

    private static final Set<String> ALLOWED_MIME_TYPES = new HashSet<>(Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp", "application/pdf"
    ));

    private static final Map<String, String> EXTENSION_MAP = new HashMap<String, String>() {{
        put("image/jpeg", ".jpg");
        put("image/png", ".png");
        put("image/gif", ".gif");
        put("image/webp", ".webp");
        put("application/pdf", ".pdf");
    }};

    @PostConstruct
    public void init() {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();

        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception e) {
            throw new RuntimeException("Could not create upload directory!", e);
        }
    }

    public FileUploadResponse storeFile(MultipartFile file) throws IOException {
        // Validate file size
        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException(
                    "File size exceeds maximum limit of " + (maxFileSize / (1024 * 1024)) + "MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType)) {
            throw new IllegalArgumentException(
                    "Invalid file type. Only images (JPEG, PNG, GIF, WEBP) and PDF files are allowed");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = EXTENSION_MAP.get(contentType);
        String uniqueFilename = UUID.randomUUID().toString() + extension;

        if (originalFilename != null &&
                (originalFilename.contains("..") || originalFilename.contains("/") ||
                        originalFilename.contains("\\"))) {
            throw new IllegalArgumentException("Invalid filename");
        }

        Path targetLocation = this.fileStorageLocation.resolve(uniqueFilename);
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        return FileUploadResponse.builder()
                .filename(uniqueFilename)
                .originalName(originalFilename)
                .size(file.getSize())
                .contentType(contentType)
                .uploadDate(LocalDateTime.now())
                .build();
    }

    public Resource loadFileAsResource(String filename) throws IOException {
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            throw new IllegalArgumentException("Invalid filename");
        }

        Path filePath = this.fileStorageLocation.resolve(filename).normalize();
        Resource resource = new UrlResource(filePath.toUri());

        if (resource.exists() && resource.isReadable()) {
            return resource;
        } else {
            throw new IOException("File not found: " + filename);
        }
    }

    public String getContentType(String filename) {
        String extension = filename.substring(filename.lastIndexOf(".")).toLowerCase();

        Map<String, String> contentTypes = new HashMap<String, String>() {{
            put(".jpg", "image/jpeg");
            put(".jpeg", "image/jpeg");
            put(".png", "image/png");
            put(".gif", "image/gif");
            put(".webp", "image/webp");
            put(".pdf", "application/pdf");
        }};

        return contentTypes.getOrDefault(extension, "application/octet-stream");
    }
}