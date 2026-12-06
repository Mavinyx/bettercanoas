package br.gov.rs.canoas.bettercanoas.controllers;

import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroDTO;
import br.gov.rs.canoas.bettercanoas.services.BairroService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bairros")
public class BairroController {
    private final BairroService bairroService;

    public BairroController(BairroService bairroService) {
        this.bairroService = bairroService;
    }

    @GetMapping
    public ResponseEntity<List<BairroDTO>> getBairros() {
        return ResponseEntity.ok(bairroService.findAll());
    }

    @GetMapping("/{slug}")
    public ResponseEntity<BairroDTO> getBairroBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(bairroService.findBySlug(slug));
    }
}
