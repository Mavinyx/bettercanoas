package br.gov.rs.canoas.bettercanoas.controllers;

import br.gov.rs.canoas.bettercanoas.domain.admin.AdminDenunciasOverviewDTO;
import br.gov.rs.canoas.bettercanoas.domain.admin.AdminInimigosOverviewDTO;
import br.gov.rs.canoas.bettercanoas.domain.admin.AdminOverviewDTO;
import br.gov.rs.canoas.bettercanoas.domain.admin.AdminUserDTO;
import br.gov.rs.canoas.bettercanoas.domain.admin.AdminUsuariosOverviewDTO;
import br.gov.rs.canoas.bettercanoas.domain.user.Papel;
import br.gov.rs.canoas.bettercanoas.domain.user.Role;
import br.gov.rs.canoas.bettercanoas.domain.user.User;
import br.gov.rs.canoas.bettercanoas.domain.user.UserRepository;
import br.gov.rs.canoas.bettercanoas.infra.exception.GlobalExceptionHandler;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityConfigurations;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityFilter;
import br.gov.rs.canoas.bettercanoas.infra.security.TokenService;
import br.gov.rs.canoas.bettercanoas.services.AdminService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = AdminControllerHttpTest.TestApp.class,
        properties = {
                "api.security.token.secret=test-secret",
                "spring.ai.google.genai.api-key=dummy"
        }
)
class AdminControllerHttpTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration(exclude = {
            DataSourceAutoConfiguration.class,
            HibernateJpaAutoConfiguration.class
    })
    @Import({
            SecurityConfigurations.class,
            SecurityFilter.class,
            TokenService.class,
            GlobalExceptionHandler.class,
            AdminController.class
    })
    static class TestApp {}

    @Autowired WebApplicationContext context;
    @MockitoBean UserRepository userRepository;
    @MockitoBean AdminService adminService;
    @Autowired TokenService tokenService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    private String tokenFor(String login, Role role) {
        User user = new User(login, "hash", login, Set.of(new Papel(role.getAuthority())));
        when(userRepository.findByLogin(login)).thenReturn(user);
        return tokenService.generateToken(user);
    }

    private MockHttpServletRequestBuilder withAuth(MockHttpServletRequestBuilder builder, String jwt) {
        if (jwt != null) {
            builder.header("Authorization", "Bearer " + jwt);
        }
        return builder;
    }

    @Test
    void deveRetornar404ParaUsuarioNaoAutenticadoOuSemRoleAdmin() throws Exception {
        String playerToken = tokenFor("player1", Role.PLAYER);
        String inspectorToken = tokenFor("inspetor1", Role.INSPECTOR);

        for (String token : new String[]{null, playerToken, inspectorToken}) {
            mockMvc.perform(withAuth(get("/api/v1/admin/overview"), token))
                    .andExpect(status().isNotFound());
            mockMvc.perform(withAuth(get("/api/v1/admin/users"), token))
                    .andExpect(status().isNotFound());
            mockMvc.perform(withAuth(
                            patch("/api/v1/admin/users/2/role")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content("{\"papel\":\"INSPECTOR\"}"),
                            token))
                    .andExpect(status().isNotFound());
        }
    }

    @Test
    void devePermitirAdminConsultarOverviewEUsuariosEAtualizarPapel() throws Exception {
        String adminToken = tokenFor("admin1", Role.ADMIN);

        AdminOverviewDTO overview = new AdminOverviewDTO(
                new AdminDenunciasOverviewDTO(10, 4, 5, 1, 55.56, List.of(), List.of()),
                new AdminInimigosOverviewDTO(3, 2, 1, 1500, 3000, List.of()),
                new AdminUsuariosOverviewDTO(12, 9, 2, 1, List.of())
        );
        when(adminService.getOverview()).thenReturn(overview);

        AdminUserDTO userDto = new AdminUserDTO(
                5L,
                "Maria",
                "maria",
                40,
                List.of("ROLE_INSPECTOR", "ROLE_PLAYER"),
                false,
                true
        );
        when(adminService.getUsers(eq("maria"), eq(Role.INSPECTOR), any()))
                .thenReturn(new PageImpl<>(List.of(userDto), PageRequest.of(0, 20), 1));
        when(adminService.updateUserRole(eq(5L), eq(Role.INSPECTOR), any()))
                .thenReturn(userDto);

        mockMvc.perform(withAuth(get("/api/v1/admin/overview"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.denuncias.total").value(10))
                .andExpect(jsonPath("$.inimigos.ativos").value(2))
                .andExpect(jsonPath("$.usuarios.inspetores").value(2));

        mockMvc.perform(withAuth(get("/api/v1/admin/users?search=maria&role=INSPECTOR"), adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].login").value("maria"))
                .andExpect(jsonPath("$.content[0].inspetor").value(true));

        mockMvc.perform(withAuth(
                        patch("/api/v1/admin/users/5/role")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"papel\":\"INSPECTOR\"}"),
                        adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inspetor").value(true));
    }

    @Test
    void deveRetornar400QuandoAdminTentarPromoverParaAdmin() throws Exception {
        String adminToken = tokenFor("admin1", Role.ADMIN);
        when(adminService.updateUserRole(eq(5L), eq(Role.ADMIN), any()))
                .thenThrow(new IllegalArgumentException("Apenas os papéis PLAYER ou INSPECTOR podem ser atribuídos."));

        mockMvc.perform(withAuth(
                        patch("/api/v1/admin/users/5/role")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"papel\":\"ADMIN\"}"),
                        adminToken))
                .andExpect(status().isBadRequest());
    }
}
