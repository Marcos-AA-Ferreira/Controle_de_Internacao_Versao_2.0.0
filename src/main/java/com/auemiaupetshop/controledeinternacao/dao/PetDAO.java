package com.auemiaupetshop.controledeinternacao.dao;

import com.auemiaupetshop.controledeinternacao.models.Pet;
import com.auemiaupetshop.controledeinternacao.utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PetDAO {

    public PetDAO() {
        criarTabelaSeNaoExistir(); // CRIA A TABELA NA INICIALIZAÇÃO
    }

    private void criarTabelaSeNaoExistir() {
        // CRIA A TABELA DE PETS SE NÃO EXISTIR
        String sql = """
            CREATE TABLE IF NOT EXISTS pets (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT NOT NULL,
                especie TEXT NOT NULL,
                raca TEXT,
                data_nascimento TEXT,
                peso REAL,
                imagem_caminho TEXT,
                tutor_id INTEGER NOT NULL,
                FOREIGN KEY (tutor_id) REFERENCES tutores(id) ON DELETE CASCADE
            )
        """;
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Erro ao criar tabela de pets: " + e.getMessage());
        }
    }

    /** ================================================================
     *  INSERIR NOVO PET
     *  ================================================================ */
    public void inserir(Pet pet) {
        String sql = "INSERT INTO pets (nome, especie, raca, data_nascimento, peso, imagem_caminho, tutor_id) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // DADOS PRINCIPAIS
            ps.setString(1, pet.getNome());
            ps.setString(2, pet.getEspecie());
            ps.setString(3, pet.getRaca());
            ps.setString(4, pet.getDataNascimento() != null ? pet.getDataNascimento().toString() : null);
            ps.setDouble(5, pet.getPeso());

            // CAMINHO DA IMAGEM
            if (pet.getImagemCaminho() == null || pet.getImagemCaminho().isBlank()) {
                ps.setNull(6, Types.VARCHAR); // SALVA NULL SE NÃO TIVER IMAGEM
            } else {
                ps.setString(6, pet.getImagemCaminho());
            }

            ps.setInt(7, pet.getTutorId()); // VÍNCULO COM O TUTOR

            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Erro ao inserir pet: " + e.getMessage());
        }
    }

    /** ================================================================
     *  LISTAR TODOS OS PETS
     *  ================================================================ */
    public List<Pet> listarTodos() {
        List<Pet> lista = new ArrayList<>();
        String sql = """
        SELECT p.id, p.nome, p.especie, p.raca, p.data_nascimento, p.peso,
               p.imagem_caminho, p.tutor_id, t.nome AS tutor_nome
        FROM pets p
        JOIN tutores t ON p.tutor_id = t.id
        ORDER BY p.nome
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                // CONVERTE DATA
                LocalDate dataNascimento = rs.getString("data_nascimento") != null
                        ? LocalDate.parse(rs.getString("data_nascimento"))
                        : null;

                // TRATA CAMINHO DA IMAGEM
                String imagemCaminho = rs.getString("imagem_caminho");
                if (imagemCaminho != null && imagemCaminho.isBlank()) {
                    imagemCaminho = null;
                }

                // MONTA OBJETO PET
                Pet pet = new Pet(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("especie"),
                        rs.getString("raca"),
                        dataNascimento,
                        rs.getDouble("peso"),
                        rs.getInt("tutor_id"),
                        imagemCaminho
                );

                pet.setTutorNome(rs.getString("tutor_nome")); // DEFINE NOME DO TUTOR

                lista.add(pet);
            }

        } catch (SQLException e) {
            System.err.println("Erro ao listar pets: " + e.getMessage());
        }

        return lista;
    }

    /** ================================================================
     *  LISTAR PETS POR TUTOR
     *  ================================================================ */
    public List<Pet> listarPorTutor(int tutorId) {
        List<Pet> lista = new ArrayList<>();
        String sql = """
        SELECT p.id, p.nome, p.especie, p.raca, p.data_nascimento, p.peso,
               p.imagem_caminho, p.tutor_id, t.nome AS tutor_nome
        FROM pets p
        JOIN tutores t ON p.tutor_id = t.id
        WHERE t.id = ?
        ORDER BY p.nome
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, tutorId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                LocalDate dataNascimento = rs.getString("data_nascimento") != null
                        ? LocalDate.parse(rs.getString("data_nascimento"))
                        : null;

                String imagemCaminho = rs.getString("imagem_caminho");
                if (imagemCaminho != null && imagemCaminho.isBlank()) {
                    imagemCaminho = null;
                }

                Pet pet = new Pet(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("especie"),
                        rs.getString("raca"),
                        dataNascimento,
                        rs.getDouble("peso"),
                        rs.getInt("tutor_id"),
                        imagemCaminho
                );
                pet.setTutorNome(rs.getString("tutor_nome"));

                lista.add(pet);
            }

        } catch (SQLException e) {
            System.err.println("Erro ao listar pets por tutor: " + e.getMessage());
        }

        return lista;
    }

    /** ================================================================
     *  ATUALIZAR PET
     *  ================================================================ */
    public void atualizar(Pet pet) {
        String sql = """
            UPDATE pets
            SET nome=?, especie=?, raca=?, data_nascimento=?, peso=?, imagem_caminho=?, tutor_id=?
            WHERE id=?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pet.getNome());
            ps.setString(2, pet.getEspecie());
            ps.setString(3, pet.getRaca());
            ps.setString(4, pet.getDataNascimento() != null ? pet.getDataNascimento().toString() : null);
            ps.setDouble(5, pet.getPeso());

            if (pet.getImagemCaminho() == null || pet.getImagemCaminho().isBlank()) {
                ps.setNull(6, Types.VARCHAR); // SEM IMAGEM
            } else {
                ps.setString(6, pet.getImagemCaminho());
            }

            ps.setInt(7, pet.getTutorId());
            ps.setInt(8, pet.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Erro ao atualizar pet: " + e.getMessage());
        }
    }

    /** ================================================================
     *  OUTROS MÉTODOS: PESO, EXCLUSÃO, EXISTÊNCIA
     *  ================================================================ */

    public void atualizarPeso(int petId, double peso) {
        // ATUALIZA APENAS O PESO
        String sql = "UPDATE pets SET peso = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, peso);
            ps.setInt(2, petId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar peso do pet: " + e.getMessage());
        }
    }

    public void excluir(int id) {
        // REMOVE UM PET
        String sql = "DELETE FROM pets WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erro ao excluir pet: " + e.getMessage());
        }
    }

    public boolean petJaExiste(String nome, String especie, int tutorId) {
        // VERIFICA SE PET JA FOI CADASTRADO
        String sql = "SELECT id FROM pets WHERE nome = ? AND especie = ? AND tutor_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nome);
            ps.setString(2, especie);
            ps.setInt(3, tutorId);

            ResultSet rs = ps.executeQuery();
            return rs.next(); // RETORNA TRUE SE ENCONTRAR

        } catch (SQLException e) {
            System.err.println("Erro ao verificar pet existente: " + e.getMessage());
        }
        return false;
    }

    public int obterIdPorNome(String nome) {
        // BUSCA ID PELO NOME
        String sql = "SELECT id FROM pets WHERE nome = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nome);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("id");
            }

        } catch (SQLException e) {
            System.err.println("Erro ao obter ID do pet por nome: " + e.getMessage());
        }
        return -1;
    }
}