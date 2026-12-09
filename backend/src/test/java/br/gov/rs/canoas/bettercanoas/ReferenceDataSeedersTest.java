package br.gov.rs.canoas.bettercanoas;

import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroRepository;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroSeeder;
import br.gov.rs.canoas.bettercanoas.domain.coleta.ColetaRepository;
import br.gov.rs.canoas.bettercanoas.domain.coleta.ColetaSeeder;
import br.gov.rs.canoas.bettercanoas.domain.coleta.SemanaRepository;
import br.gov.rs.canoas.bettercanoas.domain.coleta.TipoColetaRepository;
import br.gov.rs.canoas.bettercanoas.domain.coleta.TurnoRepository;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.InimigoRepository;
import br.gov.rs.canoas.bettercanoas.domain.material.MaterialRepository;
import br.gov.rs.canoas.bettercanoas.domain.material.MaterialSeeder;
import br.gov.rs.canoas.bettercanoas.domain.material.PalavraChaveRepository;
import br.gov.rs.canoas.bettercanoas.domain.pontocoleta.ContatoRepository;
import br.gov.rs.canoas.bettercanoas.domain.pontocoleta.PontoColeta;
import br.gov.rs.canoas.bettercanoas.domain.pontocoleta.PontoColetaRepository;
import br.gov.rs.canoas.bettercanoas.domain.pontocoleta.PontoColetaSeeder;
import br.gov.rs.canoas.bettercanoas.domain.regiao.RegiaoRepository;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenunciaConverter;
import br.gov.rs.canoas.bettercanoas.domain.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "ai.provider.api-key=test-key")
class ReferenceDataSeedersTest {

    @Autowired private RegiaoRepository regiaoRepository;
    @Autowired private BairroRepository bairroRepository;
    @Autowired private InimigoRepository inimigoRepository;
    @Autowired private TipoColetaRepository tipoColetaRepository;
    @Autowired private SemanaRepository semanaRepository;
    @Autowired private TurnoRepository turnoRepository;
    @Autowired private ColetaRepository coletaRepository;
    @Autowired private MaterialRepository materialRepository;
    @Autowired private PalavraChaveRepository palavraChaveRepository;
    @Autowired private ContatoRepository contatoRepository;
    @Autowired private PontoColetaRepository pontoColetaRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private JdbcTemplate jdbcTemplate;

    @Autowired private BairroSeeder bairroSeeder;
    @Autowired private ColetaSeeder coletaSeeder;
    @Autowired private MaterialSeeder materialSeeder;
    @Autowired private PontoColetaSeeder pontoColetaSeeder;

    @Test
    @Transactional
    void devePopularTodosOsDadosDeReferenciaComGeometriasERelacionamentos() {
        assertEquals(6, regiaoRepository.count());
        assertEquals(18, bairroRepository.count());
        assertEquals(18, inimigoRepository.count());
        assertEquals(2, tipoColetaRepository.count());
        assertEquals(7, semanaRepository.count());
        assertEquals(4, turnoRepository.count());
        assertEquals(113, coletaRepository.count());
        assertEquals(20, materialRepository.count());
        assertEquals(133, palavraChaveRepository.count());
        assertEquals(17, contatoRepository.count());
        assertEquals(17, pontoColetaRepository.count());

        assertEquals(133, countRows("material_palavra"));
        assertEquals(73, countRows("bairros_proximos"));
        assertEquals(81, countRows("material_ponto"));

        Bairro nsg = bairroRepository.findBySlug("nossa-senhora-das-gracas").orElseThrow();
        assertEquals("Nossa Senhora das Graças", nsg.getNome());
        assertEquals("4304606015", nsg.getCodigoIbge());
        assertEquals(4326, nsg.getPoligono().getSRID());
        assertNotNull(nsg.getRegiao());
        assertEquals("Quadrante Sudeste", nsg.getRegiao().getNome());

        Bairro brigadeira = bairroRepository.findBySlug("brigadeira").orElseThrow();
        assertNull(brigadeira.getRegiao());
        assertEquals("4304606002", brigadeira.getCodigoIbge());
        assertEquals(4326, brigadeira.getPoligono().getSRID());

        Bairro ilhaDasGarcas = bairroRepository.findBySlug("ilha-das-garcas").orElseThrow();
        assertNull(ilhaDasGarcas.getRegiao());
        assertEquals("4304606018", ilhaDasGarcas.getCodigoIbge());
        assertEquals(4326, ilhaDasGarcas.getPoligono().getSRID());

        PontoColeta ecopontoMathias = pontoColetaRepository.findBySlug("ecoponto-mathias-velho").orElseThrow();
        assertEquals(4326, ecopontoMathias.getCoordenadas().getSRID());
        assertEquals("mathias-velho", ecopontoMathias.getBairro().getSlug());
        assertEquals(5, ecopontoMathias.getBairrosProximos().size());
        assertEquals(10, ecopontoMathias.getMateriaisAceitos().size());
        assertNotNull(ecopontoMathias.getContato());
    }

    @Test
    @Transactional
    void deveExecutarSeedersDeFormaIdempotenteSemDuplicarRegistros() throws Exception {
        bairroSeeder.run();
        coletaSeeder.run();
        materialSeeder.run();
        pontoColetaSeeder.run();

        assertEquals(6, regiaoRepository.count());
        assertEquals(18, bairroRepository.count());
        assertEquals(18, inimigoRepository.count());
        assertEquals(2, tipoColetaRepository.count());
        assertEquals(7, semanaRepository.count());
        assertEquals(4, turnoRepository.count());
        assertEquals(113, coletaRepository.count());
        assertEquals(20, materialRepository.count());
        assertEquals(133, palavraChaveRepository.count());
        assertEquals(17, contatoRepository.count());
        assertEquals(17, pontoColetaRepository.count());
        assertEquals(133, countRows("material_palavra"));
        assertEquals(73, countRows("bairros_proximos"));
        assertEquals(81, countRows("material_ponto"));
    }

    @Test
    void deveCarregarPapeisDoUsuarioSeededForaDeTransacaoEMapearStatusLixo() {
        UserDetails admin = userRepository.findByLogin("teste");
        assertNotNull(admin);
        Set<String> authorities = admin.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        assertEquals(Set.of("ROLE_ADMIN", "ROLE_INSPECTOR", "ROLE_PLAYER"), authorities);

        StatusDenunciaConverter converter = new StatusDenunciaConverter();
        assertEquals(1, converter.convertToDatabaseColumn(StatusDenuncia.VALIDATED));
        assertEquals(2, converter.convertToDatabaseColumn(StatusDenuncia.REJECTED_AI));
        assertEquals(3, converter.convertToDatabaseColumn(StatusDenuncia.CLEANED));
        assertEquals(StatusDenuncia.VALIDATED, converter.convertToEntityAttribute(1));
        assertEquals(StatusDenuncia.REJECTED_AI, converter.convertToEntityAttribute(2));
        assertEquals(StatusDenuncia.CLEANED, converter.convertToEntityAttribute(3));
    }

    private long countRows(String table) {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
        return count != null ? count : 0L;
    }
}
