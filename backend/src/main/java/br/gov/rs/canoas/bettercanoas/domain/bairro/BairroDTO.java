package br.gov.rs.canoas.bettercanoas.domain.bairro;

import br.gov.rs.canoas.bettercanoas.domain.coleta.Coleta;
import br.gov.rs.canoas.bettercanoas.domain.regiao.RegiaoDTO;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Representação pública de um {@link Bairro} com seus dias e turnos de coleta domiciliar.
 */
public record BairroDTO(
        Long id,
        String slug,
        String codigoIbge,
        String nome,
        RegiaoDTO regiao,
        List<String> diasSeletiva,
        Map<String, List<String>> turnoSeletiva,
        List<String> diasOrganica,
        Map<String, List<String>> turnoOrganica
) {
    private static final String TIPO_SELETIVA = "Seletiva";
    private static final String TIPO_ORGANICA = "Orgânica";

    public static BairroDTO fromEntity(Bairro bairro, List<Coleta> coletas) {
        List<Coleta> ordenadas = coletas == null
                ? List.of()
                : coletas.stream()
                        .sorted(Comparator
                                .comparing((Coleta c) -> c.getSemana().getOrdem())
                                .thenComparing(c -> c.getTurno().getOrdem()))
                        .toList();

        Map<String, List<String>> turnoSeletiva = agruparTurnosPorDia(ordenadas, TIPO_SELETIVA);
        Map<String, List<String>> turnoOrganica = agruparTurnosPorDia(ordenadas, TIPO_ORGANICA);

        return new BairroDTO(
                bairro.getId(),
                bairro.getSlug(),
                bairro.getCodigoIbge(),
                bairro.getNome(),
                RegiaoDTO.fromEntity(bairro.getRegiao()),
                List.copyOf(turnoSeletiva.keySet()),
                turnoSeletiva,
                List.copyOf(turnoOrganica.keySet()),
                turnoOrganica
        );
    }

    private static Map<String, List<String>> agruparTurnosPorDia(List<Coleta> coletas, String tipoNome) {
        Map<String, List<String>> turnosPorDia = new LinkedHashMap<>();

        for (Coleta coleta : coletas) {
            if (!tipoNome.equalsIgnoreCase(coleta.getTipoColeta().getNome())) {
                continue;
            }
            String dia = coleta.getSemana().getNome();
            String turno = coleta.getTurno().getNome();

            List<String> turnosDoDia = turnosPorDia.computeIfAbsent(dia, k -> new ArrayList<>());
            if (!turnosDoDia.contains(turno)) {
                turnosDoDia.add(turno);
            }
        }

        return turnosPorDia.isEmpty() ? Map.of() : turnosPorDia;
    }
}
