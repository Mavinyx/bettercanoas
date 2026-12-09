package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroRepository;
import br.gov.rs.canoas.bettercanoas.domain.report.DenunciaLixo;
import br.gov.rs.canoas.bettercanoas.domain.report.DenunciaLixoRepository;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorImagePayload;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorMapItemDTO;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorReportDetailDTO;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorReportFilterDTO;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorReportSummaryDTO;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;
import br.gov.rs.canoas.bettercanoas.infra.exception.DenunciaNotFoundException;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InspectorService {

    private final DenunciaLixoRepository denunciaRepository;
    private final BairroRepository bairroRepository;

    @Transactional(readOnly = true)
    public List<InspectorMapItemDTO> getMapReports(InspectorReportFilterDTO filter) {
        Specification<DenunciaLixo> spec = buildSpecification(filter);
        List<DenunciaLixo> denuncias = denunciaRepository.findAll(
                spec,
                Sort.by(Sort.Direction.DESC, "criadoEm")
        );
        return denuncias.stream()
                .map(denuncia -> InspectorMapItemDTO.fromEntity(denuncia, resolveBairroNome(denuncia)))
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<InspectorReportSummaryDTO> getReports(InspectorReportFilterDTO filter, Pageable pageable) {
        Specification<DenunciaLixo> spec = buildSpecification(filter);
        return denunciaRepository.findAll(spec, pageable)
                .map(InspectorReportSummaryDTO::fromEntity);
    }

    @Transactional(readOnly = true)
    public InspectorReportDetailDTO getReportDetail(Long id) {
        DenunciaLixo denuncia = denunciaRepository.findById(id)
                .orElseThrow(() -> new DenunciaNotFoundException(id));
        return InspectorReportDetailDTO.fromEntity(denuncia);
    }

    @Transactional(readOnly = true)
    public InspectorImagePayload getReportImage(Long id) {
        DenunciaLixo denuncia = denunciaRepository.findById(id)
                .orElseThrow(() -> new DenunciaNotFoundException(id));
        String caminhoImagem = denuncia.getCaminhoImagem();
        if (caminhoImagem == null || caminhoImagem.isBlank()) {
            throw new DenunciaNotFoundException(id);
        }

        Path path = Paths.get(caminhoImagem).normalize();
        if (!Files.exists(path) || !Files.isRegularFile(path) || !Files.isReadable(path)) {
            throw new DenunciaNotFoundException(id);
        }

        MediaType mediaType = MediaType.IMAGE_JPEG;
        try {
            String probed = Files.probeContentType(path);
            if (probed != null && !probed.isBlank()) {
                mediaType = MediaType.parseMediaType(probed);
            }
        } catch (IOException ignored) {
            // Mantém IMAGE_JPEG como fallback
        }

        return new InspectorImagePayload(new FileSystemResource(path), mediaType);
    }

    @Transactional
    public InspectorReportDetailDTO updateStatus(Long id, StatusDenuncia targetStatus) {
        if (targetStatus != StatusDenuncia.CLEANED) {
            throw new IllegalArgumentException("Transição de status inválida. Apenas CLEANED é permitido.");
        }

        DenunciaLixo denuncia = denunciaRepository.findById(id)
                .orElseThrow(() -> new DenunciaNotFoundException(id));

        StatusDenuncia currentStatus = denuncia.getStatus();
        if (currentStatus == StatusDenuncia.CLEANED) {
            return InspectorReportDetailDTO.fromEntity(denuncia);
        }
        if (currentStatus != StatusDenuncia.VALIDATED) {
            throw new IllegalArgumentException(
                    "Apenas denúncias com status VALIDATED podem ser marcadas como CLEANED."
            );
        }

        denuncia.setStatus(StatusDenuncia.CLEANED);
        DenunciaLixo saved = denunciaRepository.save(denuncia);
        return InspectorReportDetailDTO.fromEntity(saved);
    }

    private String resolveBairroNome(DenunciaLixo denuncia) {
        if (denuncia.getInimigo() != null && denuncia.getInimigo().getBairro() != null) {
            return denuncia.getInimigo().getBairro().getNome();
        }
        if (denuncia.getCoordenadas() != null) {
            return bairroRepository.findByPonto(denuncia.getCoordenadas())
                    .map(Bairro::getNome)
                    .orElse(null);
        }
        return null;
    }

    private Specification<DenunciaLixo> buildSpecification(InspectorReportFilterDTO filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter != null && filter.status() != null) {
                predicates.add(cb.equal(root.get("status"), filter.status()));
            } else {
                predicates.add(root.get("status").in(StatusDenuncia.VALIDATED, StatusDenuncia.CLEANED));
            }

            if (filter != null) {
                if (filter.categoria() != null) {
                    predicates.add(cb.equal(root.get("categoria"), filter.categoria()));
                }
                if (filter.severidade() != null) {
                    predicates.add(cb.equal(root.get("severidade"), filter.severidade()));
                }
                if (filter.dataInicio() != null) {
                    predicates.add(cb.greaterThanOrEqualTo(root.get("criadoEm"), filter.dataInicio()));
                }
                if (filter.dataFim() != null) {
                    predicates.add(cb.lessThanOrEqualTo(root.get("criadoEm"), filter.dataFim()));
                }
                if (filter.bairroId() != null) {
                    Subquery<Long> bairroSubquery = query.subquery(Long.class);
                    Root<Bairro> bairroRoot = bairroSubquery.from(Bairro.class);
                    bairroSubquery.select(bairroRoot.get("id"));
                    bairroSubquery.where(
                            cb.equal(bairroRoot.get("id"), filter.bairroId()),
                            cb.isTrue(cb.function(
                                    "within",
                                    Boolean.class,
                                    root.get("coordenadas"),
                                    bairroRoot.get("poligono")
                            ))
                    );
                    predicates.add(cb.exists(bairroSubquery));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
