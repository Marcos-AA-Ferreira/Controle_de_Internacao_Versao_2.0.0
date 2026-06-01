package com.auemiaupetshop.controledeinternacao.models;

import java.util.List;

public class Terapeutica {
    // DADOS DA TERAPÊUTICA
    private int id;                           // IDENTIFICADOR
    private String descricao;                 // NOME / IDENTIFICAÇÃO
    private List<Medicamento> medicamentos;   // LISTA DE MEDICAMENTOS
    private String observacao;                // OBSERVAÇÕES GERAIS

    // CONSTRUTOR PADRÃO
    public Terapeutica() {}

    // CONSTRUTOR COMPLETO
    public Terapeutica(int id, String descricao, List<Medicamento> medicamentos, String observacao) {
        this.id = id;
        this.descricao = descricao;
        this.medicamentos = medicamentos;
        this.observacao = observacao;
    }

    // GETTERS E SETTERS
    public int getId() { return id; }                         // RETORNA O ID
    public void setId(int id) { this.id = id; }               // DEFINE O ID

    public String getDescricao() { return descricao; }        // RETORNA A DESCRIÇÃO
    public void setDescricao(String descricao) { this.descricao = descricao; }  // DEFINE A DESCRIÇÃO

    public List<Medicamento> getMedicamentos() { return medicamentos; }         // RETORNA A LISTA DE MEDICAMENTOS
    public void setMedicamentos(List<Medicamento> medicamentos) { this.medicamentos = medicamentos; } // DEFINE A LISTA

    public String getObservacao() { return observacao; }      // RETORNA A OBSERVAÇÃO
    public void setObservacao(String observacao) { this.observacao = observacao; } // DEFINE A OBSERVAÇÃO
}