package br.gov.rs.canoas.bettercanoas.controllers;

import br.gov.rs.canoas.bettercanoas.domain.pontocoleta.PontoColetaDTO;
import br.gov.rs.canoas.bettercanoas.services.PontoColetaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pontos-coleta")
public class PontoColetaController {

    private final PontoColetaService pontoColetaService;

    public PontoColetaController(PontoColetaService pontoColetaService) {
        this.pontoColetaService = pontoColetaService;
    }

    @GetMapping
    public ResponseEntity<List<PontoColetaDTO>> getPontosColeta(
            @RequestParam(required = false) String bairro,
            @RequestParam(required = false) String material
    ) {
        return ResponseEntity.ok(pontoColetaService.findAll(bairro, material));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<PontoColetaDTO> getPontoColetaBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(pontoColetaService.findBySlug(slug));
    }
}
