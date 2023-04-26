package com.podapter.main.controllers;

import com.podapter.main.dto.FileDTO;
import com.podapter.main.dto.FileDTOMapper;
import com.podapter.main.services.FileSystemStorageService;
import com.podapter.main.services.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.logging.Logger;

@RequiredArgsConstructor
@RestController
@RequestMapping("/storage")
public class StorageController {
    private final FileSystemStorageService storageService;
    private final FileDTOMapper fileDTOMapper;
    private final static Logger logger =
            Logger.getLogger(StorageController.class.getName());

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public FileDTO handleFileUpload(
            @RequestParam("file") MultipartFile file,
            @RequestHeader String userId
    ) {
        var storedFile = storageService.store(file, userId);
        return fileDTOMapper.apply(storedFile);
    }


    @GetMapping
    public List<FileDTO> listUploadedFiles(@RequestHeader String userId) {
        logger.info("Listing all uploaded files for userid: " + userId);
//        return storageService.loadAll(userId).map(
//                        path ->
//                                MvcUriComponentsBuilder.fromMethodName(
//                                        StorageController.class,
//                                        "serveFile",
//                                        path.getFileName().toString()
//                                ).build().toUri().toString()
//                ).toList();

        return storageService.findAllFiles(userId)
                .stream()
                .map(fileDTOMapper)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> serverFileById(
            @PathVariable Long id,
            @RequestHeader String userId
    ) {
        Resource file = storageService.loadAsResourceById(id, userId);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + file.getFilename() + "\"").body(file);
    }

    @GetMapping("/files/{filename:.+}")
    @ResponseBody
    public ResponseEntity<Resource> serveFile(
            @PathVariable String filename,
            @RequestHeader String userId
    ) {

        Resource file = storageService.loadAsResource(filename, userId);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + file.getFilename() + "\"").body(file);
    }

}
