package br.com.horizonte.contato;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import br.com.horizonte.contato.model.Contato;
import br.com.horizonte.contato.repository.ContatoRepository;

@SpringBootTest
@AutoConfigureMockMvc
class ContatoControllerTests {

    private static final String CONTATO_VALIDO = """
            {
              "nome": "Ana",
              "sobrenome": "Conceição",
              "email": "ana@exemplo.com",
              "telefone": "(83) 98888-7777",
              "perfil": "aluno-matriculado",
              "setor": "secretaria",
              "assunto": "Histórico escolar",
              "mensagem": "Gostaria de solicitar meu histórico escolar.",
              "consentimento": true
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContatoRepository repository;

    @BeforeEach
    void limparTabela() {
        repository.deleteAll();
    }

    @Test
    void pingRespondeOk() throws Exception {
        mockMvc.perform(get("/api/ping"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"))
                .andExpect(jsonPath("$.mensagem").value("pong"));
    }

    @Test
    void envioValidoSalvaTodosOsCampos() throws Exception {
        enviar(CONTATO_VALIDO)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());

        assertThat(repository.findAll()).hasSize(1);
        Contato salvo = repository.findAll().getFirst();
        assertThat(salvo.getNome()).isEqualTo("Ana");
        assertThat(salvo.getSobrenome()).isEqualTo("Conceição");
        assertThat(salvo.getEmail()).isEqualTo("ana@exemplo.com");
        assertThat(salvo.getTelefone()).isEqualTo("(83) 98888-7777");
        assertThat(salvo.getPerfil()).isEqualTo("aluno-matriculado");
        assertThat(salvo.getSetor()).isEqualTo("secretaria");
        assertThat(salvo.getAssunto()).isEqualTo("Histórico escolar");
        assertThat(salvo.getMensagem()).isEqualTo("Gostaria de solicitar meu histórico escolar.");
        assertThat(salvo.isConsentimento()).isTrue();
        assertThat(salvo.getCriadoEm()).isNotNull();
    }

    @Test
    void telefoneVazioESalvoComoNulo() throws Exception {
        enviar(CONTATO_VALIDO.replace("(83) 98888-7777", "")).andExpect(status().isCreated());

        assertThat(repository.findAll().getFirst().getTelefone()).isNull();
    }

    @Test
    void envioInvalidoInformaOsCamposENaoSalva() throws Exception {
        String invalido = CONTATO_VALIDO
                .replace("\"Ana\"", "\"  \"")
                .replace("ana@exemplo.com", "email-errado")
                .replace("(83) 98888-7777", "123")
                .replace("secretaria", "inexistente")
                .replace("Gostaria de solicitar meu histórico escolar.", "Curta")
                .replace("true", "false");

        enviar(invalido)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Confira os campos do formulário."))
                .andExpect(jsonPath("$.erros.length()").value(6))
                .andExpect(jsonPath("$.erros.nome").value("Informe seu nome."))
                .andExpect(jsonPath("$.erros.email").exists())
                .andExpect(jsonPath("$.erros.telefone").exists())
                .andExpect(jsonPath("$.erros.setor").exists())
                .andExpect(jsonPath("$.erros.mensagem").exists())
                .andExpect(jsonPath("$.erros.consentimento").exists());

        assertThat(repository.count()).isZero();
    }

    @Test
    void camposAusentesSaoRecusados() throws Exception {
        // Todos os campos são obrigatórios, menos o telefone
        enviar("{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.length()").value(8))
                .andExpect(jsonPath("$.erros.telefone").doesNotExist());

        assertThat(repository.count()).isZero();
    }

    @Test
    void jsonMalformadoERecusado() throws Exception {
        enviar("{ isto não é json")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").exists())
                .andExpect(jsonPath("$.erros").isEmpty());
    }

    @Test
    void corsLiberaSomenteAsOrigensConfiguradas() throws Exception {
        mockMvc.perform(options("/api/contatos")
                .header("Origin", "http://127.0.0.1:5500")
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://127.0.0.1:5500"));

        mockMvc.perform(options("/api/contatos")
                .header("Origin", "https://site-desconhecido.com")
                .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }

    private ResultActions enviar(String json) throws Exception {
        return mockMvc.perform(post("/api/contatos").contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
