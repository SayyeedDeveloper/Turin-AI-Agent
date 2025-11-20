package sayyeed.dev.turinaiagent.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class IngestionService implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(IngestionService.class);
    private final VectorStore vectorStore;

    @Value("classpath:/docs/ttpu_document.json")
    private Resource ttpu_document;

    public IngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Checking vector store status...");
        try {
            var existingDocs = vectorStore.similaritySearch(
                    SearchRequest.builder()
                            .query("test")
                            .topK(1)
                            .build()
            );

            if (!existingDocs.isEmpty()) {
                log.info("✅ Vector Store already contains data. Skipping ingestion.");
                log.info("📊 To re-ingest data, run: TRUNCATE TABLE vector_store; in your database");
                return;
            }
        } catch (Exception e) {
            log.info("Vector store is empty or not initialized. Proceeding with ingestion...");
        }

        // Load and ingest data
        log.info("Loading data from about_me.json...");
        ObjectMapper mapper = new ObjectMapper();

        Map<String, Object> root =
                mapper.readValue(ttpu_document.getInputStream(), new TypeReference<Map<String, Object>>() {});

        List<Map<String, Object>> sections = (List<Map<String, Object>>) root.get("content");

        List<Document> docs = sections.stream()
                .map(entry -> Document.builder()
                        .text((String) entry.get("text"))
                        .metadata(Map.of(
                                "section", entry.get("section"),
                                "source", "about_me_json"
                        ))
                        .build())
                .toList();

        TextSplitter splitter = new TokenTextSplitter();
        vectorStore.accept(splitter.apply(docs));

        log.info("✅ Vector Store loaded from JSON! Ingested {} document sections", sections.size());
    }
}
