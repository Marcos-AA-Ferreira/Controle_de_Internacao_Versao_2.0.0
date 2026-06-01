package com.auemiaupetshop.controledeinternacao.testes;

import com.auemiaupetshop.controledeinternacao.dao.InternacaoDAO;
import com.auemiaupetshop.controledeinternacao.dao.PetDAO;
import com.auemiaupetshop.controledeinternacao.dao.TutorDAO;
import com.auemiaupetshop.controledeinternacao.models.Internacao;
import com.auemiaupetshop.controledeinternacao.models.Pet;
import com.auemiaupetshop.controledeinternacao.models.Tutor;

import java.time.LocalDate;

public class TesteInternacaoDAO {
    public static void main(String[] args) {
        TutorDAO tutorDAO = new TutorDAO();
        PetDAO petDAO = new PetDAO();
        InternacaoDAO internacaoDAO = new InternacaoDAO();

        // 1️⃣ Cadastra tutor
        Tutor tutor = new Tutor();
        tutor.setNome("Carlos Andrade");
        tutor.setTelefone("99999-1234");
        tutor.setEmail("carlos@email.com");
        tutorDAO.inserir(tutor);

        // 2️⃣ Obtém o ID do tutor
        int idTutor = tutorDAO.obterIdPorNome("Carlos Andrade");

        // 3️⃣ Cadastra pet (USANDO dataNascimento)
        Pet pet = new Pet();
        pet.setNome("Mimi");
        pet.setEspecie("Gato");
        pet.setRaca("Persa");
        pet.setDataNascimento(LocalDate.of(2022, 5, 10)); // substitui setIdade()
        pet.setTutorId(idTutor);
        petDAO.inserir(pet);

        // 4️⃣ Pega o ID do pet
        int idPet = petDAO.obterIdPorNome("Mimi");

        // 5️⃣ Cadastra internação vinculada ao pet
        Internacao internacao = new Internacao();
        internacao.setPetId(idPet);
        internacao.setDataEntrada(LocalDate.now());
        internacao.setDataSaida(null);
        internacao.setMotivo("Recuperação pós-cirúrgica");
        internacao.setObservacao("Sem complicações");
        internacao.setAtiva(true);

        internacaoDAO.inserir(internacao);

        // 6️⃣ Lista
        System.out.println("✅ Internação cadastrada com sucesso!");
        System.out.println("📋 Internações ativas: " + internacaoDAO.listarAtivas().size());
    }
}