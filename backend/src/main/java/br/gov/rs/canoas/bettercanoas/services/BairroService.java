package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroDTO;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroReportDTO;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroRepository;
import br.gov.rs.canoas.bettercanoas.domain.coleta.Coleta;
import br.gov.rs.canoas.bettercanoas.domain.coleta.ColetaRepository;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.Inimigo;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.InimigoRepository;
import br.gov.rs.canoas.bettercanoas.infra.exception.BairroNotFoundException;
import br.gov.rs.canoas.bettercanoas.infra.exception.InimigoNotFoundException;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BairroService {
    private final BairroRepository bairroRepository;
    private final InimigoRepository inimigoRepository;
    private final ColetaRepository coletaRepository;

    public BairroService(
            BairroRepository bairroRepository,
            InimigoRepository inimigoRepository,
            ColetaRepository coletaRepository
    ) {
        this.bairroRepository = bairroRepository;
        this.inimigoRepository = inimigoRepository;
        this.coletaRepository = coletaRepository;
    }

    public Optional<Bairro> findByPonto(Point coordenadas) {
        return this.bairroRepository.findByPonto(coordenadas);
    }

    @Transactional(readOnly = true)
    public List<BairroDTO> findAll() {
        List<Bairro> bairros = bairroRepository.findAllByOrderByNomeAsc();
        Map<Long, List<Coleta>> coletasPorBairro = coletaRepository.findAllWithDetailsOrdered().stream()
                .collect(Collectors.groupingBy(c -> c.getBairro().getId()));

        return bairros.stream()
                .map(bairro -> BairroDTO.fromEntity(
                        bairro,
                        coletasPorBairro.getOrDefault(bairro.getId(), List.of())
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public BairroDTO findBySlug(String slug) {
        Bairro bairro = bairroRepository.findBySlug(slug)
                .orElseThrow(() -> new BairroNotFoundException(slug));

        List<Coleta> coletas = coletaRepository.findByBairroIdWithDetailsOrdered(bairro.getId());
        return BairroDTO.fromEntity(bairro, coletas);
    }

    @Transactional(readOnly = true)
    public List<BairroReportDTO> findAllForReport() {
        List<BairroReportDTO> bairrosDTO = new ArrayList<>();

        List<Inimigo> inimigos = inimigoRepository.findAll();
        List<Bairro> bairros = bairroRepository.findAll();

        for (Bairro bairro : bairros) {
            Inimigo inimigo = inimigos.stream()
                    .filter(i -> i.getBairro().getId().equals(bairro.getId()))
                    .findFirst()
                    .orElseThrow(() -> InimigoNotFoundException.forBairro(bairro.getId()));

            bairrosDTO.add(BairroReportDTO.fromEntity(bairro, inimigo, bairro.getRegiao()));
        }

        return bairrosDTO;
    }

    @Transactional(readOnly = true)
    public BairroReportDTO findByIdForReport(Long id) {
        Bairro bairro = bairroRepository.findById(id)
                .orElseThrow(() -> new BairroNotFoundException(id));

        Inimigo inimigo = inimigoRepository.findByBairroId(id)
                .orElseThrow(() -> InimigoNotFoundException.forBairro(id));

        return BairroReportDTO.fromEntity(bairro, inimigo, bairro.getRegiao());
    }
}
