package ma.enset.banking.chatbot.web;

import jakarta.validation.Valid;
import ma.enset.banking.chatbot.agent.BankingAssistantAgent;
import ma.enset.banking.common.dto.ChatRequest;
import ma.enset.banking.common.dto.ChatResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

/**
 * API REST de l'assistant conversationnel.
 */
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final BankingAssistantAgent agent;

    public ChatController(BankingAssistantAgent agent) {
        this.agent = agent;
    }

    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        BankingAssistantAgent.AssistantAnswer answer = agent.answer(request.message());
        String conversationId = (request.conversationId() == null || request.conversationId().isBlank())
                ? UUID.randomUUID().toString()
                : request.conversationId();
        return new ChatResponse(conversationId, answer.text(), answer.toolsUsed(), Instant.now());
    }
}
