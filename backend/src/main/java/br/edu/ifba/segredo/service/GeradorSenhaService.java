package br.edu.ifba.segredo.service;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GeradorSenhaService {

    private static final int TAMANHO_MINIMO = 8;
    private static final int TAMANHO_MAXIMO = 128;

    private final SecureRandom aleatorio = new SecureRandom();

    public String gerar(int tamanho, Set<TipoCaractere> tipos) {
        if (tamanho < TAMANHO_MINIMO || tamanho > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException("O tamanho deve ficar entre 8 e 128 caracteres.");
        }
        if (tipos == null || tipos.isEmpty()) {
            throw new IllegalArgumentException("Escolha pelo menos um tipo de caractere.");
        }
        List<Character> senha = new ArrayList<>();
        tipos.forEach(tipo -> senha.add(sortear(tipo.caracteres())));
        String todos = tipos.stream().map(TipoCaractere::caracteres).collect(Collectors.joining());
        while (senha.size() < tamanho) {
            senha.add(sortear(todos));
        }
        Collections.shuffle(senha, aleatorio);
        return senha.stream().map(String::valueOf).collect(Collectors.joining());
    }

    private char sortear(String caracteres) {
        return caracteres.charAt(aleatorio.nextInt(caracteres.length()));
    }
}
