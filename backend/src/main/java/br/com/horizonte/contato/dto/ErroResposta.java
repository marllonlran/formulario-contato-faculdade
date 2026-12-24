package br.com.horizonte.contato.dto;

import java.util.Map;

public record ErroResposta(String mensagem, Map<String, String> erros) {
}
