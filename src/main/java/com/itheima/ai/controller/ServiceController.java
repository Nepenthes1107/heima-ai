package com.itheima.ai.controller;

import com.itheima.ai.repository.ChatHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/ai")
public class ServiceController {
    private final ChatHistoryRepository chatHistoryRepository;

    private final ChatClient serviceChatClient;

    @RequestMapping("/service")
    public String service(String prompt, String chatId) {
        //1.保存会话Id
        chatHistoryRepository.save("service", chatId);
        //2.调用大模型
        return serviceChatClient.prompt()
                .user(prompt)
                .advisors(a ->a.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .content();
    }
}
