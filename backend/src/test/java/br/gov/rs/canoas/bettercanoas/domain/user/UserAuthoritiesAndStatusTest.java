package br.gov.rs.canoas.bettercanoas.domain.user;

import br.gov.rs.canoas.bettercanoas.domain.report.CategoriaLixo;
import br.gov.rs.canoas.bettercanoas.domain.report.DenunciaLixo;
import br.gov.rs.canoas.bettercanoas.domain.report.ReportResponseDTO;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.security.core.GrantedAuthority;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class UserAuthoritiesAndStatusTest {

    private static final GeometryFactory GEOMETRY_FACTORY =
            new GeometryFactory(new PrecisionModel(), 4326);

    @Test
    void inspetorDeveConcederRoleInspectorERolePlayer() {
        User inspetor = new User(
                "inspetor",
                "hash",
                "Inspetor",
                Set.of(new Papel(Role.INSPECTOR.getAuthority()))
        );

        Set<String> authorities = inspetor.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        assertTrue(authorities.contains("ROLE_INSPECTOR"));
        assertTrue(authorities.contains("ROLE_PLAYER"));
        assertFalse(authorities.contains("ROLE_ADMIN"));
    }

    @Test
    void adminDeveConcederRoleAdminRoleInspectorERolePlayer() {
        User admin = new User(
                "admin",
                "hash",
                "Admin",
                Set.of(new Papel(Role.ADMIN.getAuthority()))
        );

        Set<String> authorities = admin.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        assertTrue(authorities.contains("ROLE_ADMIN"));
        assertTrue(authorities.contains("ROLE_INSPECTOR"));
        assertTrue(authorities.contains("ROLE_PLAYER"));
    }

    @Test
    void reportResponseDtoDeveExporStatusEValidoTrueParaValidatedECleaned() {
        DenunciaLixo limpa = new DenunciaLixo();
        limpa.setCriadoEm(LocalDateTime.now());
        limpa.setCoordenadas(GEOMETRY_FACTORY.createPoint(new Coordinate(-51.18, -29.91)));
        limpa.setCategoria(CategoriaLixo.ENTULHO);
        limpa.setSeveridade(3);
        limpa.setDano(100);
        limpa.setJustificativaIa("Entulho na calçada");
        limpa.setStatus(StatusDenuncia.CLEANED);

        ReportResponseDTO dtoLimpa = ReportResponseDTO.fromEntity(limpa);
        assertTrue(dtoLimpa.valido());
        assertEquals(StatusDenuncia.CLEANED, dtoLimpa.status());

        DenunciaLixo rejeitada = new DenunciaLixo();
        rejeitada.setCriadoEm(LocalDateTime.now());
        rejeitada.setCoordenadas(GEOMETRY_FACTORY.createPoint(new Coordinate(-51.18, -29.91)));
        rejeitada.setCategoria(CategoriaLixo.NAO_IDENTIFICADO);
        rejeitada.setSeveridade(1);
        rejeitada.setDano(0);
        rejeitada.setJustificativaIa("Sem lixo");
        rejeitada.setStatus(StatusDenuncia.REJECTED_AI);

        ReportResponseDTO dtoRejeitada = ReportResponseDTO.fromEntity(rejeitada);
        assertFalse(dtoRejeitada.valido());
        assertEquals(StatusDenuncia.REJECTED_AI, dtoRejeitada.status());
    }
}
