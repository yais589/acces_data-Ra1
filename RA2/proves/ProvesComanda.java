import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import dao.ClientDAO;
import dao.ComandaDAO;
import dao.DescompteDAO;
import dao.ProducteDAO;
import model.Client;
import model.Descompte;
import model.LiniaComanda;
import model.Producte;
import util.Connexio;

/**
 * Comprovacions de la creació de comandes contra una base de dades real.
 * Crea un client i uns productes propis, executa els casos i ho esborra tot
 * al final, de manera que no toca les dades de prova de l'aplicació.
 */
public class ProvesComanda {

    private static int fallades = 0;

    public static void main(String[] args) throws SQLException {
        ProducteDAO productes = new ProducteDAO();
        ClientDAO clients = new ClientDAO();
        DescompteDAO descomptes = new DescompteDAO();
        ComandaDAO comandes = new ComandaDAO();

        String marca = "PROVA-" + System.currentTimeMillis();
        Client client = new Client(0, marca, marca + "@test.local");
        client.setId(clients.inserir(client));

        List<Producte> creats = new ArrayList<>();
        try {
            estocInsuficient(comandes, productes, client, marca, creats);
            descompteImpossible(comandes, productes, descomptes, client, marca, creats);
            descompteNormal(comandes, productes, descomptes, client, marca, creats);
            segonaLiniaDolenta(comandes, productes, client, marca, creats);
        } finally {
            try {
                netejar(client.getId(), creats);
            } catch (SQLException e) {
                System.out.println("Avís: no s'han pogut esborrar les dades de prova: "
                        + e.getMessage());
                fallades++;
            }
        }

        if (fallades == 0) {
            System.out.println();
            System.out.println("Totes les comprovacions han passat.");
        } else {
            System.out.println();
            System.out.println(fallades + " comprovacions han fallat.");
            System.exit(1);
        }
    }

    private static void estocInsuficient(ComandaDAO comandes, ProducteDAO productes,
            Client client, String marca, List<Producte> creats) throws SQLException {
        System.out.println("== Estoc insuficient: rollback complet ==");
        Producte p = crearProducte(productes, marca + " estoc", 10.00, 5, creats);

        boolean haFallat = false;
        try {
            comandes.crearComanda(client.getId(), linies(new LiniaComanda(p.getId(), 10)));
        } catch (SQLException e) {
            haFallat = true;
        }

        comprova("La comanda falla", haFallat);
        comprova("L'estoc no canvia", estoc(p.getId()) == 5);
        comprova("No queda cap comanda", comptarComandes(client.getId()) == 0);
    }

    private static void descompteImpossible(ComandaDAO comandes, ProducteDAO productes,
            DescompteDAO descomptes, Client client, String marca, List<Producte> creats)
            throws SQLException {
        System.out.println("== Descompte superior al preu: savepoint ==");
        System.out.println("   (el missatge «Avís: no s'han pogut aplicar els descomptes» és correcte)");
        Producte p = crearProducte(productes, marca + " descompte", 30.00, 10, creats);
        descomptes.inserir(new Descompte(p.getId(), "€", 999));

        int comandaId = comandes.crearComanda(client.getId(),
                linies(new LiniaComanda(p.getId(), 1)));

        comprova("La comanda es guarda", comandaId > 0);
        comprova("El total queda en el subtotal", iguals(total(comandaId), 30.00));
        comprova("L'estoc baixa", estoc(p.getId()) == 9);
    }

    private static void descompteNormal(ComandaDAO comandes, ProducteDAO productes,
            DescompteDAO descomptes, Client client, String marca, List<Producte> creats)
            throws SQLException {
        System.out.println("== Descompte del 10 %: total correcte ==");
        Producte p = crearProducte(productes, marca + " 10%", 20.00, 10, creats);
        descomptes.inserir(new Descompte(p.getId(), "%", 10));

        int comandaId = comandes.crearComanda(client.getId(),
                linies(new LiniaComanda(p.getId(), 2)));

        comprova("El total aplica el 10 %", iguals(total(comandaId), 36.00));
        comprova("L'estoc baixa", estoc(p.getId()) == 8);
    }

    private static void segonaLiniaDolenta(ComandaDAO comandes, ProducteDAO productes,
            Client client, String marca, List<Producte> creats) throws SQLException {
        System.out.println("== Segona línia sense estoc: es desfà la primera ==");
        Producte primera = crearProducte(productes, marca + " primera", 5.00, 10, creats);
        Producte segona = crearProducte(productes, marca + " segona", 5.00, 1, creats);
        int abans = comptarComandes(client.getId());

        boolean haFallat = false;
        try {
            comandes.crearComanda(client.getId(), linies(
                    new LiniaComanda(primera.getId(), 2),
                    new LiniaComanda(segona.getId(), 5)));
        } catch (SQLException e) {
            haFallat = true;
        }

        comprova("La comanda falla", haFallat);
        comprova("L'estoc de la primera línia torna", estoc(primera.getId()) == 10);
        comprova("L'estoc de la segona no canvia", estoc(segona.getId()) == 1);
        comprova("No queda cap comanda nova", comptarComandes(client.getId()) == abans);
    }

    private static Producte crearProducte(ProducteDAO dao, String nom, double preu,
            int estoc, List<Producte> creats) throws SQLException {
        Producte p = new Producte(0, nom, preu, estoc);
        dao.inserir(p);
        creats.add(p);
        return p;
    }

    private static List<LiniaComanda> linies(LiniaComanda... linies) {
        return Arrays.asList(linies);
    }

    private static void comprova(String descripcio, boolean condicio) {
        if (condicio) {
            System.out.println("  OK    " + descripcio);
        } else {
            System.out.println("  FALLA " + descripcio);
            fallades++;
        }
    }

    private static boolean iguals(double a, double b) {
        return Math.abs(a - b) < 0.001;
    }

    private static int estoc(int producteId) throws SQLException {
        String sql = "SELECT estoc FROM Productes WHERE id = ?";
        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, producteId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    private static double total(int comandaId) throws SQLException {
        String sql = "SELECT total FROM Comandes WHERE id = ?";
        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, comandaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : -1;
            }
        }
    }

    private static int comptarComandes(int clientId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Comandes WHERE client_id = ?";
        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private static void netejar(int clientId, List<Producte> productes) throws SQLException {
        try (Connection conn = Connexio.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM LiniesComanda WHERE comanda_id IN "
                    + "(SELECT id FROM Comandes WHERE client_id = ?)")) {
                ps.setInt(1, clientId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM Comandes WHERE client_id = ?")) {
                ps.setInt(1, clientId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM Descomptes WHERE producte_id = ?")) {
                for (Producte p : productes) {
                    ps.setInt(1, p.getId());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM Productes WHERE id = ?")) {
                for (Producte p : productes) {
                    ps.setInt(1, p.getId());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM Clients WHERE id = ?")) {
                ps.setInt(1, clientId);
                ps.executeUpdate();
            }
        }
    }
}
