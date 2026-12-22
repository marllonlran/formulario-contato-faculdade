package br.com.horizonte.contato.dto;

import java.time.LocalDateTime;

import br.com.horizonte.contato.model.Contato;

public record ContatoAdmin(Long id, String nome, String sobrenome, String email, String telefone, String perfil,
        String setor, String assunto, String mensagem, LocalDateTime criadoEm, boolean lida) {

    public static ContatoAdmin de(Contato contato) {
        return new ContatoAdmin(contato.getId(), contato.getNome(), contato.getSobrenome(), contato.getEmail(),
                contato.getTelefone(), contato.getPerfil(), contato.getSetor(), contato.getAssunto(),
                contato.getMensagem(), contato.getCriadoEm(), contato.isLida());
    }
}
