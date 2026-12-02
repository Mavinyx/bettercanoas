package br.gov.rs.canoas.bettercanoas.domain.coleta;

import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroRepository;
import br.gov.rs.canoas.bettercanoas.domain.shared.SeederUtils;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;

@Component
@Order(2)
@RequiredArgsConstructor
public class ColetaSeeder implements CommandLineRunner {

    private static final List<String> TIPOS_COLETA = List.of("Seletiva", "Orgânica");
    private static final List<String> DIAS_SEMANA = List.of("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom");
    private static final List<String> TURNOS = List.of("Manhã", "Tarde", "Diurno", "Noturno");

    private final TipoColetaRepository tipoColetaRepository;
    private final SemanaRepository semanaRepository;
    private final TurnoRepository turnoRepository;
    private final ColetaRepository coletaRepository;
    private final BairroRepository bairroRepository;

    @Override
    @Transactional
    public void run(String @NonNull ... args) throws Exception {
        Map<String, TipoColeta> tipos = carregarOuCriarPorNome(
                tipoColetaRepository.findAll(),
                TipoColeta::getNome,
                TIPOS_COLETA,
                (nome, ordem) -> {
                    TipoColeta tipo = new TipoColeta();
                    tipo.setNome(nome);
                    return tipo;
                },
                tipoColetaRepository::save
        );
        Map<String, Semana> semanas = carregarOuCriarPorNome(
                semanaRepository.findAll(),
                Semana::getNome,
                DIAS_SEMANA,
                (nome, ordem) -> {
                    Semana semana = new Semana();
                    semana.setNome(nome);
                    semana.setOrdem(ordem);
                    return semana;
                },
                semanaRepository::save
        );
        Map<String, Turno> turnos = carregarOuCriarPorNome(
                turnoRepository.findAll(),
                Turno::getNome,
                TURNOS,
                (nome, ordem) -> {
                    Turno turno = new Turno();
                    turno.setNome(nome);
                    turno.setOrdem(ordem);
                    return turno;
                },
                turnoRepository::save
        );

        Map<String, Bairro> bairrosPorSlug = SeederUtils.indexBy(bairroRepository.findAll(), Bairro::getSlug);

        Set<ColetaKey> coletasExistentes = new HashSet<>();
        for (Coleta coleta : coletaRepository.findAll()) {
            coletasExistentes.add(ColetaKey.of(
                    coleta.getTipoColeta(),
                    coleta.getSemana(),
                    coleta.getTurno(),
                    coleta.getBairro()
            ));
        }

        ColetaContext context = new ColetaContext(semanas, turnos, coletasExistentes, new ArrayList<>());
        JsonNode bairrosJson = SeederUtils.readJsonTree("data/bairros.json");

        for (JsonNode bairroNode : bairrosJson) {
            String slug = bairroNode.path("id").asString();
            Bairro bairro = bairrosPorSlug.get(slug);
            if (bairro == null) {
                throw new IllegalStateException("Bairro não encontrado para calendário de coleta: " + slug);
            }

            adicionarTurnos(bairroNode.path("turnoSeletiva"), tipos.get("Seletiva"), bairro, context);
            adicionarTurnos(bairroNode.path("turnoOrganica"), tipos.get("Orgânica"), bairro, context);
        }

        if (!context.novasColetas().isEmpty()) {
            coletaRepository.saveAll(context.novasColetas());
        }
    }

    private <T> Map<String, T> carregarOuCriarPorNome(
            List<T> existentes,
            Function<T, String> getNome,
            List<String> nomesOrdenados,
            BiFunction<String, Short, T> factory,
            Function<T, T> saver
    ) {
        Map<String, T> map = SeederUtils.indexBy(existentes, getNome);
        for (int i = 0; i < nomesOrdenados.size(); i++) {
            String nome = nomesOrdenados.get(i);
            if (!map.containsKey(nome)) {
                T criado = saver.apply(factory.apply(nome, (short) (i + 1)));
                map.put(nome, criado);
            }
        }
        return map;
    }

    private void adicionarTurnos(
            JsonNode turnosPorDia,
            TipoColeta tipoColeta,
            Bairro bairro,
            ColetaContext context
    ) {
        if (turnosPorDia == null || turnosPorDia.isMissingNode() || !turnosPorDia.isObject()) {
            return;
        }

        for (Map.Entry<String, JsonNode> entry : turnosPorDia.properties()) {
            String diaNome = entry.getKey();
            Semana semana = context.semanas().get(diaNome);
            if (semana == null) {
                throw new IllegalStateException("Dia da semana inválido no calendário: " + diaNome);
            }

            for (JsonNode turnoNode : entry.getValue()) {
                String turnoNome = turnoNode.asString();
                Turno turno = context.turnos().get(turnoNome);
                if (turno == null) {
                    throw new IllegalStateException("Turno inválido no calendário: " + turnoNome);
                }

                ColetaKey chave = ColetaKey.of(tipoColeta, semana, turno, bairro);
                if (context.coletasExistentes().add(chave)) {
                    Coleta coleta = new Coleta();
                    coleta.setTipoColeta(tipoColeta);
                    coleta.setSemana(semana);
                    coleta.setTurno(turno);
                    coleta.setBairro(bairro);
                    context.novasColetas().add(coleta);
                }
            }
        }
    }

    private record ColetaKey(Integer tipoColetaId, Integer semanaId, Integer turnoId, Long bairroId) {
        private static ColetaKey of(TipoColeta tipoColeta, Semana semana, Turno turno, Bairro bairro) {
            return new ColetaKey(tipoColeta.getId(), semana.getId(), turno.getId(), bairro.getId());
        }
    }

    private record ColetaContext(
            Map<String, Semana> semanas,
            Map<String, Turno> turnos,
            Set<ColetaKey> coletasExistentes,
            List<Coleta> novasColetas
    ) {
    }
}
