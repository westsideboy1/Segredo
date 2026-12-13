package br.edu.ifba.segredo.dto;

import jakarta.validation.constraints.NotBlank;

public record SenhaRequest(@NotBlank String senha) {
}
