package com.auemiaupetshop.controledeinternacao.models;

import java.time.LocalDate;
import java.time.Period;

public class Pet {
    // DADOS DO PET
    private int id;                        // IDENTIFICADOR
    private String nome;                   // NOME DO PET
    private String especie;                // ESPÉCIE
    private String raca;                   // RAÇA
    private LocalDate dataNascimento;      // DATA DE NASCIMENTO
    private double peso;                   // PESO ATUAL
    private int tutorId;                   // ID DO TUTOR
    private String tutorNome;              // NOME DO TUTOR (USO VISUAL)
    private String imagemCaminho;          // CAMINHO DA IMAGEM

    // CONSTRUTOR PADRÃO
    public Pet() {}

    // CONSTRUTOR COMPLETO (COM NOME DO TUTOR)
    public Pet(int id, String nome, String especie, String raca, LocalDate dataNascimento, double peso, String tutorNome, String imagemCaminho) {
        this.id = id;
        this.nome = nome;
        this.especie = especie;
        this.raca = raca;
        this.dataNascimento = dataNascimento;
        this.peso = peso;
        this.tutorNome = tutorNome;
        this.imagemCaminho = imagemCaminho;
    }

    // CONSTRUTOR ALTERNATIVO (COM ID DO TUTOR)
    public Pet(int id, String nome, String especie, String raca, LocalDate dataNascimento, double peso, int tutorId, String imagemCaminho) {
        this.id = id;
        this.nome = nome;
        this.especie = especie;
        this.raca = raca;
        this.dataNascimento = dataNascimento;
        this.peso = peso;
        this.tutorId = tutorId;
        this.imagemCaminho = imagemCaminho;
    }

    // GETTERS E SETTERS
    public int getId() { return id; }                              // RETORNA O ID
    public void setId(int id) { this.id = id; }                    // DEFINE O ID

    public String getNome() { return nome; }                       // RETORNA O NOME
    public void setNome(String nome) { this.nome = nome; }         // DEFINE O NOME

    public String getEspecie() { return especie; }                 // RETORNA A ESPÉCIE
    public void setEspecie(String especie) { this.especie = especie; } // DEFINE A ESPÉCIE

    public String getRaca() { return raca; }                       // RETORNA A RAÇA
    public void setRaca(String raca) { this.raca = raca; }         // DEFINE A RAÇA

    public LocalDate getDataNascimento() { return dataNascimento; }           // RETORNA A DATA
    public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; } // DEFINE A DATA

    public double getPeso() { return peso; }                       // RETORNA O PESO
    public void setPeso(double peso) { this.peso = peso; }        // DEFINE O PESO

    public int getTutorId() { return tutorId; }                    // RETORNA O ID DO TUTOR
    public void setTutorId(int tutorId) { this.tutorId = tutorId; } // DEFINE O ID DO TUTOR

    public String getTutorNome() { return tutorNome; }             // RETORNA O NOME DO TUTOR
    public void setTutorNome(String tutorNome) { this.tutorNome = tutorNome; } // DEFINE O NOME DO TUTOR

    public String getImagemCaminho() { return imagemCaminho; }     // RETORNA A IMAGEM
    public void setImagemCaminho(String imagemCaminho) { this.imagemCaminho = imagemCaminho; } // DEFINE A IMAGEM

    // CÁLCULO DA IDADE
    public int getIdade() {
        if (dataNascimento == null) return 0;  // SEM DATA -> IDADE 0
        return Period.between(dataNascimento, LocalDate.now()).getYears(); // CALCULA A IDADE
    }
}