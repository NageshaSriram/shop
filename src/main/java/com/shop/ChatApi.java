package com.shop;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
record ChatApi(ChatClient ai) {

    enum Topic {
        POLICY,
        ORDER,
        OTHER
    }

    @PostMapping("/ask")
    String ask(@RequestBody String question) {

        return ai.prompt()
                .user(question)
                .call()
                .content();
    }

    @PostMapping("/explain")
    String explain(@RequestBody String topic) {

        return ai.prompt()
                .system("""
                    You are a Java instructor.
                    Teach a beginner.
                    Use two sentences and one example.
                    """)
                .user(u -> u
                        .text("Explain {topic} in plain English.")
                        .param("topic", topic))
                .call()
                .content();
    }

    @PostMapping("/ticket")
    Ticket ticket(@RequestBody String question) {
        return ai.prompt()
                .system("""
                    Classify the message and summarize it
                    in one sentence.

                    POLICY means a general shop rule.
                    ORDER means a specific shipment.
                    For everything else choose OTHER.
                    """)
                .user(question)
                .call()
                .entity(
                        Ticket.class,
                        spec -> spec.useProviderStructuredOutput()
                );
    }

    @PostMapping(
            value = "/stream",
            produces = "text/event-stream"
    )
    Flux<String> stream(@RequestBody String question) {
        return ai.prompt()
                .user(question)
                .stream()
                .content();
    }

    @PostMapping("/tune")
    String tune(@RequestBody String question) {

        return ai.prompt()
                .options(
                        ChatOptions.builder()
                                .temperature(0.9)
                )
                .user(question)
                .call()
                .content();
    }

    record Usage(
            String answer,
            Integer input,
            Integer output
    ) {}

    @PostMapping("/usage")
    Usage usage(@RequestBody String question) {

        var response = ai.prompt()
                .user(question)
                .call()
                .chatResponse();

        var tokens = response.getMetadata().getUsage();

        return new Usage(
                response.getResult().getOutput().getText(),
                tokens.getPromptTokens(),
                tokens.getCompletionTokens()
        );
    }

    record Ticket(
            Topic topic,
            String summary
    ) {}

    @PostMapping("/order")
    String order(@RequestBody String question) {

        return ai.prompt()
                .system("""
                    Use orderStatus for shipment facts.
                    Ask for a missing order ID.
                    Report the tool result faithfully.
                    Never invent a delivery date.
                    """)
                .tools(new OrderTools())
                .user(question)
                .call()
                .content();
    }
}
