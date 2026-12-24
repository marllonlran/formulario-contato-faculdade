package br.com.horizonte.contact.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.horizonte.contact.dto.ContactRequest;
import br.com.horizonte.contact.dto.ContactResponse;
import br.com.horizonte.contact.model.Contact;
import br.com.horizonte.contact.repository.ContactRepository;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/contacts")
public class ContactController {

    private final ContactRepository repository;

    public ContactController(ContactRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContactResponse create(@Valid @RequestBody ContactRequest request) {
        Contact contact = repository.save(request.toEntity());
        return new ContactResponse(contact.getId(), "Contact saved successfully.");
    }
}
