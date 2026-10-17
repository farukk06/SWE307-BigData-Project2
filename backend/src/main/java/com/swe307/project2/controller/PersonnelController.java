
package com.swe307.project2.controller;

import com.swe307.project2.dto.PersonnelResponse;
import com.swe307.project2.repository.PersonnelRepository;
import com.swe307.project2.service.HdfsImageService;
import com.swe307.project2.service.PersonnelService;

import com.swe307.project2.dto.PersonnelUpdateRequest;
import com.swe307.project2.service.PersonnelUpdateService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;


import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/personnel")
public class PersonnelController {

    private final PersonnelService personnelService;
    private final PersonnelRepository personnelRepository;
    private final HdfsImageService hdfsImageService;
    private final PersonnelUpdateService personnelUpdateService;

    public PersonnelController(
            PersonnelService personnelService,
            PersonnelRepository personnelRepository,
            HdfsImageService hdfsImageService,
            PersonnelUpdateService personnelUpdateService
    ) {
        this.personnelService = personnelService;
        this.personnelRepository = personnelRepository;
        this.hdfsImageService = hdfsImageService;
        this.personnelUpdateService = personnelUpdateService;
    }

    @GetMapping
    public List<PersonnelResponse> getAllPersonnel() {
        return personnelService.getAllPersonnel();
    }

    @GetMapping("/{employeeNumber}/image")
    public ResponseEntity<byte[]> getPersonnelImage(
            @PathVariable Integer employeeNumber
    ) {
        String filename = personnelRepository
                .findImageFilename(employeeNumber);

        if (filename == null || filename.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Personnel image not found"
            );
        }

        byte[] image = hdfsImageService.readImage(filename);

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(image);
    }

    @PutMapping("/{employeeNumber}")
    public ResponseEntity<Void> updatePersonnel(
            @PathVariable Integer employeeNumber,
            @Valid @RequestBody PersonnelUpdateRequest request
    ) {
        personnelUpdateService.updatePersonnel(employeeNumber, request);

        return ResponseEntity.accepted().build();
    }

    @GetMapping("/pending")
    public java.util.Set<String> getPendingEmployees() {
        return personnelUpdateService.getPendingEmployeeIds();
    }

}
