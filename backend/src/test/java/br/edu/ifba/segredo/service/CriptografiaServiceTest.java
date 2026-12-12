package br.edu.ifba.segredo.service;

import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CriptografiaServiceTest {

    private final CriptografiaService criptografia = new CriptografiaService();
    private final byte[] salt = criptografia.gerarSalt();
    private final SecretKey chave = criptografia.derivarChave("senha-mestra-ficticia", salt);

    @Test
    void cifraEDecifraDeVolta() {
        String cifrado = criptografia.cifrar("minha-senha-da-steam", chave);

        assertThat(cifrado).doesNotContain("minha-senha-da-steam");
        assertThat(criptografia.decifrar(cifrado, chave)).isEqualTo("minha-senha-da-steam");
    }

    @Test
    void mesmoTextoGeraCifrasDiferentesPorCausaDoIv() {
        assertThat(criptografia.cifrar("mesmo texto", chave))
                .isNotEqualTo(criptografia.cifrar("mesmo texto", chave));
    }

    @Test
    void mesmaSenhaEMesmoSaltDerivamAMesmaChave() {
        SecretKey outraVez = criptografia.derivarChave("senha-mestra-ficticia", salt);

        assertThat(outraVez.getEncoded()).isEqualTo(chave.getEncoded());
    }

    @Test
    void senhaMestraErradaNaoDecifra() {
        String cifrado = criptografia.cifrar("segredo", chave);
        SecretKey chaveErrada = criptografia.derivarChave("senha-errada", salt);

        assertThatThrownBy(() -> criptografia.decifrar(cifrado, chaveErrada))
                .isInstanceOf(IllegalStateException.class);
    }
}
