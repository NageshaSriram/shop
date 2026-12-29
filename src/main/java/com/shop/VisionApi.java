package com.shop;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
record VisionApi(ChatClient ai) {

    static final Logger LOG = LoggerFactory.getLogger(VisionApi.class);

    @PostMapping("/vision")
    String vision(@RequestParam MultipartFile file) {

        LOG.info("executing vision()");

        return ai.prompt()
                .user(u -> u
                        .text("""
                              Describe this product
                              in ten words.
                              """)
                        .media(
                                MimeTypeUtils.IMAGE_PNG,
                                file.getResource()
                        ))
                .call()
                .content();
    }
}
