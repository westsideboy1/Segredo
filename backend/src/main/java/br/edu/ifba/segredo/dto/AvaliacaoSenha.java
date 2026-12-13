package br.edu.ifba.segredo.dto;

import br.edu.ifba.segredo.service.ForcaSenha;

import java.util.List;

public record AvaliacaoSenha(ForcaSenha forca, List<String> sugestoes) {
}
