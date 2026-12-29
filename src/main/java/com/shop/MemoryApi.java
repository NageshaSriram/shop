package com.shop;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.*;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.*;
import org.springframework.web.bind.annotation.*;

@RestController
class MemoryApi {

    private final ChatClient chat;

    MemoryApi(ChatClient.Builder builder) {

        var sessions = DefaultSessionService.builder()
                .sessionRepository(
                        InMemorySessionRepository.builder().build()
                )
                .build();

        var advisors = SessionAdvisors.builder(sessions)
                .compaction(
                        new TurnCountTrigger(8),
                        WindowCompactionStrategy.builder()
                                .lastTurns(4)
                                .build()
                )
                .build();

        chat = builder
                .defaultAdvisors(advisors)
                .build();
    }

    @PostMapping("/chat/{id}")
    String chat(
            @PathVariable String id,
            @RequestBody String question
    ) {

        return chat.prompt()
                .advisors(SessionAdvisors.session(id))
                .user(question)
                .call()
                .content();
    }
}
