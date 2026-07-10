package org.example.model;

/**
 * Representa um usuario cadastrado na simulacao de acesso da academia.
 */
public class Usuario {
    private String id;
    private String nome;
    private boolean autorizado;

    /**
     * Construtor padrao usado por bibliotecas de serializacao.
     */
    public Usuario() {
    }

    /**
     * Cria um usuario com identificador, nome e situacao de autorizacao.
     *
     * @param id identificador unico do usuario
     * @param nome nome exibido no console e nos relatorios
     * @param autorizado indica se o usuario pode acessar o ambiente
     */
    public Usuario(String id, String nome, boolean autorizado) {
        this.id = id;
        this.nome = nome;
        this.autorizado = autorizado;
    }

    /**
     * Retorna o identificador do usuario.
     *
     * @return identificador unico do usuario
     */
    public String getId() {
        return id;
    }

    /**
     * Retorna o nome do usuario.
     *
     * @return nome do usuario
     */
    public String getNome() {
        return nome;
    }

    /**
     * Verifica se o usuario pode acessar o ambiente.
     *
     * @return {@code true} quando o usuario possui acesso autorizado
     */
    public boolean isAutorizado() {
        return autorizado;
    }
}
