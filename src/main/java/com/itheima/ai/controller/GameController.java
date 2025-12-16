package com.itheima.ai.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RequiredArgsConstructor
@RestController
@RequestMapping("/ai")
public class GameController {

    private final ChatClient gameChatClient;

    @RequestMapping("/game")
    public String chat(String prompt, String chatId) {
        //调用大模型
        return gameChatClient.prompt()
                .user(prompt)
                .advisors(a ->a.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .content();
    }
}
