package br.gov.rs.canoas.bettercanoas.controllers;

import br.gov.rs.canoas.bettercanoas.domain.ai.MaterialIdentificacaoResult;
import br.gov.rs.canoas.bettercanoas.infra.exception.ApiErrorDTO;
import br.gov.rs.canoas.bettercanoas.services.AiAnalysisService;
import org.springframework.ai.content.Media;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/pontos-coleta")
public class MaterialIdentificationController {

    private static final long MAX_FILE_SIZE_BYTES = 15L * 1024 * 1024;

    private final AiAnalysisService aiAnalysisService;

    public MaterialIdentificationController(AiAnalysisService aiAnalysisService) {
        this.aiAnalysisService = aiAnalysisService;
    }

    @PostMapping(value = "/identificar-material", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> identificarMaterial(@RequestParam("imagem") MultipartFile imagem) {
        if (imagem == null || imagem.isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiErrorDTO(
                    HttpStatus.BAD_REQUEST.value(),
                    "Imagem obrigatória",
                    "Envie uma foto válida para identificar o material."
            ));
        }

        String contentType = imagem.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest().body(new ApiErrorDTO(
                    HttpStatus.BAD_REQUEST.value(),
                    "Formato inválido",
                    "Envie um arquivo de imagem válido (JPG, PNG ou WebP)."
            ));
        }

        if (imagem.getSize() > MAX_FILE_SIZE_BYTES) {
            return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE).body(new ApiErrorDTO(
                    HttpStatus.CONTENT_TOO_LARGE.value(),
                    "Arquivo muito grande",
                    "A imagem enviada excede o tamanho máximo permitido (15 MB)."
            ));
        }

        Media media = aiAnalysisService.getMedia(imagem);
        MaterialIdentificacaoResult result = aiAnalysisService.identificarMaterial(media);
        return ResponseEntity.ok(result);
    }
}
