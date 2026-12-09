package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroRepository;
import br.gov.rs.canoas.bettercanoas.domain.report.CategoriaLixo;
import br.gov.rs.canoas.bettercanoas.domain.report.DenunciaLixo;
import br.gov.rs.canoas.bettercanoas.domain.report.DenunciaLixoRepository;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorMapItemDTO;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorReportFilterDTO;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorReportSummaryDTO;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;
import br.gov.rs.canoas.bettercanoas.domain.user.User;
import br.gov.rs.canoas.bettercanoas.domain.user.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "ai.provider.api-key=test-key")
@Transactional
class InspectorServiceIntegrationTest {

    private static final GeometryFactory GEOMETRY_FACTORY =
            new GeometryFactory(new PrecisionModel(), 4326);

    @Autowired private InspectorService inspectorService;
    @Autowired private DenunciaLixoRepository denunciaLixoRepository;
    @Autowired private BairroRepository bairroRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private EntityManager entityManager;

    private User usuario;
    private Bairro centro;
    private Bairro outroBairro;

    @BeforeEach
    void setUp() {
        entityManager.createNativeQuery(
                "INSERT INTO status_lixo (id, nome) OVERRIDING SYSTEM VALUE VALUES (3, 'CLEANED') ON CONFLICT DO NOTHING"
        ).executeUpdate();

        usuario = userRepository.saveAndFlush(new User(
                "insp-int-" + UUID.randomUUID(),
                "hash",
                "Usuario Integracao",
                Set.of()
        ));

        List<Bairro> bairros = bairroRepository.findAllByOrderByNomeAsc();
        assertTrue(bairros.size() >= 2);
        centro = bairros.get(0);
        outroBairro = bairros.get(1);
    }

    private DenunciaLixo criarDenuncia(
            Bairro bairro,
            StatusDenuncia status,
            CategoriaLixo categoria,
            int severidade,
            LocalDateTime criadoEm
    ) {
        Point ponto = bairro.getPoligono().getCentroid();
        ponto.setSRID(4326);

        DenunciaLixo denuncia = new DenunciaLixo();
        denuncia.setCriadoEm(criadoEm);
        denuncia.setEndereco("Rua Teste, " + bairro.getNome());
        denuncia.setCoordenadas(GEOMETRY_FACTORY.createPoint(new Coordinate(ponto.getX(), ponto.getY())));
        denuncia.setStatus(status);
        denuncia.setCategoria(categoria);
        denuncia.setSeveridade(severidade);
        denuncia.setDano(80);
        denuncia.setJustificativaIa("Justificativa teste");
        denuncia.setUsuario(usuario);
        return denunciaLixoRepository.saveAndFlush(denuncia);
    }

    @Test
    void deveOcultarRejectedAiPorPadraoEFiltrarPorBairroCategoriaSeveridadeEPeriodo() {
        LocalDateTime agora = LocalDateTime.now();
        DenunciaLixo validadaCentro = criarDenuncia(centro, StatusDenuncia.VALIDATED, CategoriaLixo.ENTULHO, 4, agora.minusDays(1));
        DenunciaLixo limpaCentro = criarDenuncia(centro, StatusDenuncia.CLEANED, CategoriaLixo.PLASTICO, 2, agora.minusDays(3));
        DenunciaLixo rejeitadaCentro = criarDenuncia(centro, StatusDenuncia.REJECTED_AI, CategoriaLixo.ENTULHO, 4, agora.minusDays(1));
        DenunciaLixo validadaOutro = criarDenuncia(outroBairro, StatusDenuncia.VALIDATED, CategoriaLixo.ENTULHO, 4, agora.minusDays(1));

        entityManager.flush();
        entityManager.clear();

        // Filtro padrão: apenas VALIDATED e CLEANED (sem REJECTED_AI)
        List<InspectorMapItemDTO> defaultMap = inspectorService.getMapReports(
                new InspectorReportFilterDTO(null, centro.getId(), null, null, null, null)
        );
        List<Integer> defaultIds = defaultMap.stream().map(InspectorMapItemDTO::id).toList();
        assertTrue(defaultIds.contains(validadaCentro.getId()));
        assertTrue(defaultIds.contains(limpaCentro.getId()));
        assertFalse(defaultIds.contains(rejeitadaCentro.getId()));
        assertFalse(defaultIds.contains(validadaOutro.getId()));

        // Filtro explícito por status=REJECTED_AI
        List<InspectorMapItemDTO> rejectedMap = inspectorService.getMapReports(
                new InspectorReportFilterDTO(StatusDenuncia.REJECTED_AI, centro.getId(), null, null, null, null)
        );
        List<Integer> rejectedIds = rejectedMap.stream().map(InspectorMapItemDTO::id).toList();
        assertTrue(rejectedIds.contains(rejeitadaCentro.getId()));
        assertFalse(rejectedIds.contains(validadaCentro.getId()));

        // Filtros combinados: bairro + categoria + severidade + período + paginação
        Page<InspectorReportSummaryDTO> filteredPage = inspectorService.getReports(
                new InspectorReportFilterDTO(
                        StatusDenuncia.VALIDATED,
                        centro.getId(),
                        CategoriaLixo.ENTULHO,
                        4,
                        agora.minusDays(2),
                        agora
                ),
                PageRequest.of(0, 10)
        );
        List<Integer> pageIds = filteredPage.getContent().stream().map(InspectorReportSummaryDTO::id).toList();
        assertTrue(pageIds.contains(validadaCentro.getId()));
        assertFalse(pageIds.contains(limpaCentro.getId()));
        assertFalse(pageIds.contains(validadaOutro.getId()));
    }
}
