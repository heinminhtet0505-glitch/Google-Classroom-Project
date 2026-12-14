package com.spring.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import com.spring.config.FileStorageHelper;

@Controller
public class FileController {

    @GetMapping("/files/{filename:.+}")
    public ResponseEntity<Resource> serveFile(
            @PathVariable("filename") String filename,
            @RequestParam(value = "download", required = false, defaultValue = "false") boolean download) {
        try {
            Path file = FileStorageHelper.resolveFile(filename);
            if (file == null || !Files.exists(file) || !Files.isRegularFile(file)) {
                return ResponseEntity.notFound().build();
            }
            Resource resource = new FileSystemResource(file);
            String contentType = Files.probeContentType(file);
            if (contentType == null || contentType.trim().isEmpty()) {
                contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }
            String displayName = filename.contains("_") ? filename.substring(filename.indexOf('_') + 1) : filename;
            displayName = displayName.replaceAll("[\"\\\\/\\r\\n]", "_");
            String disposition = (download ? "attachment" : "inline") + "; filename=\"" + displayName + "\"";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, disposition)
                    .contentLength(Files.size(file))
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
