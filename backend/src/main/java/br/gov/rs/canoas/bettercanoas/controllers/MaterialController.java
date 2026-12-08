package br.gov.rs.canoas.bettercanoas.controllers;

import br.gov.rs.canoas.bettercanoas.domain.material.MaterialDTO;
import br.gov.rs.canoas.bettercanoas.services.MaterialService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/materiais")
public class MaterialController {

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping
    public ResponseEntity<List<MaterialDTO>> getMateriais() {
        return ResponseEntity.ok(materialService.findAll());
    }

    @GetMapping("/{slug}")
    public ResponseEntity<MaterialDTO> getMaterialBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(materialService.findBySlug(slug));
    }
}
