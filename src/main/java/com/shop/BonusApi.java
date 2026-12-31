package com.shop;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;

@RestController
record BonusApi(ChatClient ai) {

    private static final String RULES = """
            Classify the customer message.
            Reply with exactly one label.

            ORDER = a specific shipment.
            POLICY = a general shop rule.
            OTHER = anything else.
            """;

    private static final String EXAMPLES = """
            Message: Track my parcel A17.
            Label: ORDER

            Message: Do you deliver on Sundays?
            Label: POLICY

            Message: Hello there!
            Label: OTHER
            """;

    record Sample(
            String message,
            String expected
    ) {}

    record Result(
            String message,
            String expected,
            String zero,
            String few
    ) {}

    record Report(
            long zeroCorrect,
            long fewCorrect,
            List<Result> results
    ) {}

    private String classify(String message, String examples) {

        var reply = ai.prompt()
                .system(RULES + examples)
                .user("Message: " + message + "\nLabel:")
                .call()
                .content();

        return reply == null ? "" : reply.strip();
    }

    @PostMapping("/lab/compare")
    Report compare() {

        var samples = List.of(
                new Sample(
                        "My parcel B42 is late.",
                        "ORDER"
                ),
                new Sample(
                        "How long does shipping usually take?",
                        "POLICY"
                ),
                new Sample(
                        "Where is my package?",
                        "ORDER"
                ),
                new Sample(
                        "Can unused lamps be returned?",
                        "POLICY"
                ),
                new Sample(
                        "Tell me a joke.",
                        "OTHER"
                )
        );

        var rows = samples.stream()
                .map(s -> new Result(
                        s.message(),
                        s.expected(),
                        classify(s.message(), ""),
                        classify(s.message(), EXAMPLES)
                ))
                .toList();

        long zero = rows.stream()
                .filter(r -> r.expected().equals(r.zero()))
                .count();

        long few = rows.stream()
                .filter(r -> r.expected().equals(r.few()))
                .count();

        return new Report(zero, few, rows);
    }

    private static final Map<String, String> POLICIES = Map.of(

            "lamp",
            "Unused lamps can be returned within 30 days of delivery.",

            "chair",
            "Unused chairs can be returned within 9 days of delivery."
    );

    @PostMapping("/lab/policy/{product}")
    String policy(
            @PathVariable String product,
            @RequestBody String question
    ) {

        var evidence = POLICIES.get(product);

        if (evidence == null) {
            return "Unknown";
        }

        return ai.prompt()
                .system("""
                    Answer only from the supplied policy.

                    If the policy lacks the answer,
                    reply Unknown.
                    """)
                .user("""
                    Policy: %s

                    Question: %s
                    """.formatted(evidence, question))
                .call()
                .content();
    }

}

