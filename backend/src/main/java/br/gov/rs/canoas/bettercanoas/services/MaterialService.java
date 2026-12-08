package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.material.Material;
import br.gov.rs.canoas.bettercanoas.domain.material.MaterialDTO;
import br.gov.rs.canoas.bettercanoas.domain.material.MaterialRepository;
import br.gov.rs.canoas.bettercanoas.infra.exception.MaterialNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MaterialService {

    private final MaterialRepository materialRepository;

    public MaterialService(MaterialRepository materialRepository) {
        this.materialRepository = materialRepository;
    }

    @Transactional(readOnly = true)
    public List<MaterialDTO> findAll() {
        return materialRepository.findAllByOrderByNomeAsc().stream()
                .map(MaterialDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public MaterialDTO findBySlug(String slug) {
        Material material = materialRepository.findBySlug(slug)
                .orElseThrow(() -> new MaterialNotFoundException(slug));
        return MaterialDTO.fromEntity(material);
    }
}
