package br.com.horizonte.contato;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.URI;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import br.com.horizonte.contato.model.Contato;
import br.com.horizonte.contato.repository.ContatoRepository;

@SpringBootTest
@AutoConfigureMockMvc
class AdminTests {

    private static final String API = "/api/admin/contatos";
    private static final String SENHA = "senha-usada-so-nos-testes";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContatoRepository repository;

    private Contato primeiro;
    private Contato segundo;

    @BeforeEach
    void prepararContatos() {
        repository.deleteAll();
        primeiro = repository.save(contato("Primeiro"));
        segundo = repository.save(contato("Segundo"));
    }

    @Test
    void semLoginNaoVeNemAlteraNada() throws Exception {
        mockMvc.perform(get(API)).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/admin")).andExpect(redirectedUrl("/admin/login"));
        mockMvc.perform(get("/admin/index.html")).andExpect(redirectedUrl("/admin/login"));
        mockMvc.perform(delete(API + "/" + primeiro.getId()).with(csrf())).andExpect(status().isUnauthorized());
        mockMvc.perform(patch(API + "/" + primeiro.getId()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"lida\":true}"))
                .andExpect(status().isUnauthorized());

        assertThat(repository.count()).isEqualTo(2);
        assertThat(repository.countByLidaFalse()).isEqualTo(2);
    }

    @Test
    void rotasDesconhecidasSaoNegadas() throws Exception {
        mockMvc.perform(get("/api/contatos")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/actuator/env")).andExpect(status().isUnauthorized());
    }

    @Test
    void loginCorretoAbreAListaEUsuarioPodeSair() throws Exception {
        MockHttpSession sessao = (MockHttpSession) entrar("192.0.2.1", SENHA)
                .andExpect(status().isNoContent())
                .andReturn().getRequest().getSession();

        mockMvc.perform(get(API).session(sessao)).andExpect(status().isOk());
        mockMvc.perform(post("/admin/sair").session(sessao).with(csrf())).andExpect(status().isNoContent());
        assertThat(sessao.isInvalid()).isTrue();
    }

    @Test
    void cincoSenhasErradasBloqueiamSoAqueleEndereco() throws Exception {
        for (int i = 0; i < 5; i++) {
            entrar("192.0.2.2", "senha-errada").andExpect(status().isUnauthorized());
        }

        entrar("192.0.2.2", SENHA).andExpect(status().isTooManyRequests());
        mockMvc.perform(post(URI.create("/admin/%6Cogin")).with(csrf()).with(endereco("192.0.2.2"))
                .param("usuario", "admin").param("senha", SENHA))
                .andExpect(status().isTooManyRequests());
        entrar("192.0.2.3", SENHA).andExpect(status().isNoContent());
    }

    @Test
    void listaDaMaisNovaParaAMaisAntigaEFiltraNaoLidas() throws Exception {
        mockMvc.perform(get(API).with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contatos.length()").value(2))
                .andExpect(jsonPath("$.contatos[0].nome").value("Segundo"))
                .andExpect(jsonPath("$.temMais").value(false))
                .andExpect(jsonPath("$.naoLidas").value(2));

        mockMvc.perform(patch(API + "/" + segundo.getId()).with(admin()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"lida\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lida").value(true));

        mockMvc.perform(get(API).param("somenteNaoLidas", "true").with(admin()))
                .andExpect(jsonPath("$.contatos.length()").value(1))
                .andExpect(jsonPath("$.contatos[0].nome").value("Primeiro"))
                .andExpect(jsonPath("$.naoLidas").value(1));
    }

    @Test
    void divideEmPaginas() throws Exception {
        for (int i = 0; i < 29; i++) {
            repository.save(contato("Extra"));
        }

        mockMvc.perform(get(API).with(admin()))
                .andExpect(jsonPath("$.contatos.length()").value(30))
                .andExpect(jsonPath("$.temMais").value(true));
        mockMvc.perform(get(API).param("pagina", "1").with(admin()))
                .andExpect(jsonPath("$.contatos.length()").value(1))
                .andExpect(jsonPath("$.temMais").value(false));
    }

    @Test
    void excluiAMensagemEInformaQuandoNaoExiste() throws Exception {
        String url = API + "/" + primeiro.getId();

        mockMvc.perform(delete(url).with(admin()).with(csrf())).andExpect(status().isNoContent());
        mockMvc.perform(delete(url).with(admin()).with(csrf())).andExpect(status().isNotFound());

        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void alteracaoSemTokenCsrfERecusada() throws Exception {
        mockMvc.perform(delete(API + "/" + primeiro.getId()).with(admin())).andExpect(status().isForbidden());

        assertThat(repository.count()).isEqualTo(2);
    }

    @Test
    void outrosSitesNaoAcessamAAreaRestrita() throws Exception {
        mockMvc.perform(options(API)
                .header("Origin", "http://localhost:5500")
                .header("Access-Control-Request-Method", "GET"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    private ResultActions entrar(String endereco, String senha) throws Exception {
        return mockMvc.perform(post("/admin/login").with(csrf()).with(endereco(endereco))
                .param("usuario", "admin").param("senha", senha));
    }

    private static RequestPostProcessor endereco(String endereco) {
        return requisicao -> {
            requisicao.setRemoteAddr(endereco);
            return requisicao;
        };
    }

    private static RequestPostProcessor admin() {
        return user("admin").roles("ADMIN");
    }

    private static Contato contato(String nome) {
        return new Contato(nome, "Silva", "ana@exemplo.com", null, "ex-aluno", "outro", "Assunto",
                "Uma mensagem com mais de vinte caracteres.", true);
    }
}
