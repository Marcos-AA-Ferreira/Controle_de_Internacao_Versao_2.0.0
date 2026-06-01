package com.auemiaupetshop.controledeinternacao.models;

public class Tutor {
    // DADOS DO TUTOR
    private int id;                 // IDENTIFICADOR
    private String nome;            // NOME DO TUTOR
    private String telefone;        // TELEFONE DE CONTATO
    private String email;           // EMAIL PARA CONTATO

    // CONSTRUTOR PADRÃO
    public Tutor() {}

    // CONSTRUTOR COMPLETO
    public Tutor(int id, String nome, String telefone, String email) {
        this.id = id;
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
    }

    // GETTERS E SETTERS
    public int getId() { return id; }            // RETORNA O ID
    public void setId(int id) { this.id = id; }  // DEFINE O ID

    public String getNome() { return nome; }            // RETORNA O NOME
    public void setNome(String nome) { this.nome = nome; }  // DEFINE O NOME

    public String getTelefone() { return telefone; }            // RETORNA O TELEFONE
    public void setTelefone(String telefone) { this.telefone = telefone; }  // DEFINE O TELEFONE

    public String getEmail() { return email; }            // RETORNA O EMAIL
    public void setEmail(String email) { this.email = email; }  // DEFINE O EMAIL
}