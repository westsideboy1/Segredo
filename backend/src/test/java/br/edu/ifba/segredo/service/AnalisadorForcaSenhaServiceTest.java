package br.edu.ifba.segredo.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AnalisadorForcaSenhaServiceTest {

    private final AnalisadorForcaSenhaService analisador = new AnalisadorForcaSenhaService();

    @Test
    void senhaComumEhFraca() {
        assertThat(analisador.avaliar("123456").forca()).isEqualTo(ForcaSenha.FRACA);
    }

    @Test
    void senhaMediaRecebeSugestoes() {
        var avaliacao = analisador.avaliar("eduardo2026");

        assertThat(avaliacao.forca()).isEqualTo(ForcaSenha.FRACA);
        assertThat(avaliacao.sugestoes()).contains("Use pelo menos 16 caracteres.", "Inclua simbolos.");
    }

    @Test
    void senhaLongaEVariadaEhForte() {
        var avaliacao = analisador.avaliar("Tr0ca-Esta#Senha-Ficticia");

        assertThat(avaliacao.forca()).isEqualTo(ForcaSenha.FORTE);
        assertThat(avaliacao.sugestoes()).isEmpty();
    }
}
