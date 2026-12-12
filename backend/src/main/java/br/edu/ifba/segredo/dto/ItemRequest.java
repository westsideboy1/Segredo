package br.edu.ifba.segredo.dto;

import br.edu.ifba.segredo.entity.Categoria;
import br.edu.ifba.segredo.entity.ItemCofre;
import br.edu.ifba.segredo.entity.Usuario;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "tipo")
@JsonSubTypes({
        @JsonSubTypes.Type(value = CredencialRequest.class, name = "CREDENCIAL"),
        @JsonSubTypes.Type(value = NotaRequest.class, name = "NOTA"),
        @JsonSubTypes.Type(value = CodigosRequest.class, name = "CODIGOS")
})
public sealed interface ItemRequest permits CredencialRequest, NotaRequest, CodigosRequest {

    String titulo();

    Long categoriaId();

    String conteudoSigiloso();

    ItemCofre criarItem(Usuario dono, Categoria categoria);

    void atualizar(ItemCofre item);
}
