package br.edu.ifba.segredo.service;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import javax.crypto.SecretKey;
import java.util.Optional;

@Component
@SessionScope
public class SessaoDoCofre {

    private SecretKey chave;

    void guardar(SecretKey chave) {
        this.chave = chave;
    }

    void esquecer() {
        this.chave = null;
    }

    Optional<SecretKey> chave() {
        return Optional.ofNullable(chave);
    }
}
