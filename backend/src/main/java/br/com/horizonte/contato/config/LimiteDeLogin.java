package br.com.horizonte.contato.config;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;

// Bloqueia por alguns minutos o endereço que erra a senha várias vezes seguidas
@Component
public class LimiteDeLogin {

    private static final int MAXIMO_DE_FALHAS = 5;
    private static final Duration BLOQUEIO = Duration.ofMinutes(15);

    private record Falhas(int total, Instant ultima) {
        boolean expirou() {
            return ultima.plus(BLOQUEIO).isBefore(Instant.now());
        }
    }

    private final Map<String, Falhas> falhasPorEndereco = new ConcurrentHashMap<>();

    public boolean bloqueado(HttpServletRequest requisicao) {
        Falhas falhas = falhasPorEndereco.get(endereco(requisicao));
        return falhas != null && !falhas.expirou() && falhas.total() >= MAXIMO_DE_FALHAS;
    }

    public void registrarFalha(HttpServletRequest requisicao) {
        falhasPorEndereco.values().removeIf(Falhas::expirou);
        falhasPorEndereco.merge(endereco(requisicao), new Falhas(1, Instant.now()),
                (atual, nova) -> new Falhas(atual.total() + 1, nova.ultima()));
    }

    public void limpar(HttpServletRequest requisicao) {
        falhasPorEndereco.remove(endereco(requisicao));
    }

    // O Railway informa o endereço real do visitante em X-Real-IP
    private String endereco(HttpServletRequest requisicao) {
        String real = requisicao.getHeader("X-Real-IP");
        return real != null ? real : requisicao.getRemoteAddr();
    }
}
