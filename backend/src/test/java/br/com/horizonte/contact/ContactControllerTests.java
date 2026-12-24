package br.com.horizonte.contact;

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

import br.com.horizonte.contact.model.Contact;
import br.com.horizonte.contact.repository.ContactRepository;

@SpringBootTest
@AutoConfigureMockMvc
class ContactControllerTests {

    private static final String VALID_CONTACT = """
            {
              "firstName": "Ana",
              "lastName": "Conceição",
              "email": "ana@example.com",
              "phone": "(83) 98888-7777",
              "role": "current-student",
              "department": "registrar",
              "subject": "Academic transcript",
              "message": "I would like to request my academic transcript.",
              "consent": true
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContactRepository repository;

    @BeforeEach
    void clearTable() {
        repository.deleteAll();
    }

    @Test
    void pingReturnsOk() throws Exception {
        mockMvc.perform(get("/api/ping"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"))
                .andExpect(jsonPath("$.message").value("pong"));
    }

    @Test
    void validSubmissionSavesEveryField() throws Exception {
        submit(VALID_CONTACT)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());

        assertThat(repository.findAll()).hasSize(1);
        Contact saved = repository.findAll().getFirst();
        assertThat(saved.getFirstName()).isEqualTo("Ana");
        assertThat(saved.getLastName()).isEqualTo("Conceição");
        assertThat(saved.getEmail()).isEqualTo("ana@example.com");
        assertThat(saved.getPhone()).isEqualTo("(83) 98888-7777");
        assertThat(saved.getRole()).isEqualTo("current-student");
        assertThat(saved.getDepartment()).isEqualTo("registrar");
        assertThat(saved.getSubject()).isEqualTo("Academic transcript");
        assertThat(saved.getMessage()).isEqualTo("I would like to request my academic transcript.");
        assertThat(saved.isConsent()).isTrue();
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void emptyPhoneIsSavedAsNull() throws Exception {
        submit(VALID_CONTACT.replace("(83) 98888-7777", "")).andExpect(status().isCreated());

        assertThat(repository.findAll().getFirst().getPhone()).isNull();
    }

    @Test
    void invalidSubmissionReportsFieldsAndDoesNotSave() throws Exception {
        String invalid = VALID_CONTACT
                .replace("\"Ana\"", "\"  \"")
                .replace("ana@example.com", "wrong-email")
                .replace("(83) 98888-7777", "123")
                .replace("registrar", "nonexistent")
                .replace("I would like to request my academic transcript.", "Short")
                .replace("true", "false");

        submit(invalid)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Please check the form fields."))
                .andExpect(jsonPath("$.errors.length()").value(6))
                .andExpect(jsonPath("$.errors.firstName").value("Please enter your first name."))
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.phone").exists())
                .andExpect(jsonPath("$.errors.department").exists())
                .andExpect(jsonPath("$.errors.message").exists())
                .andExpect(jsonPath("$.errors.consent").exists());

        assertThat(repository.count()).isZero();
    }

    @Test
    void missingFieldsAreRejected() throws Exception {
        // Every field is required except the phone number
        submit("{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(8))
                .andExpect(jsonPath("$.errors.phone").doesNotExist());

        assertThat(repository.count()).isZero();
    }

    @Test
    void malformedJsonIsRejected() throws Exception {
        submit("{ this is not json")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    void corsAllowsOnlyConfiguredOrigins() throws Exception {
        mockMvc.perform(options("/api/contacts")
                .header("Origin", "http://127.0.0.1:5500")
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://127.0.0.1:5500"));

        mockMvc.perform(options("/api/contacts")
                .header("Origin", "https://unknown-site.com")
                .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }

    private ResultActions submit(String json) throws Exception {
        return mockMvc.perform(post("/api/contacts").contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
