package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroRepository;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.Inimigo;
import br.gov.rs.canoas.bettercanoas.domain.report.CategoriaLixo;
import br.gov.rs.canoas.bettercanoas.domain.report.DenunciaLixo;
import br.gov.rs.canoas.bettercanoas.domain.report.DenunciaLixoRepository;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorImagePayload;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorReportDetailDTO;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusInimigo;
import br.gov.rs.canoas.bettercanoas.domain.user.User;
import br.gov.rs.canoas.bettercanoas.infra.exception.DenunciaNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class InspectorServiceTest {

    private static final GeometryFactory GEOMETRY_FACTORY =
            new GeometryFactory(new PrecisionModel(), 4326);

    private DenunciaLixo buildDenuncia(Integer id, StatusDenuncia status, String caminhoImagem) {
        Bairro bairro = new Bairro();
        bairro.setId(1L);
        bairro.setNome("Centro");

        Inimigo inimigo = new Inimigo("Inimigo Centro", 500, 350, StatusInimigo.ATIVO, bairro);
        inimigo.setId(10);

        User usuario = new User("player1", "hash", "Jogador", Set.of());
        usuario.receberXp(150);

        DenunciaLixo denuncia = new DenunciaLixo();
        denuncia.setId(id);
        denuncia.setCriadoEm(LocalDateTime.now());
        denuncia.setEndereco("Rua Teste, 123");
        denuncia.setCoordenadas(GEOMETRY_FACTORY.createPoint(new Coordinate(-51.1836, -29.9177)));
        denuncia.setStatus(status);
        denuncia.setCategoria(CategoriaLixo.ENTULHO);
        denuncia.setSeveridade(3);
        denuncia.setDano(150);
        denuncia.setJustificativaIa("Entulho acumulado");
        denuncia.setCaminhoImagem(caminhoImagem);
        denuncia.setUsuario(usuario);
        denuncia.setInimigo(inimigo);
        return denuncia;
    }

    @Test
    void deveMarcarDenunciaValidadaComoLimpaSemAlterarDanoXpOuHpDoInimigo() {
        DenunciaLixoRepository denunciaRepo = mock(DenunciaLixoRepository.class);
        BairroRepository bairroRepo = mock(BairroRepository.class);
        InspectorService service = new InspectorService(denunciaRepo, bairroRepo);

        DenunciaLixo denuncia = buildDenuncia(1, StatusDenuncia.VALIDATED, "/tmp/img.jpg");
        when(denunciaRepo.findById(1L)).thenReturn(Optional.of(denuncia));
        when(denunciaRepo.save(any(DenunciaLixo.class))).thenAnswer(inv -> inv.getArgument(0));

        InspectorReportDetailDTO result = service.updateStatus(1L, StatusDenuncia.CLEANED);

        assertEquals(StatusDenuncia.CLEANED, result.status());
        assertEquals(150, denuncia.getDano());
        assertEquals(150, denuncia.getUsuario().getXp());
        assertEquals(350, denuncia.getInimigo().getHpAtual());
        assertEquals(StatusInimigo.ATIVO, denuncia.getInimigo().getStatus());
        verify(denunciaRepo).save(denuncia);
    }

    @Test
    void deveSerIdempotenteQuandoDenunciaJaEstiverLimpa() {
        DenunciaLixoRepository denunciaRepo = mock(DenunciaLixoRepository.class);
        BairroRepository bairroRepo = mock(BairroRepository.class);
        InspectorService service = new InspectorService(denunciaRepo, bairroRepo);

        DenunciaLixo denuncia = buildDenuncia(2, StatusDenuncia.CLEANED, null);
        when(denunciaRepo.findById(2L)).thenReturn(Optional.of(denuncia));

        InspectorReportDetailDTO result = service.updateStatus(2L, StatusDenuncia.CLEANED);

        assertEquals(StatusDenuncia.CLEANED, result.status());
        verify(denunciaRepo, never()).save(any());
    }

    @Test
    void deveRejeitarTransicaoDeRejectedAiOuStatusInvalido() {
        DenunciaLixoRepository denunciaRepo = mock(DenunciaLixoRepository.class);
        BairroRepository bairroRepo = mock(BairroRepository.class);
        InspectorService service = new InspectorService(denunciaRepo, bairroRepo);

        DenunciaLixo rejeitada = buildDenuncia(3, StatusDenuncia.REJECTED_AI, null);
        when(denunciaRepo.findById(3L)).thenReturn(Optional.of(rejeitada));

        assertThrows(IllegalArgumentException.class, () -> service.updateStatus(3L, StatusDenuncia.CLEANED));
        assertThrows(IllegalArgumentException.class, () -> service.updateStatus(3L, StatusDenuncia.VALIDATED));
        verify(denunciaRepo, never()).save(any());
    }

    @Test
    void deveLancar404QuandoDenunciaOuImagemNaoExistir(@TempDir Path tempDir) throws Exception {
        DenunciaLixoRepository denunciaRepo = mock(DenunciaLixoRepository.class);
        BairroRepository bairroRepo = mock(BairroRepository.class);
        InspectorService service = new InspectorService(denunciaRepo, bairroRepo);

        when(denunciaRepo.findById(999L)).thenReturn(Optional.empty());
        assertThrows(DenunciaNotFoundException.class, () -> service.updateStatus(999L, StatusDenuncia.CLEANED));
        assertThrows(DenunciaNotFoundException.class, () -> service.getReportDetail(999L));
        assertThrows(DenunciaNotFoundException.class, () -> service.getReportImage(999L));

        DenunciaLixo semArquivo = buildDenuncia(4, StatusDenuncia.VALIDATED, tempDir.resolve("nao-existe.jpg").toString());
        when(denunciaRepo.findById(4L)).thenReturn(Optional.of(semArquivo));
        assertThrows(DenunciaNotFoundException.class, () -> service.getReportImage(4L));

        Path arquivoReal = tempDir.resolve("foto.jpg");
        Files.write(arquivoReal, new byte[]{10, 20, 30});
        DenunciaLixo comArquivo = buildDenuncia(5, StatusDenuncia.VALIDATED, arquivoReal.toString());
        when(denunciaRepo.findById(5L)).thenReturn(Optional.of(comArquivo));

        InspectorImagePayload payload = service.getReportImage(5L);
        assertTrue(payload.resource().exists());
    }
}
