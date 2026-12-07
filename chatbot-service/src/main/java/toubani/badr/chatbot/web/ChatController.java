package toubani.badr.chatbot.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import toubani.badr.chatbot.agent.BankAssistant;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final BankAssistant assistant;

    public ChatController(BankAssistant assistant) {
        this.assistant = assistant;
    }

    public record ChatRequest(String message, String conversationId) {}

    public record ChatResponse(String conversationId, String answer) {}

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest r) {
        String conversationId = r.conversationId() == null || r.conversationId().isBlank()
                ? UUID.randomUUID().toString() : r.conversationId();
        return new ChatResponse(conversationId, assistant.ask(conversationId, r.message()));
    }

    @GetMapping("/tools")
    public List<String> tools() {
        return assistant.tools();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> error(Exception e) {
        return ResponseEntity.internalServerError()
                .body(Map.of("status", 500, "error", "Assistant indisponible : " + e.getMessage(), "timestamp", Instant.now().toString()));
    }
}
