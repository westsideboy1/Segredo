package br.edu.ifba.segredo.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CREDENCIAL")
public class Credencial extends ItemCofre {

    private String url;

    private String login;

    protected Credencial() {
    }

    public Credencial(Usuario usuario, String titulo, Categoria categoria, String url, String login) {
        super(usuario, titulo, categoria);
        this.url = url;
        this.login = login;
    }

    @Override
    protected void validarCamposEspecificos() {
        exigirPreenchido(url, "URL");
        exigirPreenchido(login, "login");
    }

    @Override
    public String resumo() {
        return login + " em " + url;
    }

    public void alterarAcesso(String novaUrl, String novoLogin) {
        this.url = novaUrl;
        this.login = novoLogin;
    }

    public String getUrl() {
        return url;
    }

    public String getLogin() {
        return login;
    }
}
