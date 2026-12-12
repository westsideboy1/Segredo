package br.edu.ifba.segredo.exception;

public class CofreBloqueadoException extends RuntimeException {

    public CofreBloqueadoException() {
        super("O cofre está bloqueado. Desbloqueie com a senha mestra.");
    }
}
