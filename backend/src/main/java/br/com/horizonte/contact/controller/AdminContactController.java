package br.com.horizonte.contact.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import br.com.horizonte.contact.dto.ReadUpdate;
import br.com.horizonte.contact.dto.AdminContact;
import br.com.horizonte.contact.dto.ContactPage;
import br.com.horizonte.contact.model.Contact;
import br.com.horizonte.contact.repository.ContactRepository;
import jakarta.validation.Valid;

// Access is restricted to the administrator in SecurityConfig
@RestController
@RequestMapping("/api/admin/contacts")
public class AdminContactController {

    private static final int PAGE_SIZE = 30;

    private final ContactRepository repository;

    public AdminContactController(ContactRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public ContactPage list(@RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(defaultValue = "0") int page) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE);
        Slice<Contact> contacts = unreadOnly
                ? repository.findByReadFalseOrderByIdDesc(pageable)
                : repository.findAllByOrderByIdDesc(pageable);

        return new ContactPage(contacts.map(AdminContact::from).getContent(), contacts.hasNext(),
                repository.countByReadFalse());
    }

    @PatchMapping("/{id}")
    public AdminContact updateRead(@PathVariable Long id, @Valid @RequestBody ReadUpdate update) {
        Contact contact = find(id);
        contact.setRead(update.read());
        return AdminContact.from(repository.save(contact));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        repository.delete(find(id));
    }

    private Contact find(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
