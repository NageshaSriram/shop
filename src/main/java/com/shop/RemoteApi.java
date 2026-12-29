package com.shop;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.*;

@RestController
record RemoteApi(
        ChatClient ai,
        ToolCallbackProvider tools
) {

    @PostMapping("/remote")
    String remote(@RequestBody String question) {

        return ai.prompt()
                .system("Use the shop hours tool for closing time.")
                .tools(tools)
                .user(question)
                .call()
                .content();
    }
}
