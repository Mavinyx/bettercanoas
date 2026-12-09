package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.report.InspectorImagePayload;
import br.gov.rs.canoas.bettercanoas.domain.user.User;
import br.gov.rs.canoas.bettercanoas.infra.exception.DenunciaNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.http.AbortableInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FileStorageServiceTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateUser(Long id) {
        User usuario = new User("denunciante", "hash", "Denunciante", Set.of());
        ReflectionTestUtils.setField(usuario, "id", id);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities())
        );
    }

    @Test
    void deveEnviarParaR2ERetornarObjectKeyQuandoConfigurado(@TempDir Path tempDir) throws Exception {
        S3Client s3Client = mock(S3Client.class);
        when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
                .thenReturn(PutObjectResponse.builder().build());

        authenticateUser(42L);
        Path arquivoTemp = tempDir.resolve("otimizada.jpg");
        Files.write(arquivoTemp, new byte[]{1, 2, 3, 4});

        FileStorageService service = new FileStorageService(s3Client, "bettercanoas");
        String objectKey = service.storeImage(arquivoTemp, "foto lixo.png");

        ArgumentCaptor<PutObjectRequest> requestCaptor = ArgumentCaptor.forClass(PutObjectRequest.class);
        verify(s3Client).putObject(requestCaptor.capture(), any(RequestBody.class));

        PutObjectRequest captured = requestCaptor.getValue();
        assertEquals("bettercanoas", captured.bucket());
        assertEquals(objectKey, captured.key());
        assertTrue(objectKey.startsWith("uploads/42/"));
        assertTrue(objectKey.endsWith("_foto_lixo.png.jpg"));
        assertEquals("image/jpeg", captured.contentType());
    }

    @Test
    void deveCarregarImagemDoR2QuandoConfigurado() throws Exception {
        S3Client s3Client = mock(S3Client.class);
        GetObjectResponse response = GetObjectResponse.builder()
                .contentType("image/jpeg")
                .build();
        ResponseInputStream<GetObjectResponse> stream = new ResponseInputStream<>(
                response,
                AbortableInputStream.create(new ByteArrayInputStream(new byte[]{10, 20, 30}))
        );
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(stream);

        FileStorageService service = new FileStorageService(s3Client, "bettercanoas");
        InspectorImagePayload payload = service.loadImage(7L, "uploads/42/foto.jpg");

        ArgumentCaptor<GetObjectRequest> requestCaptor = ArgumentCaptor.forClass(GetObjectRequest.class);
        verify(s3Client).getObject(requestCaptor.capture());
        assertEquals("bettercanoas", requestCaptor.getValue().bucket());
        assertEquals("uploads/42/foto.jpg", requestCaptor.getValue().key());
        assertEquals(MediaType.IMAGE_JPEG, payload.mediaType());
        assertArrayEquals(new byte[]{10, 20, 30}, payload.resource().getInputStream().readAllBytes());
    }

    @Test
    void deveLancarDenunciaNotFoundQuandoObjetoNaoExistirNoR2() {
        S3Client s3Client = mock(S3Client.class);
        when(s3Client.getObject(any(GetObjectRequest.class)))
                .thenThrow(NoSuchKeyException.builder().message("Not found").build());

        FileStorageService service = new FileStorageService(s3Client, "bettercanoas");

        assertThrows(DenunciaNotFoundException.class, () -> service.loadImage(9L, "uploads/42/ausente.jpg"));
    }

    @Test
    void deveUsarDiscoLocalComoFallbackQuandoR2NaoEstiverConfigurado(@TempDir Path tempDir) throws Exception {
        FileStorageService service = new FileStorageService();
        Path arquivo = tempDir.resolve("local.jpg");
        Files.write(arquivo, new byte[]{5, 6, 7});

        InspectorImagePayload payload = service.loadImage(1L, arquivo.toString());
        assertTrue(payload.resource().exists());

        assertThrows(DenunciaNotFoundException.class,
                () -> service.loadImage(2L, tempDir.resolve("inexistente.jpg").toString()));
    }
}
