package com.example.cv_analyzer;

import com.azure.ai.openai.OpenAIClient;
import com.azure.ai.openai.OpenAIClientBuilder;
import com.azure.ai.openai.models.ChatCompletions;
import com.azure.ai.openai.models.ChatCompletionsOptions;
import com.azure.ai.openai.models.ChatRequestMessage;
import com.azure.ai.openai.models.ChatRequestSystemMessage;
import com.azure.ai.openai.models.ChatRequestUserMessage;
import com.azure.core.credential.AzureKeyCredential;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CvAnalyzerService {

    private static final String SYSTEM_PROMPT =
            "Tu es un assistant d'analyse de CV. Extrais de manière structurée et concise : "
            + "1) Nom et coordonnées, 2) Compétences techniques, 3) Formation, 4) Expériences, 5) Résumé en 2 lignes.";

    private final OpenAIClient client;
    private final String deployment;

    public CvAnalyzerService(
            @Value("${azure.openai.endpoint:}") String endpointProp,
            @Value("${azure.openai.api-key:}") String apiKeyProp,
            @Value("${azure.openai.deployment:gpt-4o}") String deploymentProp) {
        String endpoint = firstNonBlank(endpointProp, System.getenv("AZURE_OPENAI_ENDPOINT"));
        String apiKey = firstNonBlank(apiKeyProp, System.getenv("AZURE_OPENAI_KEY"));
        String dep = firstNonBlank(deploymentProp, System.getenv("AZURE_OPENAI_DEPLOYMENT"));

        this.deployment = (dep == null) ? "gpt-4o" : dep;

        if (endpoint != null && apiKey != null) {
            this.client = new OpenAIClientBuilder()
                    .endpoint(endpoint)
                    .credential(new AzureKeyCredential(apiKey))
                    .buildClient();
        } else {
            this.client = null;
        }
    }

    private static String firstNonBlank(String a, String b) {
        if (a != null && !a.isBlank()) {
            return a.trim();
        }
        if (b != null && !b.isBlank()) {
            return b.trim();
        }
        return null;
    }

    public String analyserCv(String texteCv) {
        if (client == null) {
            throw new IllegalStateException(
                    "Configuration Azure OpenAI manquante (AZURE_OPENAI_ENDPOINT / AZURE_OPENAI_KEY).");
        }

        List<ChatRequestMessage> messages = List.of(
                new ChatRequestSystemMessage(SYSTEM_PROMPT),
                new ChatRequestUserMessage("Analyse ce CV :\n" + texteCv)
        );

        ChatCompletionsOptions options = new ChatCompletionsOptions(messages)
                .setTemperature(0.2);

        ChatCompletions completions = client.getChatCompletions(deployment, options);
        return completions.getChoices().get(0).getMessage().getContent();
    }
}