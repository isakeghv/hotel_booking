package com.example.dbseeding.controller;

import com.example.dbseeding.models.DbContent;
import com.example.dbseeding.service.SeedingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RequestMapping("/seeding")
@RestController
public class SeedingController {
    private final SeedingService seedingService;

    public SeedingController(
            SeedingService seedingService
    ){
        this.seedingService = seedingService;
    }

    @PostMapping("")
    public ResponseEntity<Void> seedDatabases(){

        seedingService.seedDatabase();
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(null);
    }


    @GetMapping("")
    public ResponseEntity<DbContent> getDbData(){
        DbContent dbData = seedingService.getDbContent();

        return ResponseEntity.status(HttpStatus.OK).body(dbData);
    }
}
