package br.com.horizonte.contact.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.horizonte.contact.model.Contact;

public interface ContactRepository extends JpaRepository<Contact, Long> {

    Slice<Contact> findAllByOrderByIdDesc(Pageable page);

    Slice<Contact> findByReadFalseOrderByIdDesc(Pageable page);

    long countByReadFalse();
}
