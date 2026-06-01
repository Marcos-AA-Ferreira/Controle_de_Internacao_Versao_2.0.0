package com.auemiaupetshop.controledeinternacao.testes;

import com.auemiaupetshop.controledeinternacao.dao.PetDAO;
import com.auemiaupetshop.controledeinternacao.dao.TutorDAO;
import com.auemiaupetshop.controledeinternacao.models.Pet;
import com.auemiaupetshop.controledeinternacao.models.Tutor;

import java.time.LocalDate;

public class TesteTutores {
    public static void main(String[] args) {
        TutorDAO tutorDAO = new TutorDAO();
        PetDAO petDAO = new PetDAO();

        // Cadastra novo tutor
        Tutor tutor = new Tutor();
        tutor.setNome("Ana Silva");
        tutor.setTelefone("9999-9999");
        tutor.setEmail("ana@email.com");
        tutorDAO.inserir(tutor);

        // Obtém ID do tutor
        int idTutor = tutorDAO.obterIdPorNome("Ana Silva");

        // Cadastra pet vinculado ao tutor (AGORA COM dataNascimento)
        Pet pet = new Pet();
        pet.setNome("Rex");
        pet.setEspecie("Cachorro");
        pet.setRaca("Labrador");
        pet.setDataNascimento(LocalDate.of(2020, 3, 15));  // Substitui idade
        pet.setTutorId(idTutor);

        petDAO.inserir(pet);

        System.out.println("✅ Tutor e pet cadastrados com sucesso!");
        System.out.println("📋 Total de pets cadastrados: " + petDAO.listarTodos().size());
    }
}