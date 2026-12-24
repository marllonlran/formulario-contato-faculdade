package br.com.horizonte.contato.dto;

import jakarta.validation.constraints.NotNull;

public record AlteracaoLida(@NotNull(message = "Informe se a mensagem foi lida.") Boolean lida) {
}
