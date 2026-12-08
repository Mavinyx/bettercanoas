package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.inimigo.Inimigo;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.InimigoRepository;
import br.gov.rs.canoas.bettercanoas.domain.report.CategoriaLixo;
import br.gov.rs.canoas.bettercanoas.domain.report.DenunciaLixoRepository;
import br.gov.rs.canoas.bettercanoas.domain.report.ReportResponseDTO;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;
import br.gov.rs.canoas.bettercanoas.domain.user.User;
import br.gov.rs.canoas.bettercanoas.domain.user.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "ai.provider.api-key=test-key")
@Transactional
class ReportServiceIntegrationTest {

    private static final GeometryFactory GEOMETRY_FACTORY =
            new GeometryFactory(new PrecisionModel(), 4326);

    @Autowired
    private ReportService reportService;

    @Autowired
    private DenunciaLixoRepository denunciaLixoRepository;

    @Autowired
    private InimigoRepository inimigoRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void devePersistirDenunciaRejeitadaSemInimigoNoBanco() {
        User usuario = userRepository.saveAndFlush(new User(
                "teste-rejeitada-" + UUID.randomUUID(),
                "senha-hash",
                "Usuario Teste",
                Set.of()
        ));

        reportService.salvarDenuncia(
                LocalDateTime.now(),
                "Rua Teste, 123",
                usuario,
                StatusDenuncia.REJECTED_AI,
                GEOMETRY_FACTORY.createPoint(new Coordinate(-51.1836, -29.9177)),
                CategoriaLixo.NAO_IDENTIFICADO,
                1,
                "A imagem enviada não apresenta descarte irregular de lixo.",
                null,
                null
        );

        denunciaLixoRepository.flush();
        entityManager.clear();

        List<ReportResponseDTO> reports = reportService.getAllReportsByUser(usuario);
        assertEquals(1, reports.size());
        ReportResponseDTO saved = reports.get(0);
        assertFalse(saved.valido());
        assertNull(saved.inimigo());
        assertEquals("A imagem enviada não apresenta descarte irregular de lixo.", saved.justificativaIa());
    }

    @Test
    void devePersistirDenunciaValidadaComInimigoNoBanco() {
        User usuario = userRepository.saveAndFlush(new User(
                "teste-validada-" + UUID.randomUUID(),
                "senha-hash",
                "Usuario Teste",
                Set.of()
        ));
        Inimigo inimigo = inimigoRepository.findAll().stream()
                .findFirst()
                .orElseThrow();
        int hpAntes = inimigo.getHpAtual();

        Integer dano = reportService.salvarDenuncia(
                LocalDateTime.now(),
                "Rua Teste, 456",
                usuario,
                StatusDenuncia.VALIDATED,
                GEOMETRY_FACTORY.createPoint(new Coordinate(-51.1836, -29.9177)),
                CategoriaLixo.ENTULHO,
                3,
                "Entulho acumulado em via pública.",
                "reports/teste.jpg",
                inimigo
        );

        denunciaLixoRepository.flush();
        entityManager.clear();

        List<ReportResponseDTO> reports = reportService.getAllReportsByUser(usuario);
        assertEquals(1, reports.size());
        ReportResponseDTO saved = reports.get(0);
        assertTrue(saved.valido());
        assertNotNull(saved.inimigo());
        assertEquals(inimigo.getId(), saved.inimigo().id());
        assertEquals(dano, saved.dano());

        Inimigo inimigoAtualizado = inimigoRepository.findById(Long.valueOf(inimigo.getId())).orElseThrow();
        assertEquals(Math.max(0, hpAntes - dano), inimigoAtualizado.getHpAtual());
    }
}
