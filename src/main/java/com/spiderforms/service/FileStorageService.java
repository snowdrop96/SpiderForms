package com.spiderforms.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileStorageService {

    public record StoredFile(String fileName, String contentType) {
    }

    @Value("${spiderforms.upload-dir}")
    private String uploadDir;

    public StoredFile saveFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select a file to upload"
            );
        }

        long maxFileSize = 10 * 1024 * 1024; // 10 MB

        if (file.getSize() > maxFileSize) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "File size must not exceed 10 MB"
            );
        }


        String detectedContentType;
        try (var input = file.getInputStream()) {
            byte[] header = input.readNBytes(8);

            boolean isPdf = header.length >= 5
                    && header[0] == '%'
                    && header[1] == 'P'
                    && header[2] == 'D'
                    && header[3] == 'F'
                    && header[4] == '-';

            boolean isJpeg = header.length >= 3
                    && (header[0] & 0xFF) == 0xFF
                    && (header[1] & 0xFF) == 0xD8
                    && (header[2] & 0xFF) == 0xFF;

            boolean isPng = header.length == 8
                    && (header[0] & 0xFF) == 0x89
                    && header[1] == 'P'
                    && header[2] == 'N'
                    && header[3] == 'G'
                    && header[4] == 0x0D
                    && header[5] == 0x0A
                    && header[6] == 0x1A
                    && header[7] == 0x0A;

            if (isPdf) {
                detectedContentType = "application/pdf";
            } else if (isJpeg) {
                detectedContentType = "image/jpeg";
            } else if (isPng) {
                detectedContentType = "image/png";
            } else {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Only PDF, JPG, and PNG files are allowed");
            }
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Could not read the uploaded file",
                    e);
        }

        try {
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);

            String storedFileName = UUID.randomUUID().toString();
            Path destination = uploadPath.resolve(storedFileName).normalize();

            if (!destination.startsWith(uploadPath)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid file path");
            }

            file.transferTo(destination);

            return new StoredFile(storedFileName, detectedContentType);

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not save the uploaded file",
                    e
            );
        }
    }


    public void deleteFile(String storedFileName) {

        if (storedFileName == null || storedFileName.isBlank()) {
            return;
        }

        try {
            Path uploadPath = Paths.get(uploadDir)
                    .toAbsolutePath()
                    .normalize();

            Path filePath = uploadPath.resolve(storedFileName)
                    .normalize();

            // Prevent deleting files outside the upload directory.
            if (!filePath.startsWith(uploadPath)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid file path"
                );
            }

            Files.deleteIfExists(filePath);

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not delete the old file",
                    e
            );
        }
    }


}
