package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.ai.AiAnalysisResult;
import br.gov.rs.canoas.bettercanoas.domain.ai.MaterialIdentificacaoResult;
import org.springframework.ai.content.Media;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeType;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;

@Service
public class AiAnalysisService {

    private final AiProviderChain providerChain;

    public AiAnalysisService(AiProviderChain providerChain) {
        this.providerChain = providerChain;
    }

    public AiAnalysisResult analisarImagem(Media imagem) {
        return providerChain.analyze(imagem);
    }

    public MaterialIdentificacaoResult identificarMaterial(Media imagem) {
        return providerChain.identifyMaterial(imagem);
    }

    public static class AiUnavailableException extends RuntimeException {
        public AiUnavailableException(Throwable cause) {
            super("Não foi possível analisar a imagem com os provedores de IA configurados", cause);
        }
    }

    public Media getMedia(Path imagePath) {
        Resource resource = new FileSystemResource(imagePath);
        return new Media(MimeType.valueOf("image/jpeg"), resource);
    }

    public Media getMedia(MultipartFile file) {
        try {
            String contentType = file.getContentType() != null ? file.getContentType() : "image/jpeg";
            return new Media(MimeType.valueOf(contentType), new ByteArrayResource(file.getBytes()));
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível ler a imagem enviada", e);
        }
    }
}
