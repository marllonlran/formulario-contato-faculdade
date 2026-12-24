package br.com.horizonte.contato.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.horizonte.contato.model.Contato;

public interface ContatoRepository extends JpaRepository<Contato, Long> {

    Slice<Contato> findAllByOrderByIdDesc(Pageable pagina);

    Slice<Contato> findByLidaFalseOrderByIdDesc(Pageable pagina);

    long countByLidaFalse();
}
