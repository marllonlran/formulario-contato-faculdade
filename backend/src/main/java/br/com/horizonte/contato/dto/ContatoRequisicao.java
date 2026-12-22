package br.com.horizonte.contato.dto;

import br.com.horizonte.contato.model.Contato;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ContatoRequisicao(
        @NotBlank(message = "Informe seu nome.")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
        String nome,

        @NotBlank(message = "Informe seu sobrenome.")
        @Size(max = 100, message = "O sobrenome deve ter no máximo 100 caracteres.")
        String sobrenome,

        @NotBlank(message = "Informe um e-mail válido.")
        @Email(message = "Informe um e-mail válido.")
        @Size(max = 254, message = "O e-mail deve ter no máximo 254 caracteres.")
        String email,

        // Opcional: aceita nulo, vazio ou o formato da máscara do formulário
        @Pattern(regexp = "|\\(\\d{2}\\) \\d{4,5}-\\d{4}", message = "Informe o telefone no formato (00) 00000-0000.")
        String telefone,

        @NotNull(message = "Selecione um perfil.")
        @Pattern(regexp = "prospective-student|current-student|parent-guardian|alumnus", message = "Selecione um perfil válido.")
        String perfil,

        @NotNull(message = "Selecione um setor.")
        @Pattern(regexp = "admissions|tuition|registrar|internships-careers|it-support|other", message = "Selecione um setor válido.")
        String setor,

        @NotBlank(message = "Informe o assunto.")
        @Size(max = 100, message = "O assunto deve ter no máximo 100 caracteres.")
        String assunto,

        @NotBlank(message = "A mensagem deve ter entre 20 e 1000 caracteres.")
        @Size(min = 20, max = 1000, message = "A mensagem deve ter entre 20 e 1000 caracteres.")
        String mensagem,

        @NotNull(message = "É preciso autorizar o contato.")
        @AssertTrue(message = "É preciso autorizar o contato.")
        Boolean consentimento) {

    public Contato paraEntidade() {
        String telefoneInformado = telefone == null || telefone.isEmpty() ? null : telefone;
        return new Contato(nome, sobrenome, email, telefoneInformado, perfil, setor, assunto, mensagem, consentimento);
    }
}
