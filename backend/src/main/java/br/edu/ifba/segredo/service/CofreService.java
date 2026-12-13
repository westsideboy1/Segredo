package br.edu.ifba.segredo.service;

import br.edu.ifba.segredo.entity.Usuario;
import br.edu.ifba.segredo.exception.CofreBloqueadoException;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

@Service
public class CofreService {

    private final CriptografiaService criptografia;
    private final SessaoDoCofre sessao;
    private final UsuarioService usuarioService;

    public CofreService(CriptografiaService criptografia, SessaoDoCofre sessao, UsuarioService usuarioService) {
        this.criptografia = criptografia;
        this.sessao = sessao;
        this.usuarioService = usuarioService;
    }

    public void desbloquear(Usuario usuario, String senhaMestra) {
        sessao.guardar(criptografia.derivarChave(senhaMestra, usuario.getSaltCofre()));
    }

    public void desbloquear(Long usuarioId, String senhaMestra) {
        desbloquear(usuarioService.conferirSenhaMestra(usuarioId, senhaMestra), senhaMestra);
    }

    public void bloquear() {
        sessao.esquecer();
    }

    public boolean estaBloqueado() {
        return sessao.chave().isEmpty();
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
