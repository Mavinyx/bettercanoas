package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.inimigo.Inimigo;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.InimigoRepository;
import br.gov.rs.canoas.bettercanoas.domain.report.CategoriaLixo;
import br.gov.rs.canoas.bettercanoas.domain.report.DenunciaLixo;
import br.gov.rs.canoas.bettercanoas.domain.report.DenunciaLixoRepository;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusInimigo;
import br.gov.rs.canoas.bettercanoas.domain.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

class ReportServiceTest {
    @Test
    void devePersistirDenunciaEAplicarDanoAoInimigo() {
        DenunciaLixoRepository repository = mock(DenunciaLixoRepository.class);
        InimigoRepository inimigoRepository = mock(InimigoRepository.class);
        UserRepository userRepository = mock(UserRepository.class);

        ReportService service = new ReportService(repository, inimigoRepository, userRepository);
        Inimigo inimigo = new Inimigo("Inimigo Teste", 500, 200, StatusInimigo.ATIVO, null);

        service.salvarDenuncia(
                LocalDateTime.now(),
                "Rua Exemplo, 100",
                null,
                StatusDenuncia.VALIDATED,
                new GeometryFactory(new PrecisionModel(), 4326).createPoint(new Coordinate(-51.1836, -29.9177)),
                CategoriaLixo.ENTULHO,
                3,
                "Descarte irregular identificado",
                "imagem.jpg",
                inimigo
        );

        assertEquals(80, inimigo.getHpAtual());
        assertEquals(StatusInimigo.ATIVO, inimigo.getStatus());
        verify(inimigoRepository).save(inimigo);

        ArgumentCaptor<DenunciaLixo> captor = ArgumentCaptor.forClass(DenunciaLixo.class);
        verify(repository).save(captor.capture());
        assertEquals(StatusDenuncia.VALIDATED, captor.getValue().getStatus());
        assertEquals(CategoriaLixo.ENTULHO, captor.getValue().getCategoria());
        assertEquals(3, captor.getValue().getSeveridade());
        assertEquals("imagem.jpg", captor.getValue().getCaminhoImagem());
    }

    @Test
    void devePersistirDenunciaRejeitadaSemAplicarDano() {
        DenunciaLixoRepository repository = mock(DenunciaLixoRepository.class);
        InimigoRepository inimigoRepository = mock(InimigoRepository.class);
        UserRepository userRepository = mock(UserRepository.class);

        ReportService service = new ReportService(repository, inimigoRepository, userRepository);

        service.salvarDenuncia(
                LocalDateTime.now(),
                "Rua Exemplo, 100",
                null,
                StatusDenuncia.REJECTED_AI,
                new GeometryFactory().createPoint(),
                CategoriaLixo.NAO_IDENTIFICADO,
                1,
                "A imagem não contém lixo",
                null,
                null
        );

        ArgumentCaptor<DenunciaLixo> captor = ArgumentCaptor.forClass(DenunciaLixo.class);
        verify(repository).save(captor.capture());
        assertEquals(StatusDenuncia.REJECTED_AI, captor.getValue().getStatus());
        assertNull(captor.getValue().getInimigo());
        assertNull(captor.getValue().getCaminhoImagem());
    }

    @Test
    void deveLimitarHpAZeroEDerrotarInimigoQuandoDanoLetalForAplicado() {
        DenunciaLixoRepository repository = mock(DenunciaLixoRepository.class);
        InimigoRepository inimigoRepository = mock(InimigoRepository.class);
        UserRepository userRepository = mock(UserRepository.class);

        ReportService service = new ReportService(repository, inimigoRepository, userRepository);
        Inimigo inimigo = new Inimigo("Inimigo Teste", 500, 50, StatusInimigo.ATIVO, null);

        service.salvarDenuncia(
                LocalDateTime.now(),
                "Rua Exemplo, 100",
                null,
                StatusDenuncia.VALIDATED,
                new GeometryFactory(new PrecisionModel(), 4326).createPoint(new Coordinate(-51.1836, -29.9177)),
                CategoriaLixo.ENTULHO,
                3,
                "Descarte irregular identificado",
                "imagem.jpg",
                inimigo
        );

        assertEquals(0, inimigo.getHpAtual());
        assertEquals(StatusInimigo.DERROTADO, inimigo.getStatus());
        verify(inimigoRepository).save(inimigo);
    }
}
