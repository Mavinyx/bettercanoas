package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.ai.AiAnalysisResult;
import br.gov.rs.canoas.bettercanoas.domain.ai.MaterialIdentificacaoResult;
import br.gov.rs.canoas.bettercanoas.infra.ai.AiProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.ai.content.Media;

import java.util.List;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class AiProviderChain {

    private static final Logger LOGGER = Logger.getLogger(AiProviderChain.class.getName());
    private final List<AiProvider> providers;

    public AiProviderChain(List<AiProvider> providers) {
        if (CollectionUtils.isEmpty(providers)) {
            throw new IllegalStateException("Nenhum provedor de IA foi configurado");
        }
        this.providers = List.copyOf(providers);
    }

    public AiAnalysisResult analyze(Media media) {
        return executeWithFallback(provider -> provider.analyze(media));
    }

    public MaterialIdentificacaoResult identifyMaterial(Media media) {
        return executeWithFallback(provider -> provider.identifyMaterial(media));
    }

    private <T> T executeWithFallback(Function<AiProvider, T> action) {
        RuntimeException lastFailure = null;

        for (AiProvider provider : providers) {
            try {
                return action.apply(provider);
            } catch (RuntimeException exception) {
                lastFailure = exception;
                LOGGER.log(Level.WARNING,
                        "Provedor de IA '" + provider.name() + "' falhou; tentando o próximo provedor",
                        exception);
            }
        }

        throw new AiAnalysisService.AiUnavailableException(lastFailure);
    }
}
