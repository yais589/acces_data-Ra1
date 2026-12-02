package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Descompte;
import model.LiniaComanda;
import util.Connexio;

public class ComandaDAO {

    public int crearComanda(int clientId, List<LiniaComanda> linies) throws SQLException {
        if (linies == null || linies.isEmpty()) {
            throw new SQLException("La comanda ha de tenir almenys una línia.");
        }

        try (Connection conn = Connexio.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (!existeixClient(conn, clientId)) {
                    throw new SQLException("El client " + clientId + " no existeix.");
                }

                for (LiniaComanda linia : linies) {
                    if (linia.getQuantitat() <= 0) {
                        throw new SQLException("La quantitat de cada línia ha de ser positiva.");
                    }
                    double preu = descomptarEstoc(conn, linia.getProducteId(), linia.getQuantitat());
                    linia.setPreuUnitari(preu);
                }

                int comandaId = inserirComanda(conn, clientId);
                for (LiniaComanda linia : linies) {
                    linia.setComandaId(comandaId);
                    inserirLinia(conn, linia);
                }

                double subtotal = calcularSubtotal(linies);
                double total = subtotal;

                Savepoint despesLinies = conn.setSavepoint("DespresLinies");
                try {
                    total = aplicarDescomptes(conn, linies, subtotal);
                } catch (SQLException e) {
                    conn.rollback(despesLinies);
                    total = subtotal;
                    System.out.println("Avís: no s'han pogut aplicar els descomptes ("
                            + e.getMessage() + "). Es desa el tiquet sense descompte.");
                }

                actualitzarTotal(conn, comandaId, total);
                conn.commit();
                return comandaId;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private boolean existeixClient(Connection conn, int clientId) throws SQLException {
        String sql = "SELECT id FROM Clients WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private double descomptarEstoc(Connection conn, int producteId, int quantitat) throws SQLException {
        double preu;
        int estoc;
        String select = "SELECT preu, estoc FROM Productes WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(select)) {
            ps.setInt(1, producteId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("El producte " + producteId + " no existeix.");
                }
                preu = rs.getDouble("preu");
                estoc = rs.getInt("estoc");
            }
        }

        if (estoc < quantitat) {
            throw new SQLException("Estoc insuficient per al producte " + producteId
                    + " (disponible: " + estoc + ", demanat: " + quantitat + ").");
        }

        String update = "UPDATE Productes SET estoc = estoc - ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(update)) {
            ps.setInt(1, quantitat);
            ps.setInt(2, producteId);
            ps.executeUpdate();
        }
        return preu;
    }

    private int inserirComanda(Connection conn, int clientId) throws SQLException {
        String sql = "INSERT INTO Comandes (client_id, total) VALUES (?, 0)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, clientId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("No s'ha pogut obtenir l'id de la comanda.");
    }

    private void inserirLinia(Connection conn, LiniaComanda linia) throws SQLException {
        String sql = "INSERT INTO LiniesComanda (comanda_id, producte_id, quantitat, preuUnitari) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, linia.getComandaId());
            ps.setInt(2, linia.getProducteId());
            ps.setInt(3, linia.getQuantitat());
            ps.setDouble(4, linia.getPreuUnitari());
            ps.executeUpdate();
        }
    }

    private double calcularSubtotal(List<LiniaComanda> linies) {
        double subtotal = 0;
        for (LiniaComanda linia : linies) {
            subtotal += linia.getSubtotal();
        }
        return subtotal;
    }

    private double aplicarDescomptes(Connection conn, List<LiniaComanda> linies, double subtotal)
            throws SQLException {
        double total = subtotal;
        for (LiniaComanda linia : linies) {
            double base = linia.getSubtotal();
            double descompte = 0;
            for (Descompte d : llistarDescomptes(conn, linia.getProducteId())) {
                if (!"%".equals(d.getTipus()) && !"€".equals(d.getTipus())) {
                    throw new SQLException("Tipus de descompte desconegut: " + d.getTipus());
                }
                descompte += d.calcularDescompte(base);
            }
            if (descompte > base) {
                throw new SQLException("Els descomptes del producte " + linia.getProducteId()
                        + " superen l'import de la línia.");
            }
            total -= descompte;
        }
        if (total < 0) {
            throw new SQLException("El total de la comanda no pot ser negatiu.");
        }
        return total;
    }

    private List<Descompte> llistarDescomptes(Connection conn, int producteId) throws SQLException {
        String sql = "SELECT id, producte_id, tipus, valor FROM Descomptes WHERE producte_id = ?";
        List<Descompte> descomptes = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, producteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    descomptes.add(new Descompte(
                            rs.getInt("id"),
                            rs.getInt("producte_id"),
                            rs.getString("tipus"),
                            rs.getDouble("valor")));
                }
            }
        }
        return descomptes;
    }

    private void actualitzarTotal(Connection conn, int comandaId, double total) throws SQLException {
        String sql = "UPDATE Comandes SET total = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, total);
            ps.setInt(2, comandaId);
            ps.executeUpdate();
        }
    }
}
