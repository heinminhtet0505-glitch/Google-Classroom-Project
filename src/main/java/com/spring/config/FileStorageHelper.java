package com.spring.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;

public class FileStorageHelper {

    public static final long MAX_FILE_SIZE_BYTES = 50L * 1024L * 1024L;

    private static final Set<String> ALLOWED_EXTENSIONS = new HashSet<>(Arrays.asList(
            ".pdf", ".doc", ".docx", ".ppt", ".pptx", ".xls", ".xlsx",
            ".txt", ".csv", ".md", ".zip", ".rar", ".7z",
            ".jpg", ".jpeg", ".png", ".gif", ".webp"
    ));

    private static final Path DEFAULT_UPLOAD_DIR = Paths.get(System.getProperty("user.home"), "goodclassroom-uploads");

    public static Path getUploadDir() throws IOException {
        String configured = System.getProperty("goodclassroom.upload.dir");
        if (configured != null && !configured.trim().isEmpty()) {
            Path customDir = Paths.get(configured.trim()).toAbsolutePath().normalize();
            if (!Files.exists(customDir)) {
                Files.createDirectories(customDir);
            }
            return customDir;
        }
        try {
            if (!Files.exists(DEFAULT_UPLOAD_DIR)) {
                Files.createDirectories(DEFAULT_UPLOAD_DIR);
            }
            return DEFAULT_UPLOAD_DIR;
        } catch (IOException | SecurityException ex) {
            Path fallback = Paths.get(System.getProperty("java.io.tmpdir"), "goodclassroom-uploads").toAbsolutePath().normalize();
            if (!Files.exists(fallback)) {
                Files.createDirectories(fallback);
            }
            return fallback;
        }
    }

    public static String storeFile(MultipartFile file, String contextPath) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("File exceeds maximum allowed size of 50MB.");
        }
        String original = file.getOriginalFilename();
        String baseName = (original == null || original.trim().isEmpty())
                ? "file"
                : Paths.get(original).getFileName().toString();
        String safeName = baseName.replaceAll("[^a-zA-Z0-9._-]", "_");
        int dotIdx = safeName.lastIndexOf('.');
        if (dotIdx > 0) {
            String ext = safeName.substring(dotIdx).toLowerCase(Locale.ROOT);
            if (!ALLOWED_EXTENSIONS.contains(ext)) {
                throw new IllegalArgumentException("Unsupported file type (" + ext + "). Allowed: PDF, DOC/DOCX, PPT/PPTX, XLS/XLSX, TXT, CSV, ZIP, JPG, PNG.");
            }
        }
        String storedName = UUID.randomUUID().toString().substring(0, 8) + "_" + safeName;
        Path target = getUploadDir().resolve(storedName);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        String prefix = (contextPath == null) ? "" : contextPath;
        return prefix + "/files/" + storedName;
    }

    public static Path resolveFile(String filename) throws IOException {
        if (filename == null || filename.trim().isEmpty()
                || filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            return null;
        }
        Path uploadRoot = getUploadDir().toAbsolutePath().normalize();
        Path file = uploadRoot.resolve(filename).normalize();
        if (!file.startsWith(uploadRoot)) {
            return null;
        }
        return file;
    }
}
