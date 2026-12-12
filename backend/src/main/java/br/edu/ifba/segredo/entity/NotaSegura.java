package br.edu.ifba.segredo.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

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
}
