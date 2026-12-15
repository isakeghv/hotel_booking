package com.example.dbseeding.controller;

import com.example.dbseeding.models.DbContent;
import com.example.dbseeding.service.SeedingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RequestMapping("/api/seeding")
@RestController
public class SeedingController {
    private final SeedingService seedingService;

    public SeedingController(
            SeedingService seedingService
    ){
        this.seedingService = seedingService;
    }

    /**
     * Seeds all databases. The uploaded image is used for every seeded room
     * image, stored once under each image's own file name.
     *
     * @param image the image (png, jpeg or webp), in the multipart part {@code image}
     * @return an empty response
     */
    @PostMapping(value = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> seedDatabases(@RequestPart("image") MultipartFile image){

        seedingService.seedDatabase(image);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(null);
    }


    @GetMapping("")
    public ResponseEntity<DbContent> getDbData(){
        DbContent dbData = seedingService.getDbContent();

        return ResponseEntity.status(HttpStatus.OK).body(dbData);
    }
}
