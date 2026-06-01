package com.auemiaupetshop.controledeinternacao.models;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Medicamento {
    // TIPOS DE FREQUÊNCIA
    public enum Frequencia { SID, BID, TID, QID }

    // MODOS DE APLICAÇÃO
    public enum Modo { SC, IM, IV }

    // DADOS DO MEDICAMENTO
    private String nome;                 // NOME DO MEDICAMENTO
    private Frequencia frequencia;       // FREQUÊNCIA (SID/BID/TID/QID)
    private String horarioInicial;       // HORÁRIO INICIAL "HH:mm"
    private Modo modo;                   // VIA DE ADMINISTRAÇÃO
    private double dosagemMlPorKg;       // DOSAGEM (ML/KG)

    // CONSTRUTOR PADRÃO
    public Medicamento() {}

    // CONSTRUTOR COMPLETO
    public Medicamento(String nome, Frequencia frequencia, String horarioInicial, Modo modo, double dosagemMlPorKg) {
        this.nome = nome;
        this.frequencia = frequencia;
        this.horarioInicial = horarioInicial;
        this.modo = modo;
        this.dosagemMlPorKg = dosagemMlPorKg;
    }

    // GETTERS / SETTERS
    public String getNome() { return nome; }                        // RETORNA O NOME
    public void setNome(String nome) { this.nome = nome; }          // DEFINE O NOME

    public Frequencia getFrequencia() { return frequencia; }        // RETORNA A FREQUÊNCIA
    public void setFrequencia(Frequencia frequencia) { this.frequencia = frequencia; } // DEFINE A FREQUÊNCIA

    public String getHorarioInicial() { return horarioInicial; }    // RETORNA O HORÁRIO INICIAL
    public void setHorarioInicial(String horarioInicial) { this.horarioInicial = horarioInicial; } // DEFINE O HORÁRIO

    public Modo getModo() { return modo; }                          // RETORNA O MODO DE APLICAÇÃO
    public void setModo(Modo modo) { this.modo = modo; }            // DEFINE O MODO

    public double getDosagemMlPorKg() { return dosagemMlPorKg; }    // RETORNA A DOSAGEM
    public void setDosagemMlPorKg(double dosagemMlPorKg) { this.dosagemMlPorKg = dosagemMlPorKg; } // DEFINE A DOSAGEM

    // CALCULA OS HORÁRIOS DA FREQUÊNCIA
    public List<LocalTime> calcularHorarios() {
        List<LocalTime> horarios = new ArrayList<>();

        if (frequencia == null || horarioInicial == null || horarioInicial.isBlank()) {
            return horarios; // SEM DADOS -> LISTA VAZIA
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");

        LocalTime inicio;
        try {
            inicio = LocalTime.parse(horarioInicial, fmt); // PARSE DO HORÁRIO
        } catch (Exception e) {
            return horarios; // HORÁRIO INVÁLIDO
        }

        int doses;
        int intervaloHoras;

        // DEFINIÇÃO DA FREQUÊNCIA
        switch (frequencia) {
            case SID -> { doses = 1; intervaloHoras = 24; }
            case BID -> { doses = 2; intervaloHoras = 12; }
            case TID -> { doses = 3; intervaloHoras = 8; }
            case QID -> { doses = 4; intervaloHoras = 6; }
            default -> { doses = 1; intervaloHoras = 24; }
        }

        // GERA OS HORÁRIOS
        LocalTime t = inicio;
        for (int i = 0; i < doses; i++) {
            horarios.add(t);
            t = t.plusHours(intervaloHoras);
        }

        return horarios;
    }

    // FORMATAÇÃO DO TEXTO DE HORÁRIOS
    public String horariosFormatados() {
        if (frequencia == null) return ""; // SEM FREQUÊNCIA

        List<LocalTime> hs = calcularHorarios();
        if (hs.isEmpty()) return frequencia.name() + " - (horário inválido)";

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");

        StringBuilder sb = new StringBuilder();
        sb.append(frequencia.name()).append(" - ");

        for (int i = 0; i < hs.size(); i++) {
            sb.append(hs.get(i).format(fmt));
            if (i < hs.size() - 1) sb.append(", ");
        }

        return sb.toString();
    }
}