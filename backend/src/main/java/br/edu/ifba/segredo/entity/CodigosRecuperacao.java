package br.edu.ifba.segredo.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.util.Map;

@Entity
@DiscriminatorValue("CODIGOS")
public class CodigosRecuperacao extends ItemCofre {

    private String servico;

    private Integer quantidadeCodigos;

    protected CodigosRecuperacao() {
    }

    public CodigosRecuperacao(Usuario usuario, String titulo, Categoria categoria,
                              String servico, int quantidadeCodigos) {
        super(usuario, titulo, categoria);
        this.servico = servico;
        this.quantidadeCodigos = quantidadeCodigos;
    }

    @Override
    protected void validarCamposEspecificos() {
        exigirPreenchido(servico, "serviço");
        if (quantidadeCodigos == null || quantidadeCodigos < 1) {
            throw new IllegalArgumentException("Informe pelo menos um código de recuperação.");
        }
    }

    @Override
    public String resumo() {
        return quantidadeCodigos + " códigos de " + servico;
    }

    @Override
    public TipoItem getTipo() {
        return TipoItem.CODIGOS;
    }

    @Override
    public Map<String, Object> detalhes() {
        return Map.of("servico", servico, "quantidadeCodigos", quantidadeCodigos);
    }

    public void alterarCodigos(String novoServico, int novaQuantidade) {
        this.servico = novoServico;
        this.quantidadeCodigos = novaQuantidade;
    }

    public String getServico() {
        return servico;
    }

    public Integer getQuantidadeCodigos() {
        return quantidadeCodigos;
    }
}
