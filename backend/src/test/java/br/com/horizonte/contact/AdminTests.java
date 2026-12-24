package br.com.horizonte.contact;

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

import br.com.horizonte.contact.model.Contact;
import br.com.horizonte.contact.repository.ContactRepository;

@SpringBootTest
@AutoConfigureMockMvc
class AdminTests {

    private static final String API = "/api/admin/contacts";
    private static final String PASSWORD = "password-used-only-in-tests";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContactRepository repository;

    private Contact first;
    private Contact second;

    @BeforeEach
    void setUpContacts() {
        repository.deleteAll();
        first = repository.save(contact("First"));
        second = repository.save(contact("Second"));
    }

    @Test
    void withoutLoginNothingIsVisibleOrEditable() throws Exception {
        mockMvc.perform(get(API)).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/admin")).andExpect(redirectedUrl("/admin/login"));
        mockMvc.perform(get("/admin/index.html")).andExpect(redirectedUrl("/admin/login"));
        mockMvc.perform(delete(API + "/" + first.getId()).with(csrf())).andExpect(status().isUnauthorized());
        mockMvc.perform(patch(API + "/" + first.getId()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"read\":true}"))
                .andExpect(status().isUnauthorized());

        assertThat(repository.count()).isEqualTo(2);
        assertThat(repository.countByReadFalse()).isEqualTo(2);
    }

    @Test
    void unknownRoutesAreDenied() throws Exception {
        mockMvc.perform(get("/api/contacts")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/actuator/env")).andExpect(status().isUnauthorized());
    }

    @Test
    void validLoginOpensTheListAndUserCanLogOut() throws Exception {
        MockHttpSession session = (MockHttpSession) logIn("192.0.2.1", PASSWORD)
                .andExpect(status().isNoContent())
                .andReturn().getRequest().getSession();

        mockMvc.perform(get(API).session(session)).andExpect(status().isOk());
        mockMvc.perform(post("/admin/logout").session(session).with(csrf())).andExpect(status().isNoContent());
        assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void fiveWrongPasswordsBlockOnlyThatAddress() throws Exception {
        for (int i = 0; i < 5; i++) {
            logIn("192.0.2.2", "wrong-password").andExpect(status().isUnauthorized());
        }

        logIn("192.0.2.2", PASSWORD).andExpect(status().isTooManyRequests());
        mockMvc.perform(post(URI.create("/admin/%6Cogin")).with(csrf()).with(address("192.0.2.2"))
                .param("username", "admin").param("password", PASSWORD))
                .andExpect(status().isTooManyRequests());
        logIn("192.0.2.3", PASSWORD).andExpect(status().isNoContent());
    }

    @Test
    void listsNewestFirstAndFiltersUnread() throws Exception {
        mockMvc.perform(get(API).with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contacts.length()").value(2))
                .andExpect(jsonPath("$.contacts[0].firstName").value("Second"))
                .andExpect(jsonPath("$.hasMore").value(false))
                .andExpect(jsonPath("$.unread").value(2));

        mockMvc.perform(patch(API + "/" + second.getId()).with(admin()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"read\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.read").value(true));

        mockMvc.perform(get(API).param("unreadOnly", "true").with(admin()))
                .andExpect(jsonPath("$.contacts.length()").value(1))
                .andExpect(jsonPath("$.contacts[0].firstName").value("First"))
                .andExpect(jsonPath("$.unread").value(1));
    }

    @Test
    void splitsIntoPages() throws Exception {
        for (int i = 0; i < 29; i++) {
            repository.save(contact("Extra"));
        }

        mockMvc.perform(get(API).with(admin()))
                .andExpect(jsonPath("$.contacts.length()").value(30))
                .andExpect(jsonPath("$.hasMore").value(true));
        mockMvc.perform(get(API).param("page", "1").with(admin()))
                .andExpect(jsonPath("$.contacts.length()").value(1))
                .andExpect(jsonPath("$.hasMore").value(false));
    }

    @Test
    void deletesMessageAndReportsWhenMissing() throws Exception {
        String url = API + "/" + first.getId();

        mockMvc.perform(delete(url).with(admin()).with(csrf())).andExpect(status().isNoContent());
        mockMvc.perform(delete(url).with(admin()).with(csrf())).andExpect(status().isNotFound());

        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void changeWithoutCsrfTokenIsRejected() throws Exception {
        mockMvc.perform(delete(API + "/" + first.getId()).with(admin())).andExpect(status().isForbidden());

        assertThat(repository.count()).isEqualTo(2);
    }

    @Test
    void otherSitesCannotAccessTheRestrictedArea() throws Exception {
        mockMvc.perform(options(API)
                .header("Origin", "http://localhost:5500")
                .header("Access-Control-Request-Method", "GET"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    private ResultActions logIn(String address, String password) throws Exception {
        return mockMvc.perform(post("/admin/login").with(csrf()).with(address(address))
                .param("username", "admin").param("password", password));
    }

    private static RequestPostProcessor address(String address) {
        return request -> {
            request.setRemoteAddr(address);
            return request;
        };
    }

    private static RequestPostProcessor admin() {
        return user("admin").roles("ADMIN");
    }

    private static Contact contact(String firstName) {
        return new Contact(firstName, "Silva", "ana@example.com", null, "alumnus", "other", "Subject",
                "A message with more than twenty characters.", true);
    }
}
