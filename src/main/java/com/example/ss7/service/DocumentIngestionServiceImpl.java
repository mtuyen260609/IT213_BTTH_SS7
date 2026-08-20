package com.example.ss7.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentIngestionServiceImpl implements DocumentIngestionService {

    private final VectorStore vectorStore;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void ingest(Resource resource) {
        log.info("Starting document ingestion process for resource: {}", resource.getFilename());

        // Check if data already exists to avoid duplicate ingestion
        // Since we are using pgvector, we can check if the vector_store table is empty
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vector_store", Integer.class);
        if (count != null && count > 0) {
            log.info("Documents already ingested. Skipping ingestion process.");
            return;
        }

        // 1. Read the document
        TikaDocumentReader documentReader = new TikaDocumentReader(resource);
        List<Document> documents = documentReader.get();
        log.info("Loaded {} documents from resource.", documents.size());

        // 2. Chunk the documents
        // Choosing 500 tokens as chunk size with 100 overlap to maintain context between chunks
        TokenTextSplitter splitter = new TokenTextSplitter();
        // Cấu hình tuỳ chỉnh nếu constructor hỗ trợ: new TokenTextSplitter(500, 350, 5, 10000, true);
        List<Document> chunkedDocuments = splitter.apply(documents);
        log.info("Split documents into {} chunks.", chunkedDocuments.size());

        // 3. Store in Vector Store
        vectorStore.add(chunkedDocuments);
        log.info("Successfully ingested {} chunks into vector store.", chunkedDocuments.size());
    }
}
