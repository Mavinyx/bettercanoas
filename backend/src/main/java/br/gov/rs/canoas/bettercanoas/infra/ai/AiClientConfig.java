package br.gov.rs.canoas.bettercanoas.infra.ai;

import com.google.genai.Client;
import com.google.genai.types.HttpOptions;
import com.google.genai.types.HttpRetryOptions;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.ai.model.tool.DefaultToolCallingManager;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.logging.Logger;

@Configuration
public class AiClientConfig {

    private static final Logger LOGGER = Logger.getLogger(AiClientConfig.class.getName());
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(30);

    @Bean
    @Order(0)
    @ConditionalOnExpression("!'${ai.groq.api-key:}'.trim().isEmpty()")
    public AiProvider groqPrimaryAiProvider(
            @Value("${ai.groq.api-key:}") String apiKeyProperty,
            @Value("${ai.groq.base-url:https://api.groq.com/openai/v1}") String baseUrl,
            @Value("${ai.groq.model:qwen/qwen3.8-27b}") String modelName
    ) {
        String apiKey = resolveApiKey(apiKeyProperty, "GROQ_API_KEY");
        LOGGER.info("=== [BETTERCANOAS AI] Provedor primário Groq (" + modelName + ") ===");

        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .model(modelName)
                .temperature(0.0)
                .timeout(REQUEST_TIMEOUT)
                .maxRetries(0)
                .build();

        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .options(options)
                .observationRegistry(ObservationRegistry.NOOP)
                .build();

        return new SpringAiProvider(ChatClient.builder(chatModel).build(), "groq-primary(" + modelName + ")");
    }

    @Bean
    @Order(1)
    @ConditionalOnExpression("!'${ai.provider.api-key:}'.trim().isEmpty()")
    public AiProvider googleFallbackAiProvider(
            @Value("${ai.provider.api-key:}") String apiKeyProperty,
            @Value("${ai.provider.name:default}") String providerName,
            @Value("${ai.provider.fallback-model:gemini-flash-lite-latest}") String fallbackModel
    ) {
        String apiKey = resolveApiKey(apiKeyProperty, "AI_API_KEY");
        LOGGER.info("=== [BETTERCANOAS AI] Provedor de fallback Google GenAI (" + fallbackModel + ") ===");

        Client client = Client.builder()
                .apiKey(apiKey)
                .httpOptions(HttpOptions.builder()
                        .timeout((int) REQUEST_TIMEOUT.toMillis())
                        .retryOptions(HttpRetryOptions.builder().attempts(1).build())
                        .build())
                .build();

        GoogleGenAiChatOptions options = GoogleGenAiChatOptions.builder()
                .model(fallbackModel)
                .temperature(0.0)
                .build();

        GoogleGenAiChatModel chatModel = new GoogleGenAiChatModel(
                client,
                options,
                DefaultToolCallingManager.builder().build(),
                new RetryTemplate(RetryPolicy.withMaxRetries(0)),
                ObservationRegistry.NOOP
        );

        return new SpringAiProvider(ChatClient.builder(chatModel).build(), providerName + "-fallback(" + fallbackModel + ")");
    }

    private String resolveApiKey(String propertyValue, String envVarName) {
        if (StringUtils.hasText(propertyValue) && !propertyValue.startsWith("${")) {
            return propertyValue.trim();
        }
        String envValue = System.getenv(envVarName);
        if (StringUtils.hasText(envValue)) {
            return envValue.trim();
        }
        throw new IllegalStateException("Chave de API não encontrada para " + envVarName);
    }
}
