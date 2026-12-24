package br.com.horizonte.contato.controller;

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

import br.com.horizonte.contato.dto.AlteracaoLida;
import br.com.horizonte.contato.dto.ContatoAdmin;
import br.com.horizonte.contato.dto.PaginaContatos;
import br.com.horizonte.contato.model.Contato;
import br.com.horizonte.contato.repository.ContatoRepository;
import jakarta.validation.Valid;

// O acesso é restrito ao administrador em SegurancaConfig
@RestController
@RequestMapping("/api/admin/contatos")
public class AdminContatoController {

    private static final int TAMANHO_PAGINA = 30;

    private final ContatoRepository repository;

    public AdminContatoController(ContatoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public PaginaContatos listar(@RequestParam(defaultValue = "false") boolean somenteNaoLidas,
            @RequestParam(defaultValue = "0") int pagina) {
        Pageable pedido = PageRequest.of(Math.max(pagina, 0), TAMANHO_PAGINA);
        Slice<Contato> contatos = somenteNaoLidas
                ? repository.findByLidaFalseOrderByIdDesc(pedido)
                : repository.findAllByOrderByIdDesc(pedido);

        return new PaginaContatos(contatos.map(ContatoAdmin::de).getContent(), contatos.hasNext(),
                repository.countByLidaFalse());
    }

    @PatchMapping("/{id}")
    public ContatoAdmin alterarLida(@PathVariable Long id, @Valid @RequestBody AlteracaoLida alteracao) {
        Contato contato = buscar(id);
        contato.setLida(alteracao.lida());
        return ContatoAdmin.de(repository.save(contato));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        repository.delete(buscar(id));
    }

    private Contato buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
