package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.admin.AdminOverviewDTO;
import br.gov.rs.canoas.bettercanoas.domain.admin.AdminUserDTO;
import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock private DenunciaLixoRepository denunciaRepository;
    @Mock private InimigoRepository inimigoRepository;
    @Mock private UserRepository userRepository;
    @Mock private PapelRepository papelRepository;

    private AdminService adminService;

    private Papel papelPlayer;
    private Papel papelInspector;
    private Papel papelAdmin;

    @BeforeEach
    void setUp() {
        adminService = new AdminService(denunciaRepository, inimigoRepository, userRepository, papelRepository);
        papelPlayer = new Papel(Role.PLAYER.getAuthority());
        papelPlayer.setId(1);
        papelInspector = new Papel(Role.INSPECTOR.getAuthority());
        papelInspector.setId(2);
        papelAdmin = new Papel(Role.ADMIN.getAuthority());
        papelAdmin.setId(3);
    }

    @Test
    void deveCalcularVisaoGeralDoSistema() {
        when(denunciaRepository.countByStatus(StatusDenuncia.VALIDATED)).thenReturn(3L);
        when(denunciaRepository.countByStatus(StatusDenuncia.CLEANED)).thenReturn(1L);
        when(denunciaRepository.countByStatus(StatusDenuncia.REJECTED_AI)).thenReturn(2L);
        when(denunciaRepository.countByCategoria()).thenReturn(List.of(
                new Object[]{CategoriaLixo.ENTULHO, 4L},
                new Object[]{CategoriaLixo.PLASTICO, 2L}
        ));
        when(denunciaRepository.countByBairroAndStatus(eq(StatusDenuncia.VALIDATED), eq(PageRequest.of(0, 5))))
                .thenReturn(List.<Object[]>of(new Object[]{10L, "Centro", 3L}));

        Bairro centro = new Bairro();
        centro.setId(10L);
        centro.setNome("Centro");
        Bairro mathias = new Bairro();
        mathias.setId(11L);
        mathias.setNome("Mathias Velho");

        Inimigo ativo = new Inimigo("Monstro do Centro", 1000, 300, StatusInimigo.ATIVO, centro);
        Inimigo derrotado = new Inimigo("Monstro da Mathias", 800, 0, StatusInimigo.DERROTADO, mathias);
        when(inimigoRepository.findAllWithBairro()).thenReturn(List.of(ativo, derrotado));

        User admin = new User(1L, "admin", "hash", 500, "Admin", Set.of(papelAdmin));
        User inspetor = new User(2L, "insp", "hash", 300, "Inspetor", Set.of(papelInspector));
        User jogador1 = new User(3L, "jog1", "hash", 150, "Jogador 1", Set.of(papelPlayer));
        User jogador2 = new User(4L, "jog2", "hash", 50, "Jogador 2", Set.of(papelPlayer));
        when(userRepository.findAll()).thenReturn(List.of(admin, inspetor, jogador1, jogador2));
        when(userRepository.findTop5ByOrderByXpDesc()).thenReturn(List.of(admin, inspetor, jogador1, jogador2));

        AdminOverviewDTO overview = adminService.getOverview();

        assertEquals(6L, overview.denuncias().total());
        assertEquals(3L, overview.denuncias().validadas());
        assertEquals(1L, overview.denuncias().limpas());
        assertEquals(2L, overview.denuncias().rejeitadasIa());
        assertEquals(25.0, overview.denuncias().taxaLimpeza(), 0.01);
        assertEquals(2, overview.denuncias().porCategoria().size());
        assertEquals(1, overview.denuncias().topBairrosPendentes().size());
        assertEquals("Centro", overview.denuncias().topBairrosPendentes().getFirst().bairroNome());

        assertEquals(2L, overview.inimigos().total());
        assertEquals(1L, overview.inimigos().ativos());
        assertEquals(1L, overview.inimigos().derrotados());
        assertEquals(300L, overview.inimigos().hpAtualTotal());
        assertEquals(1800L, overview.inimigos().hpMaxTotal());
        assertEquals(2, overview.inimigos().bairrosCriticos().size());
        assertEquals("Centro", overview.inimigos().bairrosCriticos().getFirst().bairroNome());

        assertEquals(4L, overview.usuarios().total());
        assertEquals(2L, overview.usuarios().jogadores());
        assertEquals(1L, overview.usuarios().inspetores());
        assertEquals(1L, overview.usuarios().administradores());
        assertEquals(4, overview.usuarios().topPorXp().size());
    }

    @Test
    void devePromoverJogadorParaInspetorERebaixarInspetorParaJogador() {
        User currentAdmin = new User(1L, "admin", "hash", 0, "Admin", Set.of(papelAdmin));
        User target = new User(5L, "maria", "hash", 10, "Maria", Set.of(papelPlayer));

        when(userRepository.findById(5L)).thenReturn(Optional.of(target));
        when(papelRepository.findByNome(Role.PLAYER.getAuthority())).thenReturn(Optional.of(papelPlayer));
        when(papelRepository.findByNome(Role.INSPECTOR.getAuthority())).thenReturn(Optional.of(papelInspector));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        AdminUserDTO promoted = adminService.updateUserRole(5L, Role.INSPECTOR, currentAdmin);
        assertTrue(promoted.inspetor());
        assertFalse(promoted.admin());

        AdminUserDTO demoted = adminService.updateUserRole(5L, Role.PLAYER, currentAdmin);
        assertFalse(demoted.inspetor());
        assertFalse(demoted.admin());
        verify(userRepository, times(2)).save(target);
    }

    @Test
    void deveBloquearPromocaoParaAdminEAlteracaoDeContaAdmin() {
        User currentAdmin = new User(1L, "admin", "hash", 0, "Admin", Set.of(papelAdmin));
        User otherAdmin = new User(2L, "admin2", "hash", 0, "Outro Admin", Set.of(papelAdmin));
        User player = new User(3L, "player", "hash", 0, "Player", Set.of(papelPlayer));

        assertThrows(IllegalArgumentException.class,
                () -> adminService.updateUserRole(3L, Role.ADMIN, currentAdmin));

        when(userRepository.findById(2L)).thenReturn(Optional.of(otherAdmin));
        assertThrows(IllegalArgumentException.class,
                () -> adminService.updateUserRole(2L, Role.PLAYER, currentAdmin));

        when(userRepository.findById(1L)).thenReturn(Optional.of(currentAdmin));
        assertThrows(IllegalArgumentException.class,
                () -> adminService.updateUserRole(1L, Role.PLAYER, currentAdmin));

        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(UsuarioNotFoundException.class,
                () -> adminService.updateUserRole(999L, Role.INSPECTOR, currentAdmin));
    }
}
