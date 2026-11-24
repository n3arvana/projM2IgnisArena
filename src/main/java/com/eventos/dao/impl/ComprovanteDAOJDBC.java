package com.eventos.dao.impl;

import com.eventos.dao.ComprovanteDAO;
import com.eventos.dao.ConnectionFactory;
import com.eventos.model.Comprovante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ComprovanteDAOJDBC implements ComprovanteDAO {

    @Override
    public Comprovante inserir(Comprovante comprovante) {
        String sql = "INSERT INTO comprovante (codigo_qr, data_emissao, validado_na_entrada, "
                + "id_bilhete) VALUES (?, ?, ?, ?)";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, comprovante.getCodigoQR());
            stmt.setTimestamp(2, Timestamp.valueOf(comprovante.getDataEmissao()));
            stmt.setBoolean(3, comprovante.isValidadoNaEntrada());
            stmt.setInt(4, comprovante.getIdBilhete());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    comprovante.setIdComprovante(rs.getInt(1));
                }
            }
            return comprovante;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir comprovante.", e);
        }
    }

    @Override
    public void atualizar(Comprovante comprovante) {
        String sql = "UPDATE comprovante SET validado_na_entrada=? WHERE id_comprovante=?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setBoolean(1, comprovante.isValidadoNaEntrada());
            stmt.setInt(2, comprovante.getIdComprovante());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar comprovante.", e);
        }
    }

    @Override
    public void deletar(Integer id) {
        String sql = "DELETE FROM comprovante WHERE id_comprovante=?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao deletar comprovante.", e);
        }
    }

    @Override
    public Optional<Comprovante> consultarPorId(Integer id) {
        String sql = "SELECT * FROM comprovante WHERE id_comprovante=?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar comprovante por id.", e);
        }
    }

    @Override
    public Optional<Comprovante> consultarPorBilhete(Integer idBilhete) {
        String sql = "SELECT * FROM comprovante WHERE id_bilhete=?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idBilhete);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar comprovante por bilhete.", e);
        }
    }

    @Override
    public Optional<Comprovante> consultarPorCodigoQR(String codigoQR) {
        String sql = "SELECT * FROM comprovante WHERE codigo_qr=?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, codigoQR);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar comprovante por QR.", e);
        }
    }

    @Override
    public List<Comprovante> consultarTodos() {
        String sql = "SELECT * FROM comprovante";
        List<Comprovante> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar comprovantes.", e);
        }
    }

    private Comprovante mapear(ResultSet rs) throws SQLException {
        Comprovante comprovante = new Comprovante();
        comprovante.setIdComprovante(rs.getInt("id_comprovante"));
        comprovante.setCodigoQR(rs.getString("codigo_qr"));
        comprovante.setDataEmissao(rs.getTimestamp("data_emissao").toLocalDateTime());
        comprovante.setValidadoNaEntrada(rs.getBoolean("validado_na_entrada"));
        comprovante.setIdBilhete(rs.getInt("id_bilhete"));
        return comprovante;
    }
}
