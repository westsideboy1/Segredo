package br.edu.ifba.segredo.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.util.Map;

@Entity
@DiscriminatorValue("NOTA")
public class NotaSegura extends ItemCofre {

    protected NotaSegura() {
    }

    public NotaSegura(Usuario usuario, String titulo, Categoria categoria) {
        super(usuario, titulo, categoria);
    }

    @Override
    protected void validarCamposEspecificos() {
    }

    @Override
    public String resumo() {
        return "Nota segura";
    }

    @Override
    public TipoItem getTipo() {
        return TipoItem.NOTA;
    }

    @Override
    public Map<String, Object> detalhes() {
        return Map.of();
    }
}
