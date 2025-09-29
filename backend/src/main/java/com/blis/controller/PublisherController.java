package com.blis.controller;

import com.blis.dto.CreatePublisherRequestDTO;
import com.blis.dto.PublisherResponseDTO;
import com.blis.dto.UpdatePublisherRequestDTO;
import com.blis.mapper.PublisherMapper;
import com.blis.service.PublisherService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/publishers")
@CrossOrigin(origins = "http://localhost:4200")
public class PublisherController {
    
    private final PublisherService publisherService;
    private final PublisherMapper publisherMapper;

    public PublisherController(PublisherService publisherService, PublisherMapper publisherMapper) {
        this.publisherService = publisherService;
        this.publisherMapper = publisherMapper;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public List<PublisherResponseDTO> getAllPublishers() {
        return publisherService.getAllPublishers().stream()
                .map(publisherMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<PublisherResponseDTO> getPublisherById(@PathVariable Long id) {
        return publisherService.getPublisherById(id)
                .map(publisherMapper::toResponseDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/active")
    public List<PublisherResponseDTO> getActivePublishers() {
        return publisherService.getActivePublishers().stream()
                .map(publisherMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @PostMapping
    public PublisherResponseDTO createPublisher(@Valid @RequestBody CreatePublisherRequestDTO request) {
        return publisherMapper.toResponseDTO(
            publisherService.createPublisher(publisherMapper.toEntity(request))
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<PublisherResponseDTO> updatePublisher(
            @PathVariable Long id, 
            @Valid @RequestBody UpdatePublisherRequestDTO request) {
        return ResponseEntity.ok(
            publisherMapper.toResponseDTO(
                publisherService.updatePublisher(id, request)
            )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivatePublisher(@PathVariable Long id) {
        publisherService.deactivatePublisher(id);
        return ResponseEntity.ok().build();
    }
}
