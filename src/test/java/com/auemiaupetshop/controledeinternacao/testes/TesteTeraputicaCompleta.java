package com.auemiaupetshop.controledeinternacao.testes;

import com.auemiaupetshop.controledeinternacao.dao.TerapeuticaDAO;
import com.auemiaupetshop.controledeinternacao.models.Medicamento;
import com.auemiaupetshop.controledeinternacao.models.Terapeutica;

import java.util.List;

public class TesteTeraputicaCompleta {
    public static void main(String[] args) {

        TerapeuticaDAO dao = new TerapeuticaDAO();

        Medicamento m1 = new Medicamento("Amoxicilina",
                Medicamento.Frequencia.TID, "08:00",
                Medicamento.Modo.IM, 4.0);

        Medicamento m2 = new Medicamento("Dipirona",
                Medicamento.Frequencia.BID, "07:30",
                Medicamento.Modo.IV, 2.5);

        Terapeutica t = new Terapeutica();
        t.setDescricao("Pós-cirúrgico padrão");
        t.setObservacao("Aplicar conforme horários.");
        t.setMedicamentos(List.of(m1, m2));

        dao.inserir(t);

        System.out.println("🔥 Terapêutica inserida!");
        dao.listarTodas().forEach(tt -> {
            System.out.println("📌 " + tt.getDescricao());
            System.out.println("Obs: " + tt.getObservacao());

            for (Medicamento med : tt.getMedicamentos()) {
                System.out.println("   🧪 " + med.getNome());
                System.out.println("      Modo: " + med.getModo());
                System.out.println("      Freq: " + med.getFrequencia());
                System.out.println("      Horários: " + med.horariosFormatados());
            }
        });
    }
}