package com.vanpine.doctorai.config;


import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "ai.doctor")
@Data
@NoArgsConstructor
public class AiDoctorProperties {
    private String systemPrompt;
    private int maxMessages = 50; // 默认值
    private Integer defaultConversationId = 1;
}
