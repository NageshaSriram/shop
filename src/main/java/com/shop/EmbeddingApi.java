package com.shop;

import java.util.Arrays;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.web.bind.annotation.*;

@RestController
record EmbeddingApi(EmbeddingModel model) {

    record EmbeddingResult(
            int dimensions,
            float[] firstValues
    ) {}

    @PostMapping("/embedding")
    EmbeddingResult embedding(@RequestBody String text) {

        var vector = model.embed(text);

        return new EmbeddingResult(
                vector.length,
                Arrays.copyOf(vector, 5)
        );
    }

    double cosineSimilarity(float[] a, float[] b) {

        if (a.length != b.length) {
            throw new IllegalArgumentException(
                    "Vector dimensions must match"
            );
        }

        double dotProduct = 0;
        double normA = 0;
        double normB = 0;

        for (int i = 0; i < a.length; i++) {
            dotProduct += (double) a[i] * b[i];
            normA += (double) a[i] * a[i];
            normB += (double) b[i] * b[i];
        }

        if (normA == 0 || normB == 0) {
            throw new IllegalArgumentException(
                    "Vectors must be non-zero"
            );
        }

        return dotProduct /
                (Math.sqrt(normA) * Math.sqrt(normB));
    }

    @GetMapping("/similarity")
    double similarity(
            @RequestParam String first,
            @RequestParam String second
    ) {
        var a = model.embed(first);
        var b = model.embed(second);

        return cosineSimilarity(a, b);
    }
}
