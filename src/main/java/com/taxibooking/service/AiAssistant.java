package com.taxibooking.service;

import com.taxibooking.dto.BookingExtractionResult;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;

@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,
        chatModel = "openAiChatModel",
//        chatMemory = "chatMemory" // 配置会话记忆对象
        chatMemoryProvider = "chatMemoryProvider"
)
public interface AiAssistant {

    @SystemMessage(fromResource = "system-message.txt")
    BookingExtractionResult extract(@MemoryId String memoryId, @UserMessage String userInput,
                                    @V("currentDate") String currentDate, @V("ragContext") String ragContext);
}
