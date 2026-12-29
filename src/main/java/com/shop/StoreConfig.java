package com.shop;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.*;
import org.springframework.context.annotation.*;

@Configuration
class StoreConfig {

    @Bean
    VectorStore vectorStore(EmbeddingModel model) {

        return SimpleVectorStore.builder(model)
                .build();
    }
}
