package com.auemiaupetshop.controledeinternacao.dao;

import com.auemiaupetshop.controledeinternacao.models.Internacao;
import com.auemiaupetshop.controledeinternacao.utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InternacaoDAO {

    public InternacaoDAO() {
        // inicializa dependências e garante criação das tabelas
        new TutorDAO();
        new PetDAO();
        criarTabelaSeNaoExistir();
    }

    // cria tabela de internações caso não exista
    private void criarTabelaSeNaoExistir() {
        String sql = """
            CREATE TABLE IF NOT EXISTS internacoes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                pet_id INTEGER NOT NULL,
                data_entrada TEXT NOT NULL,
                data_saida TEXT,
                motivo TEXT NOT NULL,
                observacao TEXT,
                ativa INTEGER NOT NULL DEFAULT 1,
                baia INTEGER,
                peso REAL,
                terapeutica_id INTEGER,
                FOREIGN KEY (pet_id) REFERENCES pets(id) ON DELETE CASCADE
            )
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(sql);

        } catch (SQLException e) {
            System.err.println("Erro ao criar tabela de internações: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ============================================================
    // INSERT
    // ============================================================

    // insere nova internação
    public void inserir(Internacao i) {
        String sql = "INSERT INTO internacoes (pet_id, data_entrada, data_saida, motivo, observacao, ativa, baia, peso, terapeutica_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, i.getPetId());
            ps.setString(2, i.getDataEntrada().toString());
            ps.setString(3, i.getDataSaida() != null ? i.getDataSaida().toString() : null);
            ps.setString(4, i.getMotivo());
            ps.setString(5, i.getObservacao());
            ps.setInt(6, i.isAtiva() ? 1 : 0);

            if (i.getBaia() != null) ps.setInt(7, i.getBaia());
            else ps.setNull(7, Types.INTEGER);

            if (i.getPeso() != null) ps.setDouble(8, i.getPeso());
            else ps.setNull(8, Types.REAL);

            if (i.getTerapeuticaId() != null) ps.setInt(9, i.getTerapeuticaId());
            else ps.setNull(9, Types.INTEGER);

            ps.executeUpdate();

            // atualiza peso do pet se informado
            if (i.getPeso() != null) {
                new PetDAO().atualizarPeso(i.getPetId(), i.getPeso());
            }

        } catch (SQLException e) {
            System.err.println("Erro ao inserir internação: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ============================================================
    // UPDATE
    // ============================================================

    // atualiza internação existente
    public void atualizar(Internacao i) {
        String sql = """
            UPDATE internacoes 
               SET pet_id = ?, 
                   data_entrada = ?, 
                   data_saida = ?, 
                   motivo = ?, 
                   observacao = ?, 
                   ativa = ?, 
                   baia = ?, 
                   peso = ?, 
                   terapeutica_id = ?
             WHERE id = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, i.getPetId());
            ps.setString(2, i.getDataEntrada() != null ? i.getDataEntrada().toString() : null);
            ps.setString(3, i.getDataSaida() != null ? i.getDataSaida().toString() : null);
            ps.setString(4, i.getMotivo());
            ps.setString(5, i.getObservacao());
            ps.setInt(6, i.isAtiva() ? 1 : 0);

            if (i.getBaia() != null) ps.setInt(7, i.getBaia());
            else ps.setNull(7, Types.INTEGER);

            if (i.getPeso() != null) ps.setDouble(8, i.getPeso());
            else ps.setNull(8, Types.REAL);

            if (i.getTerapeuticaId() != null) ps.setInt(9, i.getTerapeuticaId());
            else ps.setNull(9, Types.INTEGER);

            ps.setInt(10, i.getId());

            ps.executeUpdate();

            // atualiza peso do pet se informado
            if (i.getPeso() != null) {
                new PetDAO().atualizarPeso(i.getPetId(), i.getPeso());
            }

        } catch (SQLException e) {
            System.err.println("Erro ao atualizar internação: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ============================================================
    // DELETE
    // ============================================================

    // exclui internação pelo ID
    public void excluir(int id) {
        String sql = "DELETE FROM internacoes WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Erro ao excluir internação: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ============================================================
    // LISTAR ATIVAS
    // ============================================================

    // retorna lista das internações ativas
    public List<Internacao> listarAtivas() {
        List<Internacao> lista = new ArrayList<>();

        String sql = """
            SELECT i.*, p.nome AS pet_nome, t.nome AS tutor_nome
              FROM internacoes i
              JOIN pets p ON i.pet_id = p.id
              JOIN tutores t ON p.tutor_id = t.id
             WHERE i.ativa = 1
             ORDER BY i.data_entrada DESC
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Internacao i = new Internacao(
                        rs.getInt("id"),
                        rs.getInt("pet_id"),
                        rs.getString("pet_nome"),
                        rs.getString("tutor_nome"),
                        LocalDate.parse(rs.getString("data_entrada")),
                        rs.getString("data_saida") != null ? LocalDate.parse(rs.getString("data_saida")) : null,
                        rs.getString("motivo"),
                        rs.getString("observacao"),
                        rs.getInt("ativa") == 1,
                        rs.getObject("baia") != null ? rs.getInt("baia") : null,
                        rs.getObject("peso") != null ? rs.getDouble("peso") : null,
                        rs.getObject("terapeutica_id") != null ? rs.getInt("terapeutica_id") : null
                );
                lista.add(i);
            }

        } catch (SQLException e) {
            System.err.println("Erro ao listar internas: " + e.getMessage());
            e.printStackTrace();
        }

        return lista;
    }

    // ============================================================
    // LISTAR TODAS
    // ============================================================

    // retorna lista de todas as internações
    public List<Internacao> listarTodas() {
        List<Internacao> lista = new ArrayList<>();

        String sql = """
            SELECT i.*, p.nome AS pet_nome, t.nome AS tutor_nome
              FROM internacoes i
              JOIN pets p ON i.pet_id = p.id
              JOIN tutores t ON p.tutor_id = t.id
             ORDER BY i.data_entrada DESC
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Internacao i = new Internacao(
                        rs.getInt("id"),
                        rs.getInt("pet_id"),
                        rs.getString("pet_nome"),
                        rs.getString("tutor_nome"),
                        LocalDate.parse(rs.getString("data_entrada")),
                        rs.getString("data_saida") != null ? LocalDate.parse(rs.getString("data_saida")) : null,
                        rs.getString("motivo"),
                        rs.getString("observacao"),
                        rs.getInt("ativa") == 1,
                        rs.getObject("baia") != null ? rs.getInt("baia") : null,
                        rs.getObject("peso") != null ? rs.getDouble("peso") : null,
                        rs.getObject("terapeutica_id") != null ? rs.getInt("terapeutica_id") : null
                );
                lista.add(i);
            }

        } catch (SQLException e) {
            System.err.println("Erro ao listar todas: " + e.getMessage());
            e.printStackTrace();
        }

        return lista;
    }

    // ============================================================
    // VERIFICAR INTERNAÇÃO ATIVA DO PET
    // ============================================================

    // verifica se o pet possui internação ativa
    public boolean existeInternacaoAtiva(int petId) {
        String sql = "SELECT 1 FROM internacoes WHERE pet_id = ? AND ativa = 1 LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, petId);
            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (Exception e) {
            System.err.println("Erro ao verificar internação ativa: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // FINALIZAR INTERNAÇÃO
    // ============================================================

    // marca internação como finalizada
    public void finalizarInternacao(int id, LocalDate dataSaida) {
        String sql = "UPDATE internacoes SET data_saida=?, ativa=0 WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, dataSaida.toString());
            ps.setInt(2, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Erro ao finalizar internação: " + e.getMessage());
            e.printStackTrace();
        }
    }
}