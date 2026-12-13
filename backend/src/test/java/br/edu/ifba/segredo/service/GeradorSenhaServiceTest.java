package br.edu.ifba.segredo.service;

import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GeradorSenhaServiceTest {

    private final GeradorSenhaService gerador = new GeradorSenhaService();

    @Test
    void geraNoTamanhoPedidoComTodosOsTiposEscolhidos() {
        String senha = gerador.gerar(20, EnumSet.allOf(TipoCaractere.class));

        assertThat(senha).hasSize(20);
        for (TipoCaractere tipo : TipoCaractere.values()) {
            assertThat(tipo.presenteEm(senha)).as(tipo.name()).isTrue();
        }
    }

    @Test
    void usaSomenteOsTiposEscolhidos() {
        String senha = gerador.gerar(30, Set.of(TipoCaractere.NUMEROS));

        assertThat(senha).containsOnlyDigits();
    }

    @Test
    void duasSenhasGeradasSaoDiferentes() {
        Set<TipoCaractere> todos = EnumSet.allOf(TipoCaractere.class);

        assertThat(gerador.gerar(16, todos)).isNotEqualTo(gerador.gerar(16, todos));
    }

    @Test
    void recusaTamanhoForaDoLimiteENenhumTipo() {
        assertThatThrownBy(() -> gerador.gerar(4, EnumSet.allOf(TipoCaractere.class)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> gerador.gerar(16, Set.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
