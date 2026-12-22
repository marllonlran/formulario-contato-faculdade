package br.com.horizonte.contato.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "contatos")
public class Contato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 100)
    private String sobrenome;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(length = 20)
    private String telefone;

    @Column(nullable = false, length = 30)
    private String perfil;

    @Column(nullable = false, length = 30)
    private String setor;

    @Column(nullable = false, length = 100)
    private String assunto;

    @Column(nullable = false, length = 1000)
    private String mensagem;

    @Column(nullable = false)
    private boolean consentimento;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @Column(nullable = false)
    private boolean lida;

    // Exigido pelo JPA
    protected Contato() {
    }

    public Contato(String nome, String sobrenome, String email, String telefone, String perfil,
            String setor, String assunto, String mensagem, boolean consentimento) {
        this.nome = nome;
        this.sobrenome = sobrenome;
        this.email = email;
        this.telefone = telefone;
        this.perfil = perfil;
        this.setor = setor;
        this.assunto = assunto;
        this.mensagem = mensagem;
        this.consentimento = consentimento;
        this.criadoEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getSobrenome() {
        return sobrenome;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getPerfil() {
        return perfil;
    }

    public String getSetor() {
        return setor;
    }

    public String getAssunto() {
        return assunto;
    }

    public String getMensagem() {
        return mensagem;
    }

    public boolean isConsentimento() {
        return consentimento;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public boolean isLida() {
        return lida;
    }

    public void setLida(boolean lida) {
        this.lida = lida;
    }
}
