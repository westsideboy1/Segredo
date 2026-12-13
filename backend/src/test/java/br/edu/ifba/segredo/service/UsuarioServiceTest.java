package br.edu.ifba.segredo.service;

import br.edu.ifba.segredo.dto.CadastroRequest;
import br.edu.ifba.segredo.dto.LoginRequest;
import br.edu.ifba.segredo.entity.Usuario;
import br.edu.ifba.segredo.exception.CredenciaisInvalidasException;
import br.edu.ifba.segredo.exception.EmailJaCadastradoException;
import br.edu.ifba.segredo.repository.CategoriaRepository;
import br.edu.ifba.segredo.repository.ItemCofreRepository;
import br.edu.ifba.segredo.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UsuarioServiceTest {

    private final UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
    private final BCryptPasswordEncoder codificador = new BCryptPasswordEncoder();
    private UsuarioService usuarioService;

    @BeforeEach
    void preparar() {
        usuarioService = new UsuarioService(usuarioRepository, codificador, new CriptografiaService(),
                mock(ItemCofreRepository.class), mock(CategoriaRepository.class));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(chamada -> chamada.getArgument(0));
    }

    @Test
    void cadastroGuardaHashENaoASenha() {
        Usuario usuario = usuarioService.cadastrar(new CadastroRequest("Ana", " Ana@Teste.com ", "senha-ficticia-123"));

        assertThat(usuario.getEmail()).isEqualTo("ana@teste.com");
        assertThat(usuario.getSenhaHash()).isNotEqualTo("senha-ficticia-123").startsWith("$2a$");
        assertThat(codificador.matches("senha-ficticia-123", usuario.getSenhaHash())).isTrue();
        assertThat(usuario.getSaltCofre()).hasSize(16);
    }

    @Test
    void naoPermiteEmailRepetido() {
        when(usuarioRepository.existsByEmail("ana@teste.com")).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.cadastrar(new CadastroRequest("Ana", "ana@teste.com", "senha-ficticia-123")))
                .isInstanceOf(EmailJaCadastradoException.class);
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void recusaSenhaErrada() {
        Usuario ana = new Usuario("Ana", "ana@teste.com", codificador.encode("senha-ficticia-123"), new byte[16]);
        when(usuarioRepository.findByEmail("ana@teste.com")).thenReturn(Optional.of(ana));

        assertThatThrownBy(() -> usuarioService.autenticar(new LoginRequest("ana@teste.com", "outra-senha")))
                .isInstanceOf(CredenciaisInvalidasException.class);
    }

    @Test
    void emailInexistenteDaAMesmaMensagemQueSenhaErrada() {
        when(usuarioRepository.findByEmail(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> usuarioService.autenticar(new LoginRequest("ninguem@teste.com", "qualquer")))
                .isInstanceOf(CredenciaisInvalidasException.class)
                .hasMessage("E-mail ou senha incorretos.");
    }
}
