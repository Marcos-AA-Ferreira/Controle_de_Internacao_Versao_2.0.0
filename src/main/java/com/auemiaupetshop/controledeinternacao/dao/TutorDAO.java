package com.auemiaupetshop.controledeinternacao.dao;

import com.auemiaupetshop.controledeinternacao.models.Tutor;
import com.auemiaupetshop.controledeinternacao.utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TutorDAO {

    public TutorDAO() {
        criarTabelaSeNaoExistir(); // CRIA A TABELA NA PRIMEIRA UTILIZAÇÃO
    }

    private void criarTabelaSeNaoExistir() {
        // SCRIPT PARA GERAR A TABELA DOS TUTORES
        String sql = """
            CREATE TABLE IF NOT EXISTS tutores (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT NOT NULL UNIQUE,
                telefone TEXT,
                email TEXT
            )
        """;
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql); // EXECUTA A CRIAÇÃO DA TABELA
        } catch (SQLException e) {
            System.err.println("Erro ao criar tabela de tutores: " + e.getMessage());
        }
    }

    public Tutor buscarPorId(int id) {
        // BUSCA UM TUTOR USANDO O ID
        String sql = "SELECT * FROM tutores WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // MONTA O OBJETO BASEADO NOS DADOS DO BANCO
                return new Tutor(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("telefone"),
                        rs.getString("email")
                );
            }

        } catch (SQLException e) {
            System.err.println("Erro ao buscar tutor por ID: " + e.getMessage());
        }
        return null;
    }

    public Tutor buscarPorNomeETelefone(String nome, String telefone) {
        // BUSCA PELO NOME E TELEFONE (EVITA DUPLICAÇÃO)
        String sql = "SELECT * FROM tutores WHERE nome = ? AND telefone = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nome);
            ps.setString(2, telefone);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Tutor(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("telefone"),
                        rs.getString("email")
                );
            }

        } catch (SQLException e) {
            System.err.println("Erro ao buscar tutor por nome e telefone: " + e.getMessage());
        }
        return null;
    }

    public int obterIdPorNome(String nome) {
        // RETORNA APENAS O ID DO TUTOR COM O NOME INFORMADO
        String sql = "SELECT id FROM tutores WHERE nome = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nome);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("id"); // ID ENCONTRADO
            }

        } catch (SQLException e) {
            System.err.println("Erro ao obter ID do tutor por nome: " + e.getMessage());
        }
        return -1; // ID NÃO LOCALIZADO
    }

    public void inserir(Tutor tutor) {
        // INSERT OR IGNORE EVITA DUPLICAÇÃO POR CAUSA DO UNIQUE(nome)
        String sql = "INSERT OR IGNORE INTO tutores (nome, telefone, email) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tutor.getNome());
            ps.setString(2, tutor.getTelefone());
            ps.setString(3, tutor.getEmail());
            ps.executeUpdate(); // EXECUTA O INSERT

        } catch (SQLException e) {
            System.err.println("Erro ao inserir tutor: " + e.getMessage());
        }
    }

    public void atualizar(Tutor tutor) {
        // ATUALIZA OS DADOS DO TUTOR EXISTENTE
        String sql = "UPDATE tutores SET nome = ?, telefone = ?, email = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tutor.getNome());
            ps.setString(2, tutor.getTelefone());
            ps.setString(3, tutor.getEmail());
            ps.setInt(4, tutor.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Erro ao atualizar tutor: " + e.getMessage());
        }
    }

    public List<Tutor> listarTodos() {
        // LISTA COMPLETA DOS TUTORES ORDENADOS PELO NOME
        List<Tutor> lista = new ArrayList<>();
        String sql = "SELECT * FROM tutores ORDER BY nome";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(new Tutor(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("telefone"),
                        rs.getString("email")
                ));
            }

        } catch (SQLException e) {
            System.err.println("Erro ao listar tutores: " + e.getMessage());
        }

        return lista;
    }

    public void excluir(int id) {
        // REMOVE UM TUTOR PELO ID
        String sql = "DELETE FROM tutores WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Erro ao excluir tutor: " + e.getMessage());
        }
    }
}