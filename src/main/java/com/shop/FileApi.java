package com.shop;

import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.*;

@RestController
record FileApi(VectorStore store) {

    @PostMapping("/load")
    int load() {

        var reader = new TextReader(
                new ClassPathResource("care.txt")
        );

        reader.getCustomMetadata()
                .put("source", "care.txt");

        var splitter = TokenTextSplitter.builder()
                .withChunkSize(150)
                .withChunkOverlap(20)
                .withMinChunkSizeChars(40)
                .withMinChunkLengthToEmbed(10)
                .build();

        var chunks = splitter.apply(reader.read());

        store.add(chunks);

        return chunks.size();
    }
}
