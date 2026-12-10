package com.scholario.validation;

import com.scholario.exception.GlobalExceptionHandler.AppException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileUploadValidatorTest {

    @TempDir
    Path tempDir;

    @Test
    void storesValidPdfAndSanitizesFilename() {
        FileUploadValidator validator = new FileUploadValidator(tempDir.toString());
        MockMultipartFile pdf = new MockMultipartFile(
                "file", "report card final.pdf", "application/pdf", "%PDF-1.4 content".getBytes(StandardCharsets.UTF_8));

        String relPath = validator.storeValidatedFile(pdf, "docs");
        assertTrue(relPath.startsWith("docs/"));
        assertTrue(relPath.endsWith(".pdf"));
        assertTrue(Files.exists(tempDir.resolve(relPath)));
    }

    @Test
    void rejectsEmptyDisallowedExtensionAndOversizeFiles() {
        FileUploadValidator validator = new FileUploadValidator(tempDir.toString());

        MockMultipartFile empty = new MockMultipartFile("file", "a.pdf", "application/pdf", new byte[0]);
        assertThrows(AppException.class, () -> validator.storeValidatedFile(empty, "docs"));

        MockMultipartFile exe = new MockMultipartFile("file", "payload.exe", "application/octet-stream", new byte[]{1, 2});
        assertThrows(AppException.class, () -> validator.storeValidatedFile(exe, "docs"));

        byte[] elevenMb = new byte[11 * 1024 * 1024];
        MockMultipartFile big = new MockMultipartFile("file", "large.pdf", "application/pdf", elevenMb);
        assertThrows(AppException.class, () -> validator.storeValidatedFile(big, "docs"));
    }
}
