package br.com.horizonte.contact.dto;

import java.time.LocalDateTime;

import br.com.horizonte.contact.model.Contact;

public record AdminContact(Long id, String firstName, String lastName, String email, String phone, String role,
        String department, String subject, String message, LocalDateTime createdAt, boolean read) {

    public static AdminContact from(Contact contact) {
        return new AdminContact(contact.getId(), contact.getFirstName(), contact.getLastName(), contact.getEmail(),
                contact.getPhone(), contact.getRole(), contact.getDepartment(), contact.getSubject(),
                contact.getMessage(), contact.getCreatedAt(), contact.isRead());
    }
}
