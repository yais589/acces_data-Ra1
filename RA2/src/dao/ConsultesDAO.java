package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;

import util.Connexio;

public class ConsultesDAO {

    private static final DateTimeFormatter FORMAT_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String LINIA_83 =
            "-----------------------------------------------------------------------------------";
    private static final String LINIA_65 =
            "-----------------------------------------------------------------";

    public void llistarComandesClient(int clientId) throws SQLException {
        String sqlClient = "SELECT nom, correu FROM Clients WHERE id = ?";
        String sql = "SELECT c.id AS comanda_id, c.data, c.total, "
                + "p.id AS producte_id, p.nom AS producte, "
                + "l.quantitat, l.preuUnitari, "
                + "(l.quantitat * l.preuUnitari) AS subtotal_linia "
                + "FROM Comandes c "
                + "JOIN LiniesComanda l ON l.comanda_id = c.id "
                + "JOIN Productes p ON p.id = l.producte_id "
                + "WHERE c.client_id = ? "
                + "ORDER BY c.id, l.id";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement psClient = conn.prepareStatement(sqlClient);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            psClient.setInt(1, clientId);
            String nom;
            String correu;
            try (ResultSet rs = psClient.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("El client " + clientId + " no existeix.");
                }
                nom = rs.getString("nom");
                correu = rs.getString("correu");
            }

            System.out.println("Client #" + clientId + ": " + nom + " <" + correu + ">");

            ps.setInt(1, clientId);
            int comandaActual = -1;
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idComanda = rs.getInt("comanda_id");
                    if (idComanda != comandaActual) {
                        if (comandaActual != -1) {
                            System.out.println();
                        }
                        comandaActual = idComanda;
                        System.out.printf("Comanda #%d  (%s)  total final: %.2f €%n",
                                idComanda, formatData(rs.getTimestamp("data")), rs.getDouble("total"));
                    }
                    System.out.printf("   - %-20.20s x%-3d %8.2f € = %9.2f €%n",
                            rs.getString("producte"),
                            rs.getInt("quantitat"),
                            rs.getDouble("preuUnitari"),
                            rs.getDouble("subtotal_linia"));
                }
            }

            if (comandaActual == -1) {
                System.out.println("Aquest client encara no té comandes.");
            }
        }
    }

    public void llistarTotalsPerComanda() throws SQLException {
        String sql = "SELECT c.id, cl.nom AS client, c.data, "
                + "SUM(l.quantitat * l.preuUnitari) AS subtotal, "
                + "c.total AS total_final "
                + "FROM Comandes c "
                + "JOIN Clients cl ON cl.id = c.client_id "
                + "JOIN LiniesComanda l ON l.comanda_id = c.id "
                + "GROUP BY c.id, cl.nom, c.data, c.total "
                + "ORDER BY c.id";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.printf("%-5s %-20s %-16s %12s %12s %12s%n",
                    "ID", "CLIENT", "DATA", "SUBTOTAL", "DESCOMPTE", "TOTAL FINAL");
            System.out.println(LINIA_83);

            boolean hiHaComandes = false;
            while (rs.next()) {
                hiHaComandes = true;
                double subtotal = rs.getDouble("subtotal");
                double totalFinal = rs.getDouble("total_final");
                double descompte = Math.max(0, subtotal - totalFinal);
                System.out.printf("%-5d %-20.20s %-16s %11.2f € %11.2f € %11.2f €%n",
                        rs.getInt("id"),
                        rs.getString("client"),
                        formatData(rs.getTimestamp("data")),
                        subtotal,
                        descompte,
                        totalFinal);
            }

            if (!hiHaComandes) {
                System.out.println("No hi ha comandes registrades.");
            }
        }
    }

    public void llistarCatalegAmbDescomptes() throws SQLException {
        String sql = "SELECT p.id, p.nom, p.preu, p.estoc, d.tipus, d.valor "
                + "FROM Productes p "
                + "LEFT JOIN Descomptes d ON d.producte_id = p.id "
                + "ORDER BY p.id, d.id";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.printf("%-5s %-20s %10s %8s %-16s%n",
                    "ID", "PRODUCTE", "PREU", "ESTOC", "DESCOMPTE");
            System.out.println(LINIA_65);

            int producteActual = -1;
            while (rs.next()) {
                int id = rs.getInt("id");
                String descompte = rs.getString("tipus") == null
                        ? "-"
                        : String.format("%s %.2f", rs.getString("tipus"), rs.getDouble("valor"));
                if (id != producteActual) {
                    System.out.printf("%-5d %-20.20s %9.2f € %8d %-16s%n",
                            id, rs.getString("nom"), rs.getDouble("preu"),
                            rs.getInt("estoc"), descompte);
                    producteActual = id;
                } else {
                    System.out.printf("%-5s %-20s %10s %8s %-16s%n",
                            "", "", "", "", descompte);
                }
            }
        }
    }

    private String formatData(Timestamp timestamp) {
        return timestamp == null ? "-" : timestamp.toLocalDateTime().format(FORMAT_DATA);
    }
}
