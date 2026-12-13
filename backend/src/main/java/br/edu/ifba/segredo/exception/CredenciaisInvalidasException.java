package br.edu.ifba.segredo.exception;

public class CredenciaisInvalidasException extends RuntimeException {

    public CredenciaisInvalidasException() {
        this("E-mail ou senha incorretos.");
    }

    public CredenciaisInvalidasException(String mensagem) {
        super(mensagem);
    }
}
