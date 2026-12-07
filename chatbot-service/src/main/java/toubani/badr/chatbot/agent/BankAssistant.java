package toubani.badr.chatbot.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * Agent conversationnel : le LLM choisit lui-meme les outils MCP a appeler (beneficiaires, virements)
 * pour repondre avec les donnees reelles de la partie lecture des services metier.
 */
@Service
public class BankAssistant {

    private static final String SYSTEM_PROMPT = """
            Tu es l'assistant virtuel d'une banque marocaine. Tu aides le client a consulter ses beneficiaires
            et ses virements. Tu n'as qu'un acces en lecture : pour creer, executer ou annuler un virement,
            invite le client a utiliser l'application.
            Utilise toujours les outils disponibles pour repondre avec des donnees reelles. N'invente jamais
            un beneficiaire, un RIB ou un montant. Les montants sont en dirhams (DH).
            Reponds en francais, de facon courte et claire.
            """;

    private final ChatClient chatClient;
    private final List<ToolCallbackProvider> toolProviders;

    public BankAssistant(ChatClient.Builder builder, List<ToolCallbackProvider> toolProviders) {
        this.toolProviders = toolProviders;
        ChatMemory memory = MessageWindowChatMemory.builder().maxMessages(20).build();
        this.chatClient = builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultToolCallbacks(toolProviders.toArray(ToolCallbackProvider[]::new))
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(memory).build())
                .build();
    }

    public String ask(String conversationId, String question) {
        return chatClient.prompt()
                .user(question)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }

    /** Outils decouverts sur les serveurs MCP au demarrage. */
    public List<String> tools() {
        return toolProviders.stream()
                .flatMap(p -> Arrays.stream(p.getToolCallbacks()))
                .map(ToolCallback::getToolDefinition)
                .map(d -> d.name() + " : " + d.description())
                .toList();
    }
}
