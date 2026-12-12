package br.edu.ifba.segredo.service;

import br.edu.ifba.segredo.entity.Usuario;
import br.edu.ifba.segredo.exception.CofreBloqueadoException;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

@Service
public class CofreService {

    private final CriptografiaService criptografia;
    private final SessaoDoCofre sessao;

    public CofreService(CriptografiaService criptografia, SessaoDoCofre sessao) {
        this.criptografia = criptografia;
        this.sessao = sessao;
    }

    public void desbloquear(Usuario usuario, String senhaMestra) {
        sessao.guardar(criptografia.derivarChave(senhaMestra, usuario.getSaltCofre()));
    }

    public String cifrar(String textoAberto) {
        return criptografia.cifrar(textoAberto, chaveAtual());
    }

    public String decifrar(String textoCifrado) {
        return criptografia.decifrar(textoCifrado, chaveAtual());
    }

    private SecretKey chaveAtual() {
        return sessao.chave().orElseThrow(CofreBloqueadoException::new);
    }
}
