package br.edu.ifba.segredo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CadastroRequest(
        @NotBlank @Size(max = 100) String nome,
        @NotBlank @Email(regexp = EMAIL_COM_DOMINIO, message = "Informe um e-mail válido, como nome@exemplo.com.") @Size(max = 150) String email,
        @NotBlank @Size(min = 8, max = 72, message = "A senha mestra deve ter entre 8 e 72 caracteres.") String senha) {

    public static final String EMAIL_COM_DOMINIO = ".+@.+\\..+";
}
