package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroDTO;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroReportDTO;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroRepository;
import br.gov.rs.canoas.bettercanoas.domain.coleta.Coleta;
import br.gov.rs.canoas.bettercanoas.domain.coleta.ColetaRepository;
import br.gov.rs.canoas.bettercanoas.domain.coleta.Semana;
import br.gov.rs.canoas.bettercanoas.domain.coleta.TipoColeta;
import br.gov.rs.canoas.bettercanoas.domain.coleta.Turno;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.Inimigo;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.InimigoRepository;
import br.gov.rs.canoas.bettercanoas.domain.regiao.Regiao;
import br.gov.rs.canoas.bettercanoas.domain.regiao.RegiaoDTO;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusInimigo;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BairroServiceTest {

    @Test
    void deveRetornarBairrosComRegiaoEInimigoEmFindAllForReport() {
        BairroRepository bairroRepository = mock(BairroRepository.class);
        InimigoRepository inimigoRepository = mock(InimigoRepository.class);
        ColetaRepository coletaRepository = mock(ColetaRepository.class);
        BairroService service = new BairroService(bairroRepository, inimigoRepository, coletaRepository);

        Regiao regiao = new Regiao();
        regiao.setNome("Nordeste");

        Bairro bairro = new Bairro();
        bairro.setId(1L);
        bairro.setNome("Guajuviras");
        bairro.setCodigoIbge("43046060501");
        bairro.setRegiao(regiao);

        Inimigo inimigo = new Inimigo("Monstro do Plástico", 2000, 1920, StatusInimigo.ATIVO, bairro);
        inimigo.setId(10);

        when(bairroRepository.findAll()).thenReturn(List.of(bairro));
        when(inimigoRepository.findAll()).thenReturn(List.of(inimigo));

        List<BairroReportDTO> result = service.findAllForReport();

        assertEquals(1, result.size());
        assertEquals("Guajuviras", result.get(0).nome());
        assertEquals("Nordeste", result.get(0).regiao().nome());
        assertEquals("Monstro do Plástico", result.get(0).inimigo().nome());
    }

    @Test
    void deveAceitarRegiaoNulaEmRegiaoDTOEFindByIdForReport() {
        BairroRepository bairroRepository = mock(BairroRepository.class);
        InimigoRepository inimigoRepository = mock(InimigoRepository.class);
        ColetaRepository coletaRepository = mock(ColetaRepository.class);
        BairroService service = new BairroService(bairroRepository, inimigoRepository, coletaRepository);

        Bairro bairro = new Bairro();
        bairro.setId(2L);
        bairro.setNome("Centro");
        bairro.setRegiao(null);

        Inimigo inimigo = new Inimigo("Rei do Lixo", 1000, 1000, StatusInimigo.ATIVO, bairro);
        inimigo.setId(20);

        when(bairroRepository.findById(2L)).thenReturn(Optional.of(bairro));
        when(inimigoRepository.findByBairroId(2L)).thenReturn(Optional.of(inimigo));

        BairroReportDTO dto = service.findByIdForReport(2L);

        assertNull(RegiaoDTO.fromEntity(null));
        assertNull(dto.regiao());
        assertEquals("Centro", dto.nome());
    }

    @Test
    void deveAgruparColetasOrdenadasPorSemanaETurnoERetornarVazioQuandoSemColeta() {
        BairroRepository bairroRepository = mock(BairroRepository.class);
        InimigoRepository inimigoRepository = mock(InimigoRepository.class);
        ColetaRepository coletaRepository = mock(ColetaRepository.class);
        BairroService service = new BairroService(bairroRepository, inimigoRepository, coletaRepository);

        Regiao regiao = new Regiao();
        regiao.setNome("Quadrante Noroeste");

        Bairro mathias = new Bairro();
        mathias.setId(1L);
        mathias.setSlug("mathias-velho");
        mathias.setNome("Mathias Velho");
        mathias.setRegiao(regiao);

        Bairro industrial = new Bairro();
        industrial.setId(2L);
        industrial.setSlug("industrial");
        industrial.setNome("Industrial");
        industrial.setRegiao(regiao);

        TipoColeta seletiva = new TipoColeta();
        seletiva.setNome("Seletiva");
        TipoColeta organica = new TipoColeta();
        organica.setNome("Orgânica");

        Semana seg = new Semana();
        seg.setNome("Seg");
        seg.setOrdem((short) 1);
        Semana ter = new Semana();
        ter.setNome("Ter");
        ter.setOrdem((short) 2);

        Turno manha = new Turno();
        manha.setNome("Manhã");
        manha.setOrdem((short) 1);
        Turno tarde = new Turno();
        tarde.setNome("Tarde");
        tarde.setOrdem((short) 2);
        Turno noturno = new Turno();
        noturno.setNome("Noturno");
        noturno.setOrdem((short) 4);

        // Passa propositalmente fora de ordem para validar ordenação por Semana.ordem e Turno.ordem
        Coleta c1 = criarColeta(mathias, seletiva, ter, tarde);
        Coleta c2 = criarColeta(mathias, seletiva, ter, manha);
        Coleta c3 = criarColeta(mathias, seletiva, seg, manha);
        Coleta c4 = criarColeta(mathias, organica, seg, noturno);

        when(bairroRepository.findAllByOrderByNomeAsc()).thenReturn(List.of(industrial, mathias));
        when(coletaRepository.findAllWithDetailsOrdered()).thenReturn(List.of(c1, c2, c3, c4));

        List<BairroDTO> result = service.findAll();

        assertEquals(2, result.size());

        BairroDTO industrialDto = result.get(0);
        assertEquals("industrial", industrialDto.slug());
        assertEquals(List.of(), industrialDto.diasSeletiva());
        assertEquals(Map.of(), industrialDto.turnoSeletiva());
        assertEquals(List.of(), industrialDto.diasOrganica());
        assertEquals(Map.of(), industrialDto.turnoOrganica());

        BairroDTO mathiasDto = result.get(1);
        assertEquals("mathias-velho", mathiasDto.slug());
        assertEquals(List.of("Seg", "Ter"), mathiasDto.diasSeletiva());
        assertEquals(List.of("Manhã"), mathiasDto.turnoSeletiva().get("Seg"));
        assertEquals(List.of("Manhã", "Tarde"), mathiasDto.turnoSeletiva().get("Ter"));
        assertEquals(List.of("Seg"), mathiasDto.diasOrganica());
        assertEquals(List.of("Noturno"), mathiasDto.turnoOrganica().get("Seg"));
    }

    @Test
    void deveManterSessaoTransacionalReadOnlyNosMetodosDeLeitura() throws NoSuchMethodException {
        Method findAll = BairroService.class.getMethod("findAll");
        Method findBySlug = BairroService.class.getMethod("findBySlug", String.class);
        Method findAllForReport = BairroService.class.getMethod("findAllForReport");
        Method findByIdForReport = BairroService.class.getMethod("findByIdForReport", Long.class);

        for (Method m : List.of(findAll, findBySlug, findAllForReport, findByIdForReport)) {
            Transactional tx = m.getAnnotation(Transactional.class);
            assertNotNull(tx);
            assertTrue(tx.readOnly());
        }
    }

    private Coleta criarColeta(Bairro bairro, TipoColeta tipo, Semana semana, Turno turno) {
        Coleta coleta = new Coleta();
        coleta.setBairro(bairro);
        coleta.setTipoColeta(tipo);
        coleta.setSemana(semana);
        coleta.setTurno(turno);
        return coleta;
    }
}
