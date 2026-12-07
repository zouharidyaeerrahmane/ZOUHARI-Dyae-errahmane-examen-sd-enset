package ma.enset.banking.chatbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Micro-service d'assistant conversationnel (agent IA).
 *
 * <p>L'agent detecte l'intention de l'utilisateur, planifie l'appel des outils MCP
 * exposes par les services metier (beneficiaires et virements), execute ces outils
 * via le protocole MCP puis synthetise une reponse en langage naturel.</p>
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ChatbotServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChatbotServiceApplication.class, args);
    }
}
