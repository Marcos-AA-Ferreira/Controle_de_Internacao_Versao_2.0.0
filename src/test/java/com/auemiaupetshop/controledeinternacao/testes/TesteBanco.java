package com.auemiaupetshop.controledeinternacao.testes;

import com.auemiaupetshop.controledeinternacao.dao.InternacaoDAO;
import com.auemiaupetshop.controledeinternacao.dao.PetDAO;
import com.auemiaupetshop.controledeinternacao.dao.TutorDAO;
import com.auemiaupetshop.controledeinternacao.models.Internacao;
import com.auemiaupetshop.controledeinternacao.models.Pet;
import com.auemiaupetshop.controledeinternacao.models.Tutor;

import java.time.LocalDate;

public class TesteBanco {

    public static void main(String[] args) {

        TutorDAO tutorDAO = new TutorDAO();
        PetDAO petDAO = new PetDAO();
        InternacaoDAO internacaoDAO = new InternacaoDAO();

        // 1️⃣ Cadastrar tutor
        Tutor tutor = new Tutor();
        tutor.setNome("João Silva");
        tutor.setTelefone("99999-2222");
        tutor.setEmail("joao@email.com");
        tutorDAO.inserir(tutor);

        int idTutor = tutorDAO.obterIdPorNome("João Silva");

        // 2️⃣ Cadastrar pet
        Pet pet = new Pet();
        pet.setNome("Rex");
        pet.setEspecie("Cachorro");
        pet.setRaca("Vira-lata");
        pet.setDataNascimento(LocalDate.of(2020, 5, 1)); // 🔥 atualizado
        pet.setTutorId(idTutor);
        petDAO.inserir(pet);

        int idPet = petDAO.obterIdPorNome("Rex");

        // 3️⃣ Cadastrar internação
        Internacao internacao = new Internacao();
        internacao.setPetId(idPet);
        internacao.setPetNome("Rex");
        internacao.setTutorNome("João Silva");
        internacao.setDataEntrada(LocalDate.now());
        internacao.setMotivo("Tratamento de pele");
        internacao.setObservacao("Sem observações adicionais");
        internacao.setAtiva(true);

        // Novos campos
        internacao.setBaia(3);
        internacao.setPeso(12.5);
        internacao.setTerapeuticaId(null);

        internacaoDAO.inserir(internacao);

        System.out.println("✅ Internação inserida com sucesso!");

        internacaoDAO.listarAtivas().forEach(i ->
                System.out.println("🐾 Pet: " + i.getPetNome() +
                        " | Tutor: " + i.getTutorNome() +
                        " | Baia: " + i.getBaia() +
                        " | Peso: " + i.getPeso() +
                        " | Status: " + i.getStatus())
        );

        System.out.println("📋 Total de internações ativas: " + internacaoDAO.listarAtivas().size());
    }
}