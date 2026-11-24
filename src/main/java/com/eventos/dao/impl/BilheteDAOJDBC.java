package com.eventos.dao.impl;

import com.eventos.dao.BilheteDAO;
import com.eventos.dao.ConnectionFactory;
import com.eventos.factory.BilheteFactory;
import com.eventos.model.AdicionalBilhete;
import com.eventos.model.Bilhete;
import com.eventos.model.StatusBilhete;
import com.eventos.model.TipoAdicional;
import com.eventos.model.TipoBilhete;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BilheteDAOJDBC implements BilheteDAO {

    private static final String SQL_INSERIR_BILHETE =
            "INSERT INTO bilhete (codigo, tipo, lote, preco, data_compra, status, "
                    + "id_cliente, id_evento) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_INSERIR_ADICIONAL =
            "INSERT INTO bilhete_adicional (id_bilhete, tipo, valor) VALUES (?, ?, ?)";

    /** Grava o bilhete e seus adicionais na mesma transação (ou grava tudo, ou nada). */
    @Override
    public Bilhete inserir(Bilhete bilhete) {
        try (Connection con = ConnectionFactory.getConnection()) {
            con.setAutoCommit(false);
            inserirEmTransacao(con, bilhete);
            return bilhete;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir bilhete.", e);
        }
    }

    private void inserirEmTransacao(Connection con, Bilhete bilhete) throws SQLException {
        try {
            inserirBilhete(con, bilhete);
            inserirAdicionais(con, bilhete);
            con.commit();
        } catch (SQLException e) {
            con.rollback();
            throw e;
        }
    }

    private void inserirBilhete(Connection con, Bilhete bilhete) throws SQLException {
        try (PreparedStatement stmt = con.prepareStatement(SQL_INSERIR_BILHETE, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, bilhete.getCodigo());
            stmt.setString(2, bilhete.getTipo().name());
            stmt.setInt(3, bilhete.getLote());
            stmt.setDouble(4, bilhete.getPreco());
            stmt.setTimestamp(5, Timestamp.valueOf(bilhete.getDataCompra()));
            stmt.setString(6, bilhete.getStatus().name());
            stmt.setInt(7, bilhete.getIdCliente());
            stmt.setInt(8, bilhete.getIdEvento());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    bilhete.setIdBilhete(rs.getInt(1));
                }
            }
        }
    }

    private void inserirAdicionais(Connection con, Bilhete bilhete) throws SQLException {
        if (bilhete.getAdicionais().isEmpty()) {
            return;
        }
        try (PreparedStatement stmt = con.prepareStatement(SQL_INSERIR_ADICIONAL)) {
            for (AdicionalBilhete adicional : bilhete.getAdicionais()) {
                stmt.setInt(1, bilhete.getIdBilhete());
                stmt.setString(2, adicional.getTipo().name());
                stmt.setBigDecimal(3, adicional.getValor());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    @Override
    public void atualizar(Bilhete bilhete) {
        String sql = "UPDATE bilhete SET status=? WHERE id_bilhete=?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, bilhete.getStatus().name());
            stmt.setInt(2, bilhete.getIdBilhete());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar bilhete.", e);
        }
    }

    @Override
    public void deletar(Integer id) {
        String sql = "DELETE FROM bilhete WHERE id_bilhete=?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao deletar bilhete.", e);
        }
    }

    @Override
    public Optional<Bilhete> consultarPorId(Integer id) {
        return consultarComFiltro("SELECT * FROM bilhete WHERE id_bilhete=?", id)
                .stream()
                .findFirst();
    }

    @Override
    public List<Bilhete> consultarTodos() {
        return consultarComFiltro("SELECT * FROM bilhete ORDER BY data_compra DESC", null);
    }

    @Override
    public List<Bilhete> consultarPorEvento(Integer idEvento) {
        return consultarComFiltro(
                "SELECT * FROM bilhete WHERE id_evento=? ORDER BY data_compra", idEvento);
    }

    @Override
    public List<Bilhete> consultarPorCliente(Integer idCliente) {
        return consultarComFiltro(
                "SELECT * FROM bilhete WHERE id_cliente=? ORDER BY data_compra", idCliente);
    }

    private List<Bilhete> consultarComFiltro(String sql, Integer parametro) {
        List<Bilhete> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            if (parametro != null) {
                stmt.setInt(1, parametro);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            carregarAdicionais(con, lista);
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar bilhetes.", e);
        }
    }

    /** Busca os adicionais de todos os bilhetes de uma vez (uma única consulta, sem N+1). */
    private void carregarAdicionais(Connection con, List<Bilhete> bilhetes) throws SQLException {
        if (bilhetes.isEmpty()) {
            return;
        }
        Map<Integer, Bilhete> porId = new HashMap<>();
        for (Bilhete bilhete : bilhetes) {
            porId.put(bilhete.getIdBilhete(), bilhete);
        }

        String sql = "SELECT id_bilhete, tipo, valor FROM bilhete_adicional WHERE id_bilhete IN ("
                + String.join(",", Collections.nCopies(porId.size(), "?"))
                + ") ORDER BY id_adicional";

        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            int posicao = 1;
            for (Integer id : porId.keySet()) {
                stmt.setInt(posicao++, id);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    AdicionalBilhete adicional = new AdicionalBilhete(
                            TipoAdicional.valueOf(rs.getString("tipo")),
                            rs.getBigDecimal("valor"));
                    porId.get(rs.getInt("id_bilhete")).adicionarAdicional(adicional);
                }
            }
        }
    }

    private Bilhete mapear(ResultSet rs) throws SQLException {
        TipoBilhete tipo = TipoBilhete.valueOf(rs.getString("tipo"));
        // Reaproveita o Factory Method também na leitura, garantindo
        // que o objeto reconstruído tenha o multiplicador correto.
        Bilhete bilhete = BilheteFactory.criarBilhete(tipo);
        bilhete.setIdBilhete(rs.getInt("id_bilhete"));
        bilhete.setCodigo(rs.getString("codigo"));
        bilhete.setLote(rs.getInt("lote"));
        bilhete.setPreco(rs.getDouble("preco"));
        bilhete.setDataCompra(rs.getTimestamp("data_compra").toLocalDateTime());
        bilhete.setStatus(StatusBilhete.valueOf(rs.getString("status")));
        bilhete.setIdCliente(rs.getInt("id_cliente"));
        bilhete.setIdEvento(rs.getInt("id_evento"));
        return bilhete;
    }
}
