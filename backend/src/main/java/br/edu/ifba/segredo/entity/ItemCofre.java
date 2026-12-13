package br.edu.ifba.segredo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo")
public abstract class ItemCofre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String segredoCifrado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    private LocalDateTime criadoEm;

    private LocalDateTime atualizadoEm;

    protected ItemCofre() {
    }

    protected ItemCofre(Usuario usuario, String titulo, Categoria categoria) {
        this.usuario = usuario;
        this.titulo = titulo;
        this.categoria = categoria;
    }

    public final void validar() {
        exigirPreenchido(titulo, "título");
        validarCamposEspecificos();
    }

    protected abstract void validarCamposEspecificos();

    public abstract String resumo();

    public abstract TipoItem getTipo();

    public abstract Map<String, Object> detalhes();

    public boolean segredoEhSenha() {
        return false;
    }

    protected static void exigirPreenchido(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("O campo " + campo + " é obrigatório.");
        }
    }

    public void alterarTitulo(String novoTitulo) {
        this.titulo = novoTitulo;
    }

    public void moverPara(Categoria novaCategoria) {
        this.categoria = novaCategoria;
    }

    public void guardarSegredoCifrado(String segredoCifrado) {
        this.segredoCifrado = segredoCifrado;
    }

    @PrePersist
    private void aoCriar() {
        criadoEm = LocalDateTime.now();
        atualizadoEm = criadoEm;
    }

    @PreUpdate
    private void aoAtualizar() {
        atualizadoEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getSegredoCifrado() {
        return segredoCifrado;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }
}
