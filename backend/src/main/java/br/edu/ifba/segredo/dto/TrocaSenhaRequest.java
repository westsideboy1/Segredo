package br.edu.ifba.segredo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TrocaSenhaRequest(
        @NotBlank String senhaAtual,
        @NotBlank @Size(min = 8, max = 72, message = "A nova senha mestra deve ter entre 8 e 72 caracteres.") String novaSenha) {
}
