package br.gov.rs.canoas.bettercanoas.infra.ai;

import br.gov.rs.canoas.bettercanoas.domain.ai.AiAnalysisResult;
import br.gov.rs.canoas.bettercanoas.domain.ai.MaterialIdentificacaoResult;
import org.springframework.ai.content.Media;

public interface AiProvider {

    String name();

    AiAnalysisResult analyze(Media media);

    default MaterialIdentificacaoResult identifyMaterial(Media media) {
        throw new UnsupportedOperationException("Identificação de material não suportada por este provedor");
    }
}
