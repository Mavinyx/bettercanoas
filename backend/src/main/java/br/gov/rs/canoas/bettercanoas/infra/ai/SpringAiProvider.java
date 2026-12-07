package br.gov.rs.canoas.bettercanoas.infra.ai;

import br.gov.rs.canoas.bettercanoas.domain.ai.AiAnalysisResult;
import br.gov.rs.canoas.bettercanoas.domain.ai.MaterialIdentificacaoResult;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.content.Media;

public class SpringAiProvider implements AiProvider {

    private static final String INSTRUCTION =
            """
            Você é o analisador de descarte irregular de lixo da plataforma BetterCanoas.
            Examine a imagem enviada e determine:
            1. "valido": true se houver descarte irregular/acumulado de lixo visível na imagem; false caso contrário.
            2. "categoria": exclusivamente PLASTICO, METAL, ORGANICO, PAPEL, VIDRO, REJEITO,
               ENTULHO, ELETRONICO, HOSPITALAR ou NAO_IDENTIFICADO.
            3. "severidade": um inteiro de 1 a 5 indicando a gravidade e volume do descarte.
            4. "justificativa": uma frase concisa justificando sua decisão.
            O retorno deve ser exclusivamente um objeto JSON com os campos valido, categoria,
            severidade e justificativa.
            """;

    private static final String IDENTIFY_MATERIAL_INSTRUCTION =
            """
            Você é o identificador de materiais para descarte da plataforma BetterCanoas.
            Examine a imagem enviada e identifique qual tipo de resíduo principal aparece para descarte:
            1. "identificado": true se for possível identificar um resíduo/material na imagem; false caso contrário.
            2. "materialSlug": exclusivamente um dos slugs abaixo (ou null se identificado=false):
               restos-alimentos, poda-jardinagem, papel-papelao, plastico, vidro, metal, madeira,
               moveis-volumosos, eletroeletronicos, pilhas-baterias, lampadas, entulho-obra,
               gesso-amianto, rejeitos, oleo-cozinha, residuos-perigosos, hospitalar.
            3. "categoria": nome curto da categoria (ex.: "Reciclável", "Orgânico", "Eletrônico", "Perigoso", "Volumoso").
            4. "justificativa": uma frase curta em português orientando o usuário sobre o material identificado.
            O retorno deve ser exclusivamente um objeto JSON com os campos identificado, materialSlug,
            categoria e justificativa.
            """;

    private final ChatClient chatClient;
    private final String providerName;

    public SpringAiProvider(ChatClient chatClient, String providerName) {
        this.chatClient = chatClient;
        this.providerName = providerName;
    }

    @Override
    public String name() {
        return providerName;
    }

    @Override
    public AiAnalysisResult analyze(Media media) {
        return chatClient.prompt()
                .system(INSTRUCTION)
                .user(user -> user.text("Classifique esta imagem.").media(media))
                .call()
                .entity(AiAnalysisResult.class);
    }

    @Override
    public MaterialIdentificacaoResult identifyMaterial(Media media) {
        return chatClient.prompt()
                .system(IDENTIFY_MATERIAL_INSTRUCTION)
                .user(user -> user.text("Identifique o material principal nesta imagem.").media(media))
                .call()
                .entity(MaterialIdentificacaoResult.class);
    }
}
