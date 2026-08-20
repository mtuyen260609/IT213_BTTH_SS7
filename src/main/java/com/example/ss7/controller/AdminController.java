package com.example.ss7.controller;

import com.example.ss7.service.DocumentIngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final DocumentIngestionService documentIngestionService;
    
    @Value("classpath:docs/store-info.txt")
    private Resource storeInfoResource;

    @PostMapping("/ingest-store-info")
    public ResponseEntity<String> ingestStoreInfo() {
        documentIngestionService.ingest(storeInfoResource);
        return ResponseEntity.ok("Ingestion triggered successfully");
    }
}
