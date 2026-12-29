package com.shop;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.*;
import org.springframework.web.bind.annotation.*;

@RestController
record SupportApi(
        ChatClient ai,
        VectorStore store,
        ChatApi chat,
        PolicyApi policies
) {

    @PostMapping("/auto")
    String auto(@RequestBody String question) {

        var advisor = QuestionAnswerAdvisor.builder(store)
                .searchRequest(
                        SearchRequest.builder()
                                .topK(1)
                                .build()
                )
                .build();

        return ai.prompt()
                .advisors(advisor)
                .user(question)
                .call()
                .content();
    }

    @PostMapping("/support")
    String support(@RequestBody String question) {

        var ticket = chat.ticket(question);

        if (ticket == null || ticket.topic() == null) {
            return "Ask a person";
        }

        return switch (ticket.topic()) {

            case ORDER -> chat.order(question);

            case POLICY -> policies.policy(question)
                    .answer();

            case OTHER -> "Ask a person";
        };
    }
}
