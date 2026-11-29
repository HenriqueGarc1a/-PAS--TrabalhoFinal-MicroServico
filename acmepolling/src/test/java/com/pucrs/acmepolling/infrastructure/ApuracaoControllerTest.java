package com.pucrs.acmepolling.infrastructure;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.pucrs.acmepolling.application.port.LocalidadeGateway;
import com.pucrs.acmepolling.domain.enums.TipoLocalidade;
import com.pucrs.acmepolling.domain.model.Localidade;

/**
 * Testes dos endpoints de apuracao usando o banco H2 populado pelo data.sql.
 * O microsservico de localidade e substituido por um mock (dados do Apendice II).
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApuracaoControllerTest {

    private static final Map<String, Localidade> LOCALIDADES = Map.of(
            "11111-11", new Localidade("11111-11", "Rio Grande do Sul", 8526233, TipoLocalidade.ESTADUAL),
            "00000-00", new Localidade("00000-00", "Brasil", 158745463, TipoLocalidade.NACIONAL),
            "33333-33", new Localidade("33333-33", "Bahia", 11321939, TipoLocalidade.ESTADUAL),
            "22222-22", new Localidade("22222-22", "Sao Paulo", 34105333, TipoLocalidade.ESTADUAL));

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LocalidadeGateway localidadeGateway;

    @BeforeEach
    void setUp() {
        when(localidadeGateway.getByCep(anyString()))
                .thenAnswer(inv -> Optional.ofNullable(LOCALIDADES.get(inv.<String>getArgument(0))));
    }

    // ---------------- #5 consultaeleito ----------------

    @Test
    void consultaEleitoNacional() throws Exception {
        mockMvc.perform(get("/apuracao/consultaeleito").param("cep", "00000-00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numero").value(23))
                .andExpect(jsonPath("$.nome").value("Presidente 23"))
                .andExpect(jsonPath("$.nome_partido").value("Partido 23"))
                .andExpect(jsonPath("$.quantidade_votos").value(2));
    }

    @Test
    void consultaEleitoComEmpateVenceUltimoVotoMaisCedo() throws Exception {
        mockMvc.perform(get("/apuracao/consultaeleito").param("cep", "11111-11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numero").value(123))
                .andExpect(jsonPath("$.quantidade_votos").value(1));
    }

    @Test
    void consultaEleitoSemVotosRetorna404() throws Exception {
        mockMvc.perform(get("/apuracao/consultaeleito").param("cep", "33333-33"))
                .andExpect(status().isNotFound());
    }

    @Test
    void consultaEleitoLocalidadeInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/apuracao/consultaeleito").param("cep", "99999-99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void consultaEleitoSemCepRetorna400() throws Exception {
        mockMvc.perform(get("/apuracao/consultaeleito"))
                .andExpect(status().isBadRequest());
    }

    // ---------------- #6 consultalocalidade ----------------

    @Test
    void consultaLocalidadeRetornaVotosValidosEInvalidos() throws Exception {
        mockMvc.perform(get("/apuracao/consultalocalidade").param("cep", "11111-11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].numero").value(123))
                .andExpect(jsonPath("$[0].nome").value("Governador 12"))
                .andExpect(jsonPath("$[0].quantidade_votos_validos").value(1))
                .andExpect(jsonPath("$[0].quantidade_votos_invalidos").value(2))
                .andExpect(jsonPath("$[1].numero").value(234))
                .andExpect(jsonPath("$[1].quantidade_votos_validos").value(1))
                .andExpect(jsonPath("$[1].quantidade_votos_invalidos").value(0));
    }

    @Test
    void consultaLocalidadeComCandidatoInelegivel() throws Exception {
        mockMvc.perform(get("/apuracao/consultalocalidade").param("cep", "22222-22"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numero").value(1212))
                .andExpect(jsonPath("$[0].quantidade_votos_validos").value(2))
                .andExpect(jsonPath("$[1].numero").value(2323))
                .andExpect(jsonPath("$[1].quantidade_votos_validos").value(0))
                .andExpect(jsonPath("$[1].quantidade_votos_invalidos").value(2));
    }

    @Test
    void consultaLocalidadeSemCandidatosRetornaListaVazia() throws Exception {
        mockMvc.perform(get("/apuracao/consultalocalidade").param("cep", "33333-33"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void consultaLocalidadeInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/apuracao/consultalocalidade").param("cep", "99999-99"))
                .andExpect(status().isNotFound());
    }

    // ---------------- #7 consultapartidomaisvotos ----------------

    @Test
    void consultaPartidoMaisVotos() throws Exception {
        mockMvc.perform(get("/apuracao/consultapartidomaisvotos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value(12))
                .andExpect(jsonPath("$.nome_partido").value("Partido 12"))
                .andExpect(jsonPath("$.quantidade_votos_validos").value(4));
    }

    // ---------------- #8 consultapartidomaiseleitos ----------------

    @Test
    void consultaPartidoMaisEleitos() throws Exception {
        mockMvc.perform(get("/apuracao/consultapartidomaiseleitos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value(12))
                .andExpect(jsonPath("$.nome_partido").value("Partido 12"))
                .andExpect(jsonPath("$.eleitos", hasSize(2)))
                .andExpect(jsonPath("$.eleitos[0].numero").value(123))
                .andExpect(jsonPath("$.eleitos[0].nome").value("Governador 12"))
                .andExpect(jsonPath("$.eleitos[0].quantidade_votos").value(1))
                .andExpect(jsonPath("$.eleitos[1].numero").value(1212))
                .andExpect(jsonPath("$.eleitos[1].quantidade_votos").value(2));
    }
}
