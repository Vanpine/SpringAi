package com.vanpine.doctorai.controller;

import com.alibaba.cloud.ai.memory.redis.RedisChatMemoryRepository;
import com.vanpine.doctorai.config.AiDoctorProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiDoctorController {

    private final AiDoctorProperties aiDoctorProperties;
    private final ChatClient dashScopeChatClient;
    private final MessageWindowChatMemory messageWindowChatMemory;

    public AiDoctorController(AiDoctorProperties aiDoctorProperties,
                              ChatClient.Builder builder,
                              RedisChatMemoryRepository redisChatMemoryRepository) {
        this.aiDoctorProperties = aiDoctorProperties;
        // 创建会话记忆实例
        messageWindowChatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(redisChatMemoryRepository)
                .maxMessages(aiDoctorProperties.getMaxMessages())
                .build();

        // 创建模型实例
        dashScopeChatClient = builder
                .defaultSystem(aiDoctorProperties.getSystemPrompt())
                .defaultAdvisors(
                        new SimpleLoggerAdvisor(),
                        MessageChatMemoryAdvisor.builder(messageWindowChatMemory).build()
                )
                .build();
    }

    @GetMapping("/call")
    public Flux<String> simpleChat(
            @RequestParam(value = "prompt") String prompt,
            @RequestParam(value = "conversation_id") Integer conversationId
    ) {
        return dashScopeChatClient.prompt()
                .user(prompt)
                .advisors(
                        s -> s.param(CONVERSATION_ID, conversationId)
                )
                .stream()
                .content();
    }


    @GetMapping("/clear")
    public List<Message> list(@RequestParam("conversation_id") Integer conversationId) {
        List<Message> messageList = messageWindowChatMemory.get(String.valueOf(conversationId));
        return messageList;
    }

}
