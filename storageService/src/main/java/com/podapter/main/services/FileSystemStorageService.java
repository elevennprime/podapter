package com.podapter.main.services;

import com.podapter.main.controllers.StorageController;
import com.podapter.main.exceptions.StorageException;
import com.podapter.main.exceptions.StorageFileNotFoundException;
import com.podapter.main.models.FileMetadata;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Stream;

@RequiredArgsConstructor
@Service
public class FileSystemStorageService {
    private final Path rootLocation;

    public void init() {
        try {
            Files.createDirectory(rootLocation);
        } catch (IOException e) {
            throw new StorageException("Could not initialize storage", e);
        }
    }

    public Path store(MultipartFile file, String userId) {
        try {
            if (file.isEmpty())
                throw new StorageException("Failed to store empty file " + file.getOriginalFilename());

            String storedFileName = UUID.randomUUID().toString();
            Path fileLocation = load(storedFileName, userId);
            Files.createDirectories(fileLocation.getParent());
            Files.copy(file.getInputStream(), fileLocation);

            return fileLocation;
        } catch (IOException e) {
            throw new StorageException("failed to store file: `" + file.getOriginalFilename() + "`", e);
        }
    }

    public List<FileMetadata> findAllFiles(String userId) {
        return fileRepository.findAllByUserId(userId);
    }

    public Stream<Path> loadAll(String userId) {
        fileRepository.findAll();
        try {
            return Files.walk(this.rootLocation, 1)
                    .filter(path -> !path.equals(this.rootLocation))
                    .map(this.rootLocation::relativize);
        } catch (IOException e) {
            throw new StorageException("Failed to read stored files", e);
        }
    }

    public Path load(String filename, String userId) throws IOException {
        Path userLocation = rootLocation.resolve(userId);
        return userLocation.resolve(filename);
    }

    public Path loadById(Long id, String userId) throws IOException {
        Path userLocation = rootLocation.resolve(userId);
        FileMetadata fileMetadata = fileRepository.findByIdAndUserId(id, userId).orElseThrow();
        return userLocation.resolve(fileMetadata.getStoredFileName());
    }

    public Resource loadAsResource(String filename, String userId) {
        try {
            Path file = load(filename, userId);
            Resource resource = new UrlResource(file.toUri());
            if(resource.exists() || resource.isReadable()) {
                return resource;
            }
            else {
                throw new StorageFileNotFoundException("Could not read file: " + filename);

            }
        } catch (MalformedURLException e) {
            throw new StorageFileNotFoundException("Could not read file: " + filename, e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public Resource loadAsResourceById(Long id, String userId) {
        try {
            Path file = loadById(id, userId);
            Resource resource = new UrlResource(file.toUri());
            if(resource.exists() || resource.isReadable()) {
                return resource;
            }
            else {
                throw new StorageFileNotFoundException("Could not read file: " + file.getFileName());

            }
        } catch (MalformedURLException e) {
            throw new StorageFileNotFoundException("Could not read file whose Id is: " + id, e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteFileById(Long id, String userId) {
        long numberOfEntriesDeleted = fileRepository.deleteByIdAndUserId(id, userId);
        if (numberOfEntriesDeleted == 0)
            throw new NoSuchElementException();

        // TODO: also delete the file from the file system
    }
    public void deleteAll(String userId) {
        FileSystemUtils.deleteRecursively(rootLocation.resolve(userId).toFile());
    }
}
