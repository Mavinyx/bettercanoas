package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.report.InspectorImagePayload;
import br.gov.rs.canoas.bettercanoas.domain.user.User;
import br.gov.rs.canoas.bettercanoas.infra.exception.DenunciaNotFoundException;
import br.gov.rs.canoas.bettercanoas.infra.exception.ImageStorageException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final S3Client s3Client;
    private final String r2Bucket;

    public FileStorageService() {
        this(null, null);
    }

    FileStorageService(S3Client s3Client, String r2Bucket) {
        this.s3Client = s3Client;
        this.r2Bucket = r2Bucket;
    }

    @Autowired
    public FileStorageService(
            @Value("${app.storage.r2.endpoint:}") String r2Endpoint,
            @Value("${app.storage.r2.bucket:}") String r2Bucket,
            @Value("${app.storage.r2.access-key-id:}") String r2AccessKeyId,
            @Value("${app.storage.r2.secret-access-key:}") String r2SecretAccessKey,
            @Value("${app.storage.r2.region:auto}") String r2Region
    ) {
        if (StringUtils.hasText(r2Endpoint)
                && StringUtils.hasText(r2Bucket)
                && StringUtils.hasText(r2AccessKeyId)
                && StringUtils.hasText(r2SecretAccessKey)) {
            String region = StringUtils.hasText(r2Region) ? r2Region.trim() : "auto";
            this.s3Client = S3Client.builder()
                    .endpointOverride(URI.create(r2Endpoint.trim()))
                    .region(Region.of(region))
                    .credentialsProvider(StaticCredentialsProvider.create(
                            AwsBasicCredentials.create(r2AccessKeyId.trim(), r2SecretAccessKey.trim())))
                    .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
                    .build();
            this.r2Bucket = r2Bucket.trim();
        } else {
            this.s3Client = null;
            this.r2Bucket = null;
        }
    }

    public String storeImage(Path temporaryImage, String originalFilename) {
        try {
            User usuario = getUsuarioLogado();
            String nomeUnico = UUID.randomUUID() + "_" + sanitizeFilename(originalFilename) + ".jpg";

            if (s3Client != null) {
                String objectKey = "uploads/" + usuario.getId() + "/" + nomeUnico;
                PutObjectRequest request = PutObjectRequest.builder()
                        .bucket(r2Bucket)
                        .key(objectKey)
                        .contentType(MediaType.IMAGE_JPEG_VALUE)
                        .build();
                s3Client.putObject(request, RequestBody.fromFile(temporaryImage));
                return objectKey;
            }

            Path pastaUploads = Paths.get(
                    System.getProperty("user.home"), "trash-busters", "uploads",
                    usuario.getId().toString());
            Files.createDirectories(pastaUploads);

            Path caminhoCompleto = pastaUploads.resolve(nomeUnico);
            Files.move(temporaryImage, caminhoCompleto, StandardCopyOption.REPLACE_EXISTING);
            return caminhoCompleto.toString();
        } catch (Exception e) {
            throw new ImageStorageException("Erro ao tentar salvar a imagem", e);
        }
    }

    public InspectorImagePayload loadImage(Long denunciaId, String caminhoImagem) {
        if (!StringUtils.hasText(caminhoImagem)) {
            throw new DenunciaNotFoundException(denunciaId);
        }

        if (s3Client != null) {
            return loadFromR2(denunciaId, caminhoImagem);
        }
        return loadFromLocalDisk(denunciaId, caminhoImagem);
    }

    private InspectorImagePayload loadFromR2(Long denunciaId, String objectKey) {
        try {
            GetObjectRequest request = GetObjectRequest.builder()
                    .bucket(r2Bucket)
                    .key(objectKey)
                    .build();
            ResponseInputStream<GetObjectResponse> stream = s3Client.getObject(request);
            MediaType mediaType = parseMediaType(stream.response().contentType());
            return new InspectorImagePayload(new InputStreamResource(stream), mediaType);
        } catch (NoSuchKeyException e) {
            throw new DenunciaNotFoundException(denunciaId);
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                throw new DenunciaNotFoundException(denunciaId);
            }
            throw new ImageStorageException("Erro ao carregar imagem do armazenamento", e);
        }
    }

    private InspectorImagePayload loadFromLocalDisk(Long denunciaId, String caminhoImagem) {
        Path path = Paths.get(caminhoImagem).normalize();
        if (!Files.exists(path) || !Files.isRegularFile(path) || !Files.isReadable(path)) {
            throw new DenunciaNotFoundException(denunciaId);
        }

        MediaType mediaType = MediaType.IMAGE_JPEG;
        try {
            mediaType = parseMediaType(Files.probeContentType(path));
        } catch (IOException ignored) {
            // Mantém IMAGE_JPEG como fallback
        }

        return new InspectorImagePayload(new FileSystemResource(path), mediaType);
    }

    private MediaType parseMediaType(String contentType) {
        if (!StringUtils.hasText(contentType)) {
            return MediaType.IMAGE_JPEG;
        }
        try {
            return MediaType.parseMediaType(contentType);
        } catch (IllegalArgumentException ignored) {
            return MediaType.IMAGE_JPEG;
        }
    }

    private String sanitizeFilename(String filename) {
        if (filename == null || filename.isBlank()) {
            return "imagem";
        }
        String baseName = Paths.get(filename).getFileName().toString();
        return baseName.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private User getUsuarioLogado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        assert auth != null;
        return (User) auth.getPrincipal();
    }
}
