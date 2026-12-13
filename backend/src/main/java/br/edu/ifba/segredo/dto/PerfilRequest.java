package br.edu.ifba.segredo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import static br.edu.ifba.segredo.dto.CadastroRequest.EMAIL_COM_DOMINIO;

public record PerfilRequest(
        @NotBlank @Size(max = 100) String nome,
        @NotBlank @Email(regexp = EMAIL_COM_DOMINIO, message = "Informe um e-mail válido, como nome@exemplo.com.") @Size(max = 150) String email,
        String senhaAtual) {
}
