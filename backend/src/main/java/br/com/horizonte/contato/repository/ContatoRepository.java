package br.com.horizonte.contato.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.horizonte.contato.model.Contato;

public interface ContatoRepository extends JpaRepository<Contato, Long> {
}
