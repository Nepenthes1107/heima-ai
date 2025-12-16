package com.itheima.ai.controller;

import com.itheima.ai.repository.ChatHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.util.MimeType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;

@RequiredArgsConstructor
@RestController
@RequestMapping("/ai")
public class ChatController {

    private final ChatHistoryRepository chatHistoryRepository;

    private final ChatClient chatClient;

    @RequestMapping("/chat")
    public String chat(@RequestParam("prompt") String prompt,
                       @RequestParam("chatId") String chatId,
                       @RequestParam(value = "files", required = false) MultipartFile[] files) {
        //1.保存会话id
        chatHistoryRepository.save("chat", chatId);
        //2.请求模型
        //gittest2
        //hotfixtest
        //mastertest
        //hotfixtest2
        //pulltest
        if (files == null || files.length == 0) {
            return textChat(prompt, chatId);
        } else {
            return multiModelChat(prompt, chatId, files);
        }
    }

    private String multiModelChat(String prompt, String chatId, MultipartFile[] files) {
        /// 1. 解析多媒体
        List<Media> medias = Arrays.stream(files) // 修复：使用 Arrays.stream(files) 更清晰
                .map(file -> {
                    try {
                        // **注意： file.getResource() 在某些环境下可能返回 null 或不适用**
                        // **通常应该使用 file.getBytes() 或 file.getInputStream()**
                        // **这里假设您已经配置好一个合适的 ResourceLoader**
                        return new Media(
                                MimeType.valueOf(Objects.requireNonNull(file.getContentType())),
                                file.getResource()
                        );
                    } catch (Exception e) {
                        // 处理异常，例如 IOException
                        throw new RuntimeException("Error processing file: " + file.getOriginalFilename(), e);
                    }
                })
                .toList();

        // 2. 请求模型，使用 .call() 方法获取完整的非流式响应
        return chatClient.prompt()
                .user(p -> p.text(prompt).media(medias.toArray(Media[]::new)))
                .advisors(a -> a.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId))
                // **关键更改：用 .call().content() 替换 .stream().content()**
                .call()
                .content();
    }

    private String textChat(String prompt, String chatId) {
        return chatClient.prompt()
                .user(prompt)
                .advisors(a ->a.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .content();
    }
    
}
