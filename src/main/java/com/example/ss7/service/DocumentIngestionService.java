package com.example.ss7.service;

import org.springframework.core.io.Resource;

public interface DocumentIngestionService {
    void ingest(Resource resource);
}
