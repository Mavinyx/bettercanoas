package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroDTO;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroRepository;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.Inimigo;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.InimigoRepository;
import br.gov.rs.canoas.bettercanoas.infra.exception.BairroNotFoundException;
import br.gov.rs.canoas.bettercanoas.infra.exception.InimigoNotFoundException;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BairroService {
    private final BairroRepository bairroRepository;
    private final InimigoRepository inimigoRepository;

    public BairroService(BairroRepository bairroRepository, InimigoRepository inimigoRepository) {
        this.bairroRepository = bairroRepository;
        this.inimigoRepository = inimigoRepository;
    }

    public Optional<Bairro> findByPonto(Point coordenadas){
        return this.bairroRepository.findByPonto(coordenadas);
    }

    @Transactional(readOnly = true)
    public List<BairroDTO> findAll() {
        List<BairroDTO> bairrosDTO = new ArrayList<>();

        List<Inimigo> inimigos = inimigoRepository.findAll();
        List<Bairro> bairros = bairroRepository.findAll();

        for(Bairro bairro : bairros){
            Inimigo inimigo =
                    inimigos.stream()
                            .filter(inimigo1 -> inimigo1.getBairro().getId().equals(bairro.getId()))
                            .findFirst()
                            .orElseThrow(() -> new InimigoNotFoundException(0L));

            bairrosDTO.add(BairroDTO.fromEntity(bairro, inimigo, bairro.getRegiao()));
        }

        return bairrosDTO;
    }

    @Transactional(readOnly = true)
    public BairroDTO findById(Long id) {
        Bairro bairro = bairroRepository.findById(id)
                .orElseThrow(() -> new BairroNotFoundException(id));

        Inimigo inimigo = inimigoRepository.findByBairroId(id)
                .orElseThrow(() -> new InimigoNotFoundException(id));

        return BairroDTO.fromEntity(bairro, inimigo, bairro.getRegiao());
    }
}
