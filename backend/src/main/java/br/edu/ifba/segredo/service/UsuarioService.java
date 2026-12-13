package br.edu.ifba.segredo.service;

import br.edu.ifba.segredo.dto.CadastroRequest;
import br.edu.ifba.segredo.dto.LoginRequest;
import br.edu.ifba.segredo.entity.Usuario;
import br.edu.ifba.segredo.exception.CredenciaisInvalidasException;
import br.edu.ifba.segredo.exception.EmailJaCadastradoException;
import br.edu.ifba.segredo.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder codificadorDeSenha;
    private final CriptografiaService criptografia;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder codificadorDeSenha,
                          CriptografiaService criptografia) {
        this.usuarioRepository = usuarioRepository;
        this.codificadorDeSenha = codificadorDeSenha;
        this.criptografia = criptografia;
    }

    public Usuario cadastrar(CadastroRequest dados) {
        String email = dados.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            throw new EmailJaCadastradoException();
        }
        String senhaHash = codificadorDeSenha.encode(dados.senha());
        return usuarioRepository.save(new Usuario(dados.nome().trim(), email, senhaHash, criptografia.gerarSalt()));
    }

    public Usuario autenticar(LoginRequest dados) {
        Usuario usuario = usuarioRepository.findByEmail(dados.email().trim().toLowerCase())
                .orElseThrow(CredenciaisInvalidasException::new);
        if (!codificadorDeSenha.matches(dados.senha(), usuario.getSenhaHash())) {
            throw new CredenciaisInvalidasException();
        }
        return usuario;
    }

    public Usuario conferirSenhaMestra(Long usuarioId, String senha) {
        Usuario usuario = buscar(usuarioId);
        if (!codificadorDeSenha.matches(senha, usuario.getSenhaHash())) {
            throw new CredenciaisInvalidasException("Senha mestra incorreta.");
        }
        return usuario;
    }

    public Usuario buscar(Long id) {
        return usuarioRepository.findById(id).orElseThrow(CredenciaisInvalidasException::new);
    }
}
