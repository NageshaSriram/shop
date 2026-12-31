package com.shop;

import java.util.*;

import org.springframework.web.bind.annotation.*;

@RestController
record RankingCheck(PdfApi pdf) {

    record Score(
            double precision,
            double recall
    ) {}

    Score measure(

            List<PdfApi.Hit> hits,

            Set<String> relevant,

            int k

    ) {

        long correct = hits.stream()

                .limit(k)

                .map(h -> h.file() + ":" + h.page())

                .distinct()

                .filter(relevant::contains)

                .count();

        return new Score(

                (double) correct / k,

                (double) correct / relevant.size()
        );
    }

    @PostMapping("/pdf/check")
    Map<String, Score> check(

            @RequestParam(defaultValue = "2")
            int k

    ) {

        int limit = Math.clamp(k, 1, 5);

        String question = """
                How long do I have to return an unused lamp
                and how long does express delivery take?
                """;

        String terms =
                "\"lamp returns\" OR \"express delivery\"";

        var relevant = Set.of(
                "returns.pdf:1",
                "shipping.pdf:2"
        );

        var vector = pdf.search(question, 5);

        var lexical = pdf.keyword(terms);

        var fused = pdf.fuse(vector, lexical);

        var scores = new LinkedHashMap<String, Score>();

        scores.put(
                "vector",
                measure(vector, relevant, limit)
        );

        scores.put(
                "keyword",
                measure(lexical, relevant, limit)
        );

        scores.put(
                "hybrid",
                measure(fused, relevant, limit)
        );

        pdf.rerank(question, fused)
                .ifPresent(rows -> scores.put(
                        "reranked",
                        measure(rows, relevant, limit)
                ));

        return scores;
    }
}

