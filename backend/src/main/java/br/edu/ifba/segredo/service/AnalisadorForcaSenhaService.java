package br.edu.ifba.segredo.service;

import br.edu.ifba.segredo.dto.AvaliacaoSenha;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class AnalisadorForcaSenhaService {

    private static final Set<String> SENHAS_COMUNS = Set.of(
            "123456", "12345678", "123456789", "1234567890", "111111", "000000",
            "password", "senha", "senha123", "qwerty", "abc123", "admin", "iloveyou");

    public AvaliacaoSenha avaliar(String senha) {
        if (SENHAS_COMUNS.contains(senha.toLowerCase())) {
            return new AvaliacaoSenha(ForcaSenha.FRACA, List.of("Esta senha está entre as mais usadas do mundo."));
        }
        List<String> sugestoes = new ArrayList<>();
        int pontos = pontuarTamanho(senha, sugestoes);
        for (TipoCaractere tipo : TipoCaractere.values()) {
            if (tipo.presenteEm(senha)) {
                pontos++;
            } else {
                sugestoes.add("Inclua " + tipo.name().toLowerCase() + ".");
            }
        }
        return new AvaliacaoSenha(classificar(pontos), sugestoes);
    }

    private int pontuarTamanho(String senha, List<String> sugestoes) {
        if (senha.length() >= 16) {
            return 2;
        }
        sugestoes.add("Use pelo menos 16 caracteres.");
        return senha.length() >= 12 ? 1 : 0;
    }

    private ForcaSenha classificar(int pontos) {
        if (pontos >= 5) {
            return ForcaSenha.FORTE;
        }
        return pontos >= 3 ? ForcaSenha.MEDIA : ForcaSenha.FRACA;
    }
}
