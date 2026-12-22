package br.com.horizonte.contato.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.horizonte.contato.dto.ContatoRequisicao;
import br.com.horizonte.contato.dto.ContatoResposta;
import br.com.horizonte.contato.model.Contato;
import br.com.horizonte.contato.repository.ContatoRepository;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/contatos")
public class ContatoController {

    private final ContatoRepository repository;

    public ContatoController(ContatoRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContatoResposta criar(@Valid @RequestBody ContatoRequisicao requisicao) {
        Contato contato = repository.save(requisicao.paraEntidade());
        return new ContatoResposta(contato.getId(), "Contato salvo com sucesso.");
    }
}
