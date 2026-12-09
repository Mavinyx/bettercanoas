package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.admin.AdminBairroCriticoDTO;
import br.gov.rs.canoas.bettercanoas.domain.admin.AdminBairroDenunciasDTO;
import br.gov.rs.canoas.bettercanoas.domain.admin.AdminCategoriaCountDTO;
import br.gov.rs.canoas.bettercanoas.domain.admin.AdminDenunciasOverviewDTO;
import br.gov.rs.canoas.bettercanoas.domain.admin.AdminInimigosOverviewDTO;
import br.gov.rs.canoas.bettercanoas.domain.admin.AdminOverviewDTO;
import br.gov.rs.canoas.bettercanoas.domain.admin.AdminTopUserDTO;
import br.gov.rs.canoas.bettercanoas.domain.admin.AdminUserDTO;
import br.gov.rs.canoas.bettercanoas.domain.admin.AdminUsuariosOverviewDTO;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.Inimigo;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.InimigoRepository;
import br.gov.rs.canoas.bettercanoas.domain.report.CategoriaLixo;
import br.gov.rs.canoas.bettercanoas.domain.report.DenunciaLixoRepository;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusInimigo;
import br.gov.rs.canoas.bettercanoas.domain.user.Papel;
import br.gov.rs.canoas.bettercanoas.domain.user.PapelRepository;
import br.gov.rs.canoas.bettercanoas.domain.user.Role;
import br.gov.rs.canoas.bettercanoas.domain.user.User;
import br.gov.rs.canoas.bettercanoas.domain.user.UserRepository;
import br.gov.rs.canoas.bettercanoas.infra.exception.UsuarioNotFoundException;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final DenunciaLixoRepository denunciaRepository;
    private final InimigoRepository inimigoRepository;
    private final UserRepository userRepository;
    private final PapelRepository papelRepository;

    @Transactional(readOnly = true)
    public AdminOverviewDTO getOverview() {
        return new AdminOverviewDTO(
                buildDenunciasOverview(),
                buildInimigosOverview(),
                buildUsuariosOverview()
        );
    }

    @Transactional(readOnly = true)
    public Page<AdminUserDTO> getUsers(String search, Role role, Pageable pageable) {
        Specification<User> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(cb.coalesce(root.get("nome"), "")), pattern),
                        cb.like(cb.lower(root.get("login")), pattern)
                ));
            }

            if (role != null) {
                if (role == Role.ADMIN) {
                    predicates.add(hasRolePredicate(root, query, cb, Role.ADMIN));
                } else if (role == Role.INSPECTOR) {
                    predicates.add(hasRolePredicate(root, query, cb, Role.INSPECTOR));
                    predicates.add(cb.not(hasRolePredicate(root, query, cb, Role.ADMIN)));
                } else if (role == Role.PLAYER) {
                    predicates.add(cb.not(hasRolePredicate(root, query, cb, Role.ADMIN)));
                    predicates.add(cb.not(hasRolePredicate(root, query, cb, Role.INSPECTOR)));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return userRepository.findAll(spec, pageable).map(AdminUserDTO::fromEntity);
    }

    @Transactional
    public AdminUserDTO updateUserRole(Long targetUserId, Role targetRole, User currentAdmin) {
        if (targetRole != Role.PLAYER && targetRole != Role.INSPECTOR) {
            throw new IllegalArgumentException("Apenas os papéis PLAYER ou INSPECTOR podem ser atribuídos.");
        }

        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new UsuarioNotFoundException("Usuário não encontrado."));

        if (currentAdmin != null && currentAdmin.getId() != null && currentAdmin.getId().equals(target.getId())) {
            throw new IllegalArgumentException("Um administrador não pode alterar o próprio papel.");
        }

        if (hasDirectRole(target, Role.ADMIN)) {
            throw new IllegalArgumentException("Contas com papel de administrador não podem ser alteradas.");
        }

        Papel playerPapel = papelRepository.findByNome(Role.PLAYER.getAuthority())
                .orElseThrow(() -> new IllegalStateException("Papel ROLE_PLAYER não encontrado no banco."));

        Set<Papel> novosPapeis = new LinkedHashSet<>();
        novosPapeis.add(playerPapel);

        if (targetRole == Role.INSPECTOR) {
            Papel inspectorPapel = papelRepository.findByNome(Role.INSPECTOR.getAuthority())
                    .orElseThrow(() -> new IllegalStateException("Papel ROLE_INSPECTOR não encontrado no banco."));
            novosPapeis.add(inspectorPapel);
        }

        target.alterarPapeis(novosPapeis);
        User saved = userRepository.save(target);
        return AdminUserDTO.fromEntity(saved);
    }

    private AdminDenunciasOverviewDTO buildDenunciasOverview() {
        long validadas = denunciaRepository.countByStatus(StatusDenuncia.VALIDATED);
        long limpas = denunciaRepository.countByStatus(StatusDenuncia.CLEANED);
        long rejeitadasIa = denunciaRepository.countByStatus(StatusDenuncia.REJECTED_AI);
        long total = validadas + limpas + rejeitadasIa;

        long elegiveisLimpeza = validadas + limpas;
        double taxaLimpeza = elegiveisLimpeza > 0
                ? Math.round((limpas * 10000.0) / elegiveisLimpeza) / 100.0
                : 0.0;

        List<AdminCategoriaCountDTO> porCategoria = denunciaRepository.countByCategoria().stream()
                .map(row -> new AdminCategoriaCountDTO((CategoriaLixo) row[0], ((Number) row[1]).longValue()))
                .toList();

        List<AdminBairroDenunciasDTO> topBairros = denunciaRepository
                .countByBairroAndStatus(StatusDenuncia.VALIDATED, PageRequest.of(0, 5))
                .stream()
                .map(row -> new AdminBairroDenunciasDTO(
                        ((Number) row[0]).longValue(),
                        (String) row[1],
                        ((Number) row[2]).longValue()
                ))
                .toList();

        return new AdminDenunciasOverviewDTO(
                total,
                validadas,
                limpas,
                rejeitadasIa,
                taxaLimpeza,
                porCategoria,
                topBairros
        );
    }

    private AdminInimigosOverviewDTO buildInimigosOverview() {
        List<Inimigo> inimigos = inimigoRepository.findAllWithBairro();
        long ativos = inimigos.stream().filter(i -> i.getStatus() == StatusInimigo.ATIVO).count();
        long derrotados = inimigos.stream().filter(i -> i.getStatus() == StatusInimigo.DERROTADO).count();
        long hpAtualTotal = inimigos.stream().mapToLong(i -> i.getHpAtual() != null ? i.getHpAtual() : 0).sum();
        long hpMaxTotal = inimigos.stream().mapToLong(i -> i.getHpMax() != null ? i.getHpMax() : 0).sum();

        List<AdminBairroCriticoDTO> bairrosCriticos = inimigos.stream()
                .sorted(Comparator
                        .comparing((Inimigo i) -> i.getStatus() == StatusInimigo.ATIVO ? 0 : 1)
                        .thenComparing(
                                Comparator.comparingDouble((Inimigo i) -> {
                                    int max = i.getHpMax() != null && i.getHpMax() > 0 ? i.getHpMax() : 1;
                                    int atual = i.getHpAtual() != null ? i.getHpAtual() : 0;
                                    return (double) atual / max;
                                }).reversed()
                        ))
                .limit(5)
                .map(i -> new AdminBairroCriticoDTO(
                        i.getBairro() != null ? i.getBairro().getId() : null,
                        i.getBairro() != null ? i.getBairro().getNome() : "Sem bairro",
                        i.getNome(),
                        i.getHpAtual(),
                        i.getHpMax(),
                        i.getStatus()
                ))
                .toList();

        return new AdminInimigosOverviewDTO(
                inimigos.size(),
                ativos,
                derrotados,
                hpAtualTotal,
                hpMaxTotal,
                bairrosCriticos
        );
    }

    private AdminUsuariosOverviewDTO buildUsuariosOverview() {
        List<User> allUsers = userRepository.findAll();
        long administradores = 0;
        long inspetores = 0;
        long jogadores = 0;

        for (User user : allUsers) {
            if (hasDirectRole(user, Role.ADMIN)) {
                administradores++;
            } else if (hasDirectRole(user, Role.INSPECTOR)) {
                inspetores++;
            } else {
                jogadores++;
            }
        }

        List<AdminTopUserDTO> topPorXp = userRepository.findTop5ByOrderByXpDesc().stream()
                .map(u -> new AdminTopUserDTO(u.getId(), u.getNome(), u.getLogin(), u.getXp()))
                .toList();

        return new AdminUsuariosOverviewDTO(
                allUsers.size(),
                jogadores,
                inspetores,
                administradores,
                topPorXp
        );
    }

    private static boolean hasDirectRole(User user, Role role) {
        if (user.getPapeis() == null) {
            return false;
        }
        return user.getPapeis().stream()
                .anyMatch(p -> role.getAuthority().equals(p.getNome()));
    }

    private static Predicate hasRolePredicate(
            Root<User> root,
            jakarta.persistence.criteria.CriteriaQuery<?> query,
            jakarta.persistence.criteria.CriteriaBuilder cb,
            Role role
    ) {
        Subquery<Long> subquery = query.subquery(Long.class);
        Root<User> subRoot = subquery.from(User.class);
        var papelJoin = subRoot.join("papeis", JoinType.INNER);
        subquery.select(subRoot.get("id"))
                .where(
                        cb.equal(subRoot.get("id"), root.get("id")),
                        cb.equal(papelJoin.get("nome"), role.getAuthority())
                );
        return cb.exists(subquery);
    }
}
