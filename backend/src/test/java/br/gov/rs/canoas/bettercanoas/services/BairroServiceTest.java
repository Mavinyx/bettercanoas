package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroDTO;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroRepository;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.Inimigo;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.InimigoRepository;
import br.gov.rs.canoas.bettercanoas.domain.regiao.Regiao;
import br.gov.rs.canoas.bettercanoas.domain.regiao.RegiaoDTO;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusInimigo;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BairroServiceTest {

    @Test
    void deveRetornarBairrosComRegiaoEInimigoEmFindAll() {
        BairroRepository bairroRepository = mock(BairroRepository.class);
        InimigoRepository inimigoRepository = mock(InimigoRepository.class);
        BairroService service = new BairroService(bairroRepository, inimigoRepository);

        Regiao regiao = new Regiao();
        regiao.setNome("Nordeste");

        Bairro bairro = new Bairro();
        bairro.setId(1L);
        bairro.setNome("Guajuviras");
        bairro.setCodigoIbge("43046060501");
        bairro.setRegiao(regiao);

        Inimigo inimigo = new Inimigo();
        inimigo.setId(10);
        inimigo.setNome("Monstro do Plástico");
        inimigo.setStatus(StatusInimigo.ATIVO);
        inimigo.setHpAtual(1920);
        inimigo.setHpMax(2000);
        inimigo.setBairro(bairro);

        when(bairroRepository.findAll()).thenReturn(List.of(bairro));
        when(inimigoRepository.findAll()).thenReturn(List.of(inimigo));

        List<BairroDTO> result = service.findAll();

        assertEquals(1, result.size());
        assertEquals("Guajuviras", result.get(0).nome());
        assertEquals("Nordeste", result.get(0).regiao().nome());
        assertEquals("Monstro do Plástico", result.get(0).inimigo().nome());
    }

    @Test
    void deveAceitarRegiaoNulaEmRegiaoDTOEFindById() {
        BairroRepository bairroRepository = mock(BairroRepository.class);
        InimigoRepository inimigoRepository = mock(InimigoRepository.class);
        BairroService service = new BairroService(bairroRepository, inimigoRepository);

        Bairro bairro = new Bairro();
        bairro.setId(2L);
        bairro.setNome("Centro");
        bairro.setRegiao(null);

        Inimigo inimigo = new Inimigo();
        inimigo.setId(20);
        inimigo.setNome("Rei do Lixo");
        inimigo.setStatus(StatusInimigo.ATIVO);
        inimigo.setHpAtual(1000);
        inimigo.setHpMax(1000);
        inimigo.setBairro(bairro);

        when(bairroRepository.findById(2L)).thenReturn(Optional.of(bairro));
        when(inimigoRepository.findByBairroId(2L)).thenReturn(Optional.of(inimigo));

        BairroDTO dto = service.findById(2L);

        assertNull(RegiaoDTO.fromEntity(null));
        assertNull(dto.regiao());
        assertEquals("Centro", dto.nome());
    }

    @Test
    void deveManterSessaoTransacionalReadOnlyNosMetodosDeLeitura() throws NoSuchMethodException {
        Method findAll = BairroService.class.getMethod("findAll");
        Method findById = BairroService.class.getMethod("findById", Long.class);

        Transactional txFindAll = findAll.getAnnotation(Transactional.class);
        Transactional txFindById = findById.getAnnotation(Transactional.class);

        assertNotNull(txFindAll);
        assertTrue(txFindAll.readOnly());
        assertNotNull(txFindById);
        assertTrue(txFindById.readOnly());
    }
}
