package com.eventos.dao.impl;

import com.eventos.dao.ConnectionFactory;
import com.eventos.dao.EventoDAO;
import com.eventos.model.Evento;
import com.eventos.model.StatusEvento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EventoDAOJDBC implements EventoDAO {

    @Override
    public Evento inserir(Evento evento) {
        String sql = "INSERT INTO evento (nome, jogo, data_hora, local, endereco, "
                + "capacidade_total, capacidade_disponivel, preco_base, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, evento.getNome());
            stmt.setString(2, evento.getJogo());
            stmt.setTimestamp(3, Timestamp.valueOf(evento.getDataHora()));
            stmt.setString(4, evento.getLocal());
            stmt.setString(5, evento.getEndereco());
            stmt.setInt(6, evento.getCapacidadeTotal());
            stmt.setInt(7, evento.getCapacidadeDisponivel());
            stmt.setDouble(8, evento.getPrecoBase());
            stmt.setString(9, evento.getStatus().name());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    evento.setIdEvento(rs.getInt(1));
                }
            }
            return evento;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir evento.", e);
        }
    }

    @Override
    public void atualizar(Evento evento) {
        String sql = "UPDATE evento SET nome=?, jogo=?, data_hora=?, local=?, endereco=?, "
                + "capacidade_total=?, capacidade_disponivel=?, preco_base=?, status=? WHERE id_evento=?";

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, evento.getNome());
            stmt.setString(2, evento.getJogo());
            stmt.setTimestamp(3, Timestamp.valueOf(evento.getDataHora()));
            stmt.setString(4, evento.getLocal());
            stmt.setString(5, evento.getEndereco());
            stmt.setInt(6, evento.getCapacidadeTotal());
            stmt.setInt(7, evento.getCapacidadeDisponivel());
            stmt.setDouble(8, evento.getPrecoBase());
            stmt.setString(9, evento.getStatus().name());
            stmt.setInt(10, evento.getIdEvento());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar evento.", e);
        }
    }

    @Override
    public void deletar(Integer id) {
        String sql = "DELETE FROM evento WHERE id_evento=?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException(
                    "Não é possível excluir: existem bilhetes vinculados a este evento.", e);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao deletar evento.", e);
        }
    }

    @Override
    public Optional<Evento> consultarPorId(Integer id) {
        String sql = "SELECT * FROM evento WHERE id_evento=?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar evento por id.", e);
        }
    }

    @Override
    public List<Evento> consultarTodos() {
        String sql = "SELECT * FROM evento ORDER BY data_hora";
        List<Evento> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar eventos.", e);
        }
    }

    @Override
    public void atualizarCapacidadeDisponivel(Integer idEvento, int novaCapacidade) {
        String sql = "UPDATE evento SET capacidade_disponivel=? WHERE id_evento=?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, novaCapacidade);
            stmt.setInt(2, idEvento);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar capacidade do evento.", e);
        }
    }

    private Evento mapear(ResultSet rs) throws SQLException {
        Evento evento = new Evento();
        evento.setIdEvento(rs.getInt("id_evento"));
        evento.setNome(rs.getString("nome"));
        evento.setJogo(rs.getString("jogo"));
        evento.setDataHora(rs.getTimestamp("data_hora").toLocalDateTime());
        evento.setLocal(rs.getString("local"));
        evento.setEndereco(rs.getString("endereco"));
        evento.setCapacidadeTotal(rs.getInt("capacidade_total"));
        evento.setCapacidadeDisponivel(rs.getInt("capacidade_disponivel"));
        evento.setPrecoBase(rs.getDouble("preco_base"));
        evento.setStatus(StatusEvento.valueOf(rs.getString("status")));
        return evento;
    }
}
