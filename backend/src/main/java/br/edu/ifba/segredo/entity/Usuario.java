package br.edu.ifba.segredo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false)
    private String senhaHash;

    @Column(nullable = false, length = 16)
    private byte[] saltCofre;

    protected Usuario() {
    }

    public Usuario(String nome, String email, String senhaHash, byte[] saltCofre) {
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
        this.saltCofre = saltCofre;
    }

    public void atualizarPerfil(String novoNome, String novoEmail) {
        this.nome = novoNome;
        this.email = novoEmail;
    }

    public void redefinirSenha(String novaSenhaHash, byte[] novoSaltCofre) {
        this.senhaHash = novaSenhaHash;
        this.saltCofre = novoSaltCofre.clone();
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public byte[] getSaltCofre() {
        return saltCofre.clone();
    }
}
