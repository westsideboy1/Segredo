package br.edu.ifba.segredo.service;

import br.edu.ifba.segredo.entity.ItemCofre;
import br.edu.ifba.segredo.entity.Usuario;
import br.edu.ifba.segredo.exception.CofreBloqueadoException;
import br.edu.ifba.segredo.repository.ItemCofreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;

@Service
public class CofreService {

    private final CriptografiaService criptografia;
    private final SessaoDoCofre sessao;
    private final UsuarioService usuarioService;
    private final ItemCofreRepository itemRepository;

    public CofreService(CriptografiaService criptografia, SessaoDoCofre sessao, UsuarioService usuarioService,
                        ItemCofreRepository itemRepository) {
        this.criptografia = criptografia;
        this.sessao = sessao;
        this.usuarioService = usuarioService;
        this.itemRepository = itemRepository;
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

    @Transactional
    public void trocarSenhaMestra(Long usuarioId, String senhaAtual, String novaSenha) {
        Usuario usuario = usuarioService.conferirSenhaMestra(usuarioId, senhaAtual);
        SecretKey chaveAntiga = criptografia.derivarChave(senhaAtual, usuario.getSaltCofre());
        byte[] novoSalt = criptografia.gerarSalt();
        SecretKey chaveNova = criptografia.derivarChave(novaSenha, novoSalt);

        for (ItemCofre item : itemRepository.findByUsuarioIdOrderByTitulo(usuarioId)) {
            String segredo = criptografia.decifrar(item.getSegredoCifrado(), chaveAntiga);
            item.guardarSegredoCifrado(criptografia.cifrar(segredo, chaveNova));
        }
        usuarioService.redefinirSenha(usuario, novaSenha, novoSalt);
        sessao.guardar(chaveNova);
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
