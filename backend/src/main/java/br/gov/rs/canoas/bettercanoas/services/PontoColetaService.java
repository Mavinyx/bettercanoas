package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.pontocoleta.PontoColetaDTO;
import br.gov.rs.canoas.bettercanoas.domain.pontocoleta.PontoColetaRepository;
import br.gov.rs.canoas.bettercanoas.infra.exception.PontoColetaNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Regras de consulta pública de pontos de coleta.
 */
@Service
public class PontoColetaService {

    private final PontoColetaRepository pontoColetaRepository;

    public PontoColetaService(PontoColetaRepository pontoColetaRepository) {
        this.pontoColetaRepository = pontoColetaRepository;
    }

    @Transactional(readOnly = true)
    public List<PontoColetaDTO> findAll(String bairroSlug, String materialSlug) {
        String normalizedBairro = StringUtils.hasText(bairroSlug) ? bairroSlug.trim() : null;
        String normalizedMaterial = StringUtils.hasText(materialSlug) ? materialSlug.trim() : null;
        return pontoColetaRepository.findAllFiltered(normalizedBairro, normalizedMaterial).stream()
                .map(PontoColetaDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public PontoColetaDTO findBySlug(String slug) {
        return pontoColetaRepository.findBySlug(slug)
                .map(PontoColetaDTO::fromEntity)
                .orElseThrow(() -> new PontoColetaNotFoundException(slug));
    }
}
