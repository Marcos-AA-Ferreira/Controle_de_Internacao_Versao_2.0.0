package com.auemiaupetshop.controledeinternacao.dao;

import com.auemiaupetshop.controledeinternacao.models.Terapeutica;
import com.auemiaupetshop.controledeinternacao.models.Medicamento;
import com.auemiaupetshop.controledeinternacao.utils.DatabaseConnection;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TerapeuticaDAO {

    // OBJETO PARA CONVERTER LISTA <Medicamento> EM JSON
    private final ObjectMapper mapper = new ObjectMapper();

    // CONSTRUTOR → CRIA A TABELA CASO NÃO EXISTA
    public TerapeuticaDAO() {
        criarTabelaSeNaoExistir();
    }

    // CRIA A TABELA TERAPEUTICAS
    private void criarTabelaSeNaoExistir() {
        String sql = """
            CREATE TABLE IF NOT EXISTS terapeuticas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                descricao TEXT NOT NULL,
                medicamentos TEXT, -- JSON
                observacao TEXT
            )
        """;
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Erro ao criar tabela de terapeuticas: " + e.getMessage());
        }
    }

    // INSERE UMA NOVA TERAPÊUTICA
    public void inserir(Terapeutica t) {
        String sql = "INSERT INTO terapeuticas (descricao, medicamentos, observacao) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, t.getDescricao());

            // CONVERTE LISTA DE MEDICAMENTOS PARA JSON
            String medsJson = t.getMedicamentos() != null
                    ? mapper.writeValueAsString(t.getMedicamentos())
                    : null;

            ps.setString(2, medsJson);
            ps.setString(3, t.getObservacao());
            ps.executeUpdate();

        } catch (Exception e) {
            System.err.println("Erro ao inserir terapêutica: " + e.getMessage());
        }
    }

    // BUSCA DESCRIÇÃO DA TERAPÊUTICA PELO ID
    public String buscarNomePorId(int id) {
        String sql = "SELECT descricao FROM terapeuticas WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            return rs.next() ? rs.getString("descricao") : null;

        } catch (SQLException e) {
            System.err.println("Erro buscar terapêutica: " + e.getMessage());
            return null;
        }
    }

    // LISTA TODAS AS TERAPÊUTICAS
    public List<Terapeutica> listarTodas() {
        List<Terapeutica> lista = new ArrayList<>();
        String sql = "SELECT * FROM terapeuticas ORDER BY id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Terapeutica t = new Terapeutica();

                t.setId(rs.getInt("id"));
                t.setDescricao(rs.getString("descricao"));
                t.setObservacao(rs.getString("observacao"));

                // DESERIALIZA JSON → LIST<Medicamento>
                String medsJson = rs.getString("medicamentos");
                if (medsJson != null && !medsJson.isBlank()) {
                    List<Medicamento> meds = mapper.readValue(
                            medsJson,
                            new TypeReference<List<Medicamento>>() {}
                    );
                    t.setMedicamentos(meds);
                }

                lista.add(t);
            }

        } catch (Exception e) {
            System.err.println("Erro ao listar terapeuticas: " + e.getMessage());
            e.printStackTrace(System.err);
        }
        return lista;
    }

    // ATUALIZA UMA TERAPÊUTICA
    public void atualizar(Terapeutica t) {
        String sql = "UPDATE terapeuticas SET descricao = ?, medicamentos = ?, observacao = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, t.getDescricao());

            // SERIALIZA LISTA PARA JSON
            String medsJson = t.getMedicamentos() != null
                    ? mapper.writeValueAsString(t.getMedicamentos())
                    : null;

            ps.setString(2, medsJson);
            ps.setString(3, t.getObservacao());
            ps.setInt(4, t.getId());

            ps.executeUpdate();

        } catch (Exception e) {
            System.err.println("Erro ao atualizar terapêutica: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // EXCLUI UMA TERAPÊUTICA PELO ID
    public void excluir(int id) {
        String sql = "DELETE FROM terapeuticas WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Erro ao excluir terapêutica: " + e.getMessage());
            e.printStackTrace();
        }
    }
}