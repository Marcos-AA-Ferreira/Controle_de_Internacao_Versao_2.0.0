package com.auemiaupetshop.controledeinternacao.testes;

import com.auemiaupetshop.controledeinternacao.dao.InternacaoDAO;
import com.auemiaupetshop.controledeinternacao.dao.PetDAO;
import com.auemiaupetshop.controledeinternacao.dao.TutorDAO;
import com.auemiaupetshop.controledeinternacao.models.Internacao;
import com.auemiaupetshop.controledeinternacao.models.Pet;
import com.auemiaupetshop.controledeinternacao.models.Tutor;

import java.time.LocalDate;

public class TesteInternacaoCompleta {
    public static void main(String[] args) {
        TutorDAO tutorDAO = new TutorDAO();
        PetDAO petDAO = new PetDAO();
        InternacaoDAO internacaoDAO = new InternacaoDAO();

        // CADASTRA TUTOR ---------------------------------
        Tutor tutor = new Tutor();
        tutor.setNome("Marcos Teste");
        tutor.setTelefone("99999-0000");
        tutor.setEmail("teste@email.com");
        tutorDAO.inserir(tutor);

        int idTutor = tutorDAO.obterIdPorNome("Marcos Teste");

        // CADASTRA PET -----------------------------------
        Pet pet = new Pet();
        pet.setNome("Thor");
        pet.setEspecie("Cachorro");
        pet.setRaca("SRD");
        pet.setDataNascimento(LocalDate.of(2020, 3, 15));
        pet.setTutorId(idTutor);
        petDAO.inserir(pet);

        int idPet = petDAO.obterIdPorNome("Thor");

        // CADASTRA INTERNAÇÃO ----------------------------
        Internacao internacao = new Internacao();
        internacao.setPetId(idPet);
        internacao.setPetNome("Thor");
        internacao.setTutorNome("Marcos Teste");
        internacao.setDataEntrada(LocalDate.now());
        internacao.setPeso(14.2);
        internacao.setBaia(7);
        internacao.setMotivo("Observação pós-cirúrgica");
        internacao.setAtiva(true);

        internacaoDAO.inserir(internacao);

        // LISTA -------------------------------------------
        System.out.println("🐾 Internações ativas:");
        internacaoDAO.listarAtivas().forEach(i ->
                System.out.println("➡️ " + i.getPetNome() + " / Tutor: " + i.getTutorNome() +
                        " / Peso: " + i.getPeso() + " kg / Baia: " + i.getBaia())
        );
    }
}