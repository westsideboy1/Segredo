package br.edu.ifba.segredo.service;

import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class CriptografiaService {

    private static final int ITERACOES_PBKDF2 = 600_000;
    private static final int TAMANHO_CHAVE_BITS = 256;
    private static final int TAMANHO_SALT = 16;
    private static final int TAMANHO_IV = 12;
    private static final int TAMANHO_TAG_BITS = 128;

    private final SecureRandom aleatorio = new SecureRandom();

    public byte[] gerarSalt() {
        return bytesAleatorios(TAMANHO_SALT);
    }

    public SecretKey derivarChave(String senhaMestra, byte[] salt) {
        try {
            PBEKeySpec especificacao = new PBEKeySpec(senhaMestra.toCharArray(), salt, ITERACOES_PBKDF2, TAMANHO_CHAVE_BITS);
            byte[] chave = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(especificacao).getEncoded();
            especificacao.clearPassword();
            return new SecretKeySpec(chave, "AES");
        } catch (GeneralSecurityException erro) {
            throw new IllegalStateException("Falha ao derivar a chave do cofre.", erro);
        }
    }

    public String cifrar(String textoAberto, SecretKey chave) {
        try {
            byte[] iv = bytesAleatorios(TAMANHO_IV);
            Cipher cifra = Cipher.getInstance("AES/GCM/NoPadding");
            cifra.init(Cipher.ENCRYPT_MODE, chave, new GCMParameterSpec(TAMANHO_TAG_BITS, iv));
            byte[] cifrado = cifra.doFinal(textoAberto.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(ByteBuffer.allocate(iv.length + cifrado.length).put(iv).put(cifrado).array());
        } catch (GeneralSecurityException erro) {
            throw new IllegalStateException("Falha ao cifrar o segredo.", erro);
        }
    }

    public String decifrar(String textoCifrado, SecretKey chave) {
        try {
            ByteBuffer dados = ByteBuffer.wrap(Base64.getDecoder().decode(textoCifrado));
            byte[] iv = new byte[TAMANHO_IV];
            dados.get(iv);
            byte[] cifrado = new byte[dados.remaining()];
            dados.get(cifrado);
            Cipher cifra = Cipher.getInstance("AES/GCM/NoPadding");
            cifra.init(Cipher.DECRYPT_MODE, chave, new GCMParameterSpec(TAMANHO_TAG_BITS, iv));
            return new String(cifra.doFinal(cifrado), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException erro) {
            throw new IllegalStateException("Falha ao decifrar o segredo.", erro);
        }
    }

    private byte[] bytesAleatorios(int tamanho) {
        byte[] bytes = new byte[tamanho];
        aleatorio.nextBytes(bytes);
        return bytes;
    }
}
