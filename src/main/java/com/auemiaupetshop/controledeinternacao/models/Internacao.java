package com.auemiaupetshop.controledeinternacao.models;

import java.time.LocalDate;

public class Internacao {

    // IDENTIFICAÇÃO DA INTERNAÇÃO
    private int id;               // ID DA INTERNAÇÃO
    private int petId;            // ID DO PET
    private String petNome;       // NOME DO PET
    private String tutorNome;     // NOME DO TUTOR

    // DATAS DA INTERNAÇÃO
    private LocalDate dataEntrada; // DATA DE ENTRADA
    private LocalDate dataSaida;   // DATA DE SAÍDA

    // INFORMAÇÕES GERAIS
    private String motivo;        // MOTIVO DA INTERNAÇÃO
    private String observacao;    // OBSERVAÇÃO GERAL
    private boolean ativa;        // STATUS ATIVO/FINALIZADO

    // CAMPOS ADICIONAIS
    private Integer baia;          // NÚMERO DA BAIA
    private Double peso;           // PESO NA ENTRADA
    private Integer terapeuticaId; // ID DA TERAPÊUTICA

    // CONSTRUTOR PADRÃO
    public Internacao() {}

    // CONSTRUTOR COMPLETO
    public Internacao(int id, int petId, String petNome, String tutorNome,
                      LocalDate dataEntrada, LocalDate dataSaida,
                      String motivo, String observacao, boolean ativa,
                      Integer baia, Double peso, Integer terapeuticaId) {
        this.id = id;
        this.petId = petId;
        this.petNome = petNome;
        this.tutorNome = tutorNome;
        this.dataEntrada = dataEntrada;
        this.dataSaida = dataSaida;
        this.motivo = motivo;
        this.observacao = observacao;
        this.ativa = ativa;
        this.baia = baia;
        this.peso = peso;
        this.terapeuticaId = terapeuticaId;
    }

    // GETTERS / SETTERS
    public int getId() { return id; }                    // RETORNA ID
    public void setId(int id) { this.id = id; }          // DEFINE ID

    public int getPetId() { return petId; }              // RETORNA ID DO PET
    public void setPetId(int petId) { this.petId = petId; }

    public String getPetNome() { return petNome; }       // RETORNA NOME DO PET
    public void setPetNome(String petNome) { this.petNome = petNome; }

    public String getTutorNome() { return tutorNome; }   // RETORNA NOME DO TUTOR
    public void setTutorNome(String tutorNome) { this.tutorNome = tutorNome; }

    public LocalDate getDataEntrada() { return dataEntrada; } // DATA DE ENTRADA
    public void setDataEntrada(LocalDate dataEntrada) { this.dataEntrada = dataEntrada; }

    public LocalDate getDataSaida() { return dataSaida; }     // DATA DE SAÍDA
    public void setDataSaida(LocalDate dataSaida) { this.dataSaida = dataSaida; }

    public String getMotivo() { return motivo; }         // MOTIVO
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getObservacao() { return observacao; } // OBSERVAÇÃO
    public void setObservacao(String observacao) { this.observacao = observacao; }

    public boolean isAtiva() { return ativa; }           // STATUS
    public void setAtiva(boolean ativa) { this.ativa = ativa; }

    // TEXTO DO STATUS
    public String getStatus() {
        return ativa ? "Ativa" : "Finalizada";
    }

    public Integer getBaia() { return baia; }            // BAIA
    public void setBaia(Integer baia) { this.baia = baia; }

    public Double getPeso() { return peso; }             // PESO
    public void setPeso(Double peso) { this.peso = peso; }

    public Integer getTerapeuticaId() { return terapeuticaId; } // ID TERAPÊUTICA
    public void setTerapeuticaId(Integer terapeuticaId) { this.terapeuticaId = terapeuticaId; }
}