package br.com.horizonte.contato.dto;

import java.util.List;

public record PaginaContatos(List<ContatoAdmin> contatos, boolean temMais, long naoLidas) {
}
