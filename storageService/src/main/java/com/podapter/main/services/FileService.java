package com.podapter.main.services;

import com.podapter.main.models.FileMetadata;
import com.podapter.main.repositories.FileMetadataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;

@RequiredArgsConstructor
@Service
public class FileService {
    private final FileMetadataRepository fileMetadataRepository;
    private final FileSystemStorageService storageService;
    private final Path rootLocation = Path.of("/tmp/storage");

    public FileMetadata store(MultipartFile file, String userId) {

        storageService.store(file, userId);

        var storedFile = FileMetadata.builder()
                .originalFileName(file.getOriginalFilename())
                .fileSize(file.getSize())
                .fileType(file.getContentType())
                .storedFileName(storedFileName)
                .userId(userId)
                .build();

        var savedFile = fileMetadataRepository.save(storedFile);

        logger.info("file uploaded successfully: " + storedFile);

        return savedFile;
    }
}
