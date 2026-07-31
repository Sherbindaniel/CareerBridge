package com.careerbridge.common.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Component
public class FileStorageUtil {

    private static final Logger log = LoggerFactory.getLogger(FileStorageUtil.class);

    @Value("${upload.path}")
    private String uploadPath;

    public String saveFile(MultipartFile file, String subFolder) {
        try {
            Path directory = Paths.get(uploadPath, subFolder);
            Files.createDirectories(directory);

            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path destination = directory.resolve(filename);
            file.transferTo(destination);

            log.debug("Saved file: {}", destination);
            return destination.toString();
        } catch (IOException e) {
            log.error("Failed to save file: {}", file.getOriginalFilename(), e);
            throw new RuntimeException("Failed to save uploaded file");
        }
    }
}
