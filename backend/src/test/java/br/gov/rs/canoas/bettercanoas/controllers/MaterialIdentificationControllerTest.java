package br.gov.rs.canoas.bettercanoas.controllers;

import br.gov.rs.canoas.bettercanoas.domain.ai.MaterialIdentificacaoResult;
import br.gov.rs.canoas.bettercanoas.domain.user.UserRepository;
import br.gov.rs.canoas.bettercanoas.infra.exception.GlobalExceptionHandler;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityConfigurations;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityFilter;
import br.gov.rs.canoas.bettercanoas.infra.security.TokenService;
import br.gov.rs.canoas.bettercanoas.services.AiAnalysisService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = MaterialIdentificationControllerTest.TestApp.class,
        properties = {
                "cors.allowed-origins=http://localhost:5173",
                "api.security.token.secret=test-secret",
                "spring.ai.google.genai.api-key=dummy"
        }
)
class MaterialIdentificationControllerTest {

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
            MaterialIdentificationController.class
    })
    static class TestApp {}

    @Autowired
    WebApplicationContext context;

    MockMvc mockMvc;

    @MockitoBean UserRepository userRepository;
    @MockitoBean AiAnalysisService aiAnalysisService;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void shouldIdentifyMaterialPubliclyWithoutJwt() throws Exception {
        MockMultipartFile image = new MockMultipartFile(
                "imagem",
                "garrafa.jpg",
                "image/jpeg",
                new byte[]{1, 2, 3, 4}
        );

        when(aiAnalysisService.identificarMaterial(any())).thenReturn(
                new MaterialIdentificacaoResult(
                        true,
                        "plastico",
                        "Reciclável",
                        "Garrafa PET plástica identificada na imagem."
                )
        );

        mockMvc.perform(multipart("/api/v1/pontos-coleta/identificar-material").file(image))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.identificado").value(true))
                .andExpect(jsonPath("$.materialSlug").value("plastico"))
                .andExpect(jsonPath("$.categoria").value("Reciclável"))
                .andExpect(jsonPath("$.justificativa").value("Garrafa PET plástica identificada na imagem."));
    }

    @Test
    void shouldRejectNonImageUploadWithBadRequest() throws Exception {
        MockMultipartFile textFile = new MockMultipartFile(
                "imagem",
                "notas.txt",
                "text/plain",
                "texto".getBytes()
        );

        mockMvc.perform(multipart("/api/v1/pontos-coleta/identificar-material").file(textFile))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn503WhenAiIsUnavailable() throws Exception {
        MockMultipartFile image = new MockMultipartFile(
                "imagem",
                "foto.png",
                "image/png",
                new byte[]{5, 6, 7}
        );

        when(aiAnalysisService.identificarMaterial(any()))
                .thenThrow(new AiAnalysisService.AiUnavailableException(new RuntimeException("timeout")));

        mockMvc.perform(multipart("/api/v1/pontos-coleta/identificar-material").file(image))
                .andExpect(status().isServiceUnavailable());
    }
}
