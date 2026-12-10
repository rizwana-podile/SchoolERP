package com.scholario.validation;

import com.scholario.exception.GlobalExceptionHandler.AppException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Component
public class FileUploadValidator {
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "png", "jpg", "jpeg", "doc", "docx", "txt");
    private static final long MAX_BYTES = 10L * 1024 * 1024;

    private final Path uploadRoot;

    public FileUploadValidator(@Value("${app.upload-dir:./uploads}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public String storeValidatedFile(MultipartFile file, String subFolder) {
        if (file == null || file.isEmpty()) {
            throw AppException.badRequest("Uploaded file cannot be empty");
        }
        if (file.getSize() > MAX_BYTES) {
            throw AppException.badRequest("File exceeds maximum allowed size of 10MB");
        }
        String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "file.bin";
        String ext = "";
        int idx = original.lastIndexOf('.');
        if (idx >= 0) ext = original.substring(idx + 1).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw AppException.badRequest("Unsupported file type ." + ext + ". Allowed: " + ALLOWED_EXTENSIONS);
        }
        try {
            Path targetDir = uploadRoot.resolve(subFolder).normalize();
            Files.createDirectories(targetDir);
            String safeName = UUID.randomUUID() + "_" + original.replaceAll("[^a-zA-Z0-9._-]", "_");
            Path dest = targetDir.resolve(safeName).normalize();
            if (!dest.startsWith(targetDir)) {
                throw AppException.badRequest("Invalid file path");
            }
            file.transferTo(dest);
            return subFolder + "/" + safeName;
        } catch (IOException e) {
            throw AppException.badRequest("Failed to store file: " + e.getMessage());
        }
    }
}
