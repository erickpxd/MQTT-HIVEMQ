package org.example.model;

public class Usuario {
    private String id;
    private String nome;
    private boolean autorizado;

    public Usuario() {
    }

    public Usuario(String id, String nome, boolean autorizado) {
        this.id = id;
        this.nome = nome;
        this.autorizado = autorizado;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public boolean isAutorizado() {
        return autorizado;
    }
}
