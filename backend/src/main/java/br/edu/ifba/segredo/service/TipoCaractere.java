package br.edu.ifba.segredo.service;

public enum TipoCaractere {
    MINUSCULAS("abcdefghijklmnopqrstuvwxyz"),
    MAIUSCULAS("ABCDEFGHIJKLMNOPQRSTUVWXYZ"),
    NUMEROS("0123456789"),
    SIMBOLOS("!@#$%&*()-_=+[]{};:,.?/");

    private final String caracteres;

    TipoCaractere(String caracteres) {
        this.caracteres = caracteres;
    }

    public String caracteres() {
        return caracteres;
    }

    public boolean presenteEm(String texto) {
        return texto.chars().anyMatch(c -> caracteres.indexOf(c) >= 0);
    }
}
