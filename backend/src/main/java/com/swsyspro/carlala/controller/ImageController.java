package com.swsyspro.carlala.controller;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@RestController
@RequestMapping("mitarbeiter")
public class ImageController {

    private static final String UPLOAD_DIR = "/app/uploads/fahrzeuge";

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFahrzeugBild(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Keine Datei hochgeladen.");
        }

        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            Files.createDirectories(uploadPath); // sicherstellen, dass Ordner da ist

            String fileName = UUID.randomUUID() + "" + Paths.get(file.getOriginalFilename()).getFileName();
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            String publicUrl = "/uploads/fahrzeuge/" + fileName;
            return ResponseEntity.ok(publicUrl);

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Fehler beim Hochladen: " + e.getMessage());
        }
    }
}
