import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import dao.ClientDAO;
import dao.ComandaDAO;
import dao.ConsultesDAO;
import dao.DescompteDAO;
import dao.ProducteDAO;
import model.Client;
import model.Descompte;
import model.LiniaComanda;
import model.Producte;

public class App {

    private static final Scanner SC = new Scanner(System.in);

    private static final ProducteDAO producteDAO = new ProducteDAO();
    private static final ClientDAO clientDAO = new ClientDAO();
    private static final ComandaDAO comandaDAO = new ComandaDAO();
    private static final DescompteDAO descompteDAO = new DescompteDAO();
    private static final ConsultesDAO consultesDAO = new ConsultesDAO();

    public static void main(String[] args) {
        int opcio;
        do {
            System.out.println();
            System.out.println("===== BOTIGA ONLINE =====");
            System.out.println("1. Gestionar productes");
            System.out.println("2. Gestionar clients");
            System.out.println("3. Crear comanda");
            System.out.println("4. Consultes (JOIN)");
            System.out.println("5. Gestionar descomptes");
            System.out.println("0. Sortir");
            opcio = llegirInt("Opció: ");

            try {
                switch (opcio) {
                    case 1:
                        menuProductes();
                        break;
                    case 2:
                        menuClients();
                        break;
                    case 3:
                        crearComanda();
                        break;
                    case 4:
                        menuConsultes();
                        break;
                    case 5:
                        menuDescomptes();
                        break;
                    case 0:
                        System.out.println("Fins aviat!");
                        break;
                    default:
                        System.out.println("Opció no vàlida.");
                        break;
                }
            } catch (SQLException e) {
                System.out.println("Error de base de dades: " + e.getMessage());
            }
        } while (opcio != 0);
        SC.close();
    }

    private static void menuProductes() {
        int opcio;
        do {
            System.out.println();
            System.out.println("===== PRODUCTES =====");
            System.out.println("1. Llistar");
            System.out.println("2. Afegir");
            System.out.println("3. Modificar");
            System.out.println("4. Eliminar");
            System.out.println("5. Llistar amb preu inferior a un màxim");
            System.out.println("0. Tornar");
            opcio = llegirInt("Opció: ");

            try {
                switch (opcio) {
                    case 1:
                        llistarProductes();
                        break;
                    case 2:
                        afegirProducte();
                        break;
                    case 3:
                        modificarProducte();
                        break;
                    case 4:
                        eliminarProducte();
                        break;
                    case 5:
                        llistarProductesAmbPreuMaxim();
                        break;
                    case 0:
                        break;
                    default:
                        System.out.println("Opció no vàlida.");
                        break;
                }
            } catch (SQLException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (opcio != 0);
    }

    private static void llistarProductesAmbPreuMaxim() throws SQLException {
        double preuMax = llegirDouble("Preu màxim (exclusiu): ");
        List<Producte> productes = producteDAO.llistarAmbPreuMaxim(preuMax);
        String preuText = String.format("%.2f", preuMax);
        if (productes.isEmpty()) {
            System.out.println("No hi ha productes amb un preu inferior a " + preuText + " €.");
            return;
        }
        System.out.println("--- Productes amb preu inferior a " + preuText + " € ---");
        productes.forEach(System.out::println);
    }

    private static void llistarProductes() throws SQLException {
        List<Producte> productes = producteDAO.llistar();
        if (productes.isEmpty()) {
            System.out.println("No hi ha productes.");
            return;
        }
        System.out.println("--- Productes ---");
        productes.forEach(System.out::println);
    }

    private static void afegirProducte() throws SQLException {
        String nom = llegirText("Nom: ");
        double preu = llegirDouble("Preu: ");
        int estoc = llegirInt("Estoc: ");
        if (preu < 0 || estoc < 0) {
            System.out.println("El preu i l'estoc no poden ser negatius.");
            return;
        }
        Producte p = new Producte(0, nom, preu, estoc);
        int id = producteDAO.inserir(p);
        System.out.println("Producte creat amb id " + id + ".");
    }

    private static void modificarProducte() throws SQLException {
        int id = llegirInt("Id del producte a modificar: ");
        Optional<Producte> trobat = producteDAO.cercarPerId(id);
        if (!trobat.isPresent()) {
            System.out.println("No existeix cap producte amb id " + id + ".");
            return;
        }
        Producte p = trobat.get();
        System.out.println("Valors actuals: " + p);
        p.setNom(llegirText("Nou nom: "));
        double preu = llegirDouble("Nou preu: ");
        int estoc = llegirInt("Nou estoc: ");
        if (preu < 0 || estoc < 0) {
            System.out.println("El preu i l'estoc no poden ser negatius.");
            return;
        }
        p.setPreu(preu);
        p.setEstoc(estoc);
        int files = producteDAO.actualitzar(p);
        System.out.println(files > 0 ? "Producte actualitzat." : "No s'ha actualitzat cap fila.");
    }

    private static void eliminarProducte() throws SQLException {
        int id = llegirInt("Id del producte a eliminar: ");
        if (!producteDAO.cercarPerId(id).isPresent()) {
            System.out.println("No existeix cap producte amb id " + id + ".");
            return;
        }
        if (!confirmar("Segur que vols eliminar el producte " + id + "? (s/n): ")) {
            System.out.println("Operació cancel·lada.");
            return;
        }
        int files = producteDAO.eliminar(id);
        System.out.println(files > 0 ? "Producte eliminat." : "No s'ha eliminat cap fila.");
    }

    private static void menuClients() {
        int opcio;
        do {
            System.out.println();
            System.out.println("===== CLIENTS =====");
            System.out.println("1. Llistar");
            System.out.println("2. Afegir");
            System.out.println("3. Modificar");
            System.out.println("4. Eliminar");
            System.out.println("0. Tornar");
            opcio = llegirInt("Opció: ");

            try {
                switch (opcio) {
                    case 1:
                        llistarClients();
                        break;
                    case 2:
                        afegirClient();
                        break;
                    case 3:
                        modificarClient();
                        break;
                    case 4:
                        eliminarClient();
                        break;
                    case 0:
                        break;
                    default:
                        System.out.println("Opció no vàlida.");
                        break;
                }
            } catch (SQLException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (opcio != 0);
    }

    private static void llistarClients() throws SQLException {
        List<Client> clients = clientDAO.llistar();
        if (clients.isEmpty()) {
            System.out.println("No hi ha clients.");
            return;
        }
        System.out.println("--- Clients ---");
        clients.forEach(System.out::println);
    }

    private static void afegirClient() throws SQLException {
        String nom = llegirText("Nom: ");
        String correu = llegirText("Correu: ");
        Client c = new Client(0, nom, correu);
        int id = clientDAO.inserir(c);
        System.out.println("Client creat amb id " + id + ".");
    }

    private static void modificarClient() throws SQLException {
        int id = llegirInt("Id del client a modificar: ");
        Optional<Client> trobat = clientDAO.cercarPerId(id);
        if (!trobat.isPresent()) {
            System.out.println("No existeix cap client amb id " + id + ".");
            return;
        }
        Client c = trobat.get();
        System.out.println("Valors actuals: " + c);
        c.setNom(llegirText("Nou nom: "));
        c.setCorreu(llegirText("Nou correu: "));
        int files = clientDAO.actualitzar(c);
        System.out.println(files > 0 ? "Client actualitzat." : "No s'ha actualitzat cap fila.");
    }

    private static void eliminarClient() throws SQLException {
        int id = llegirInt("Id del client a eliminar: ");
        if (!clientDAO.cercarPerId(id).isPresent()) {
            System.out.println("No existeix cap client amb id " + id + ".");
            return;
        }
        if (!confirmar("Segur que vols eliminar el client " + id + "? (s/n): ")) {
            System.out.println("Operació cancel·lada.");
            return;
        }
        int files = clientDAO.eliminar(id);
        System.out.println(files > 0 ? "Client eliminat." : "No s'ha eliminat cap fila.");
    }

    private static void crearComanda() throws SQLException {
        List<Producte> productes = producteDAO.llistar();
        List<Client> clients = clientDAO.llistar();
        if (productes.isEmpty() || clients.isEmpty()) {
            System.out.println("Cal tenir almenys un client i un producte per crear una comanda.");
            return;
        }

        System.out.println("--- Productes disponibles ---");
        productes.forEach(System.out::println);
        System.out.println("--- Clients ---");
        clients.forEach(System.out::println);

        int clientId = llegirInt("Id del client: ");
        if (!clientDAO.cercarPerId(clientId).isPresent()) {
            System.out.println("No existeix cap client amb id " + clientId + ".");
            return;
        }

        List<LiniaComanda> linies = new ArrayList<>();
        System.out.println("Afegeix línies (id de producte 0 per acabar):");
        while (true) {
            int producteId = llegirInt("Id del producte (0 per acabar): ");
            if (producteId == 0) {
                break;
            }
            if (!producteDAO.cercarPerId(producteId).isPresent()) {
                System.out.println("No existeix cap producte amb id " + producteId + ".");
                continue;
            }
            int quantitat = llegirInt("Quantitat: ");
            if (quantitat <= 0) {
                System.out.println("La quantitat ha de ser positiva.");
                continue;
            }
            linies.add(new LiniaComanda(producteId, quantitat));
        }

        if (linies.isEmpty()) {
            System.out.println("No s'ha afegit cap línia. Comanda cancel·lada.");
            return;
        }

        int comandaId = comandaDAO.crearComanda(clientId, linies);
        System.out.println("Comanda #" + comandaId + " creada correctament.");
        consultesDAO.llistarComandesClient(clientId);
    }

    private static void menuDescomptes() {
        int opcio;
        do {
            System.out.println();
            System.out.println("===== DESCOMPTES =====");
            System.out.println("1. Llistar");
            System.out.println("2. Afegir");
            System.out.println("3. Modificar");
            System.out.println("4. Eliminar");
            System.out.println("0. Tornar");
            opcio = llegirInt("Opció: ");

            try {
                switch (opcio) {
                    case 1:
                        llistarDescomptes();
                        break;
                    case 2:
                        afegirDescompte();
                        break;
                    case 3:
                        modificarDescompte();
                        break;
                    case 4:
                        eliminarDescompte();
                        break;
                    case 0:
                        break;
                    default:
                        System.out.println("Opció no vàlida.");
                        break;
                }
            } catch (SQLException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (opcio != 0);
    }

    private static void llistarDescomptes() throws SQLException {
        List<Descompte> descomptes = descompteDAO.llistar();
        if (descomptes.isEmpty()) {
            System.out.println("No hi ha descomptes.");
            return;
        }
        System.out.println("--- Descomptes ---");
        descomptes.forEach(System.out::println);
    }

    private static void afegirDescompte() throws SQLException {
        int producteId = llegirInt("Id del producte: ");
        if (!producteDAO.cercarPerId(producteId).isPresent()) {
            System.out.println("No existeix cap producte amb id " + producteId + ".");
            return;
        }
        String tipus = llegirTipus();
        double valor = llegirDouble("Valor: ");
        if (valor <= 0) {
            System.out.println("El valor ha de ser positiu.");
            return;
        }
        int id = descompteDAO.inserir(new Descompte(producteId, tipus, valor));
        System.out.println("Descompte creat amb id " + id + ".");
    }

    private static void modificarDescompte() throws SQLException {
        int id = llegirInt("Id del descompte a modificar: ");
        Optional<Descompte> trobat = descompteDAO.cercarPerId(id);
        if (!trobat.isPresent()) {
            System.out.println("No existeix cap descompte amb id " + id + ".");
            return;
        }
        Descompte d = trobat.get();
        System.out.println("Valors actuals: " + d);
        int producteId = llegirInt("Nou id de producte: ");
        if (!producteDAO.cercarPerId(producteId).isPresent()) {
            System.out.println("No existeix cap producte amb id " + producteId + ".");
            return;
        }
        String tipus = llegirTipus();
        double valor = llegirDouble("Nou valor: ");
        if (valor <= 0) {
            System.out.println("El valor ha de ser positiu.");
            return;
        }
        d.setProducteId(producteId);
        d.setTipus(tipus);
        d.setValor(valor);
        int files = descompteDAO.actualitzar(d);
        System.out.println(files > 0 ? "Descompte actualitzat." : "No s'ha actualitzat cap fila.");
    }

    private static void eliminarDescompte() throws SQLException {
        int id = llegirInt("Id del descompte a eliminar: ");
        if (!descompteDAO.cercarPerId(id).isPresent()) {
            System.out.println("No existeix cap descompte amb id " + id + ".");
            return;
        }
        if (!confirmar("Segur que vols eliminar el descompte " + id + "? (s/n): ")) {
            System.out.println("Operació cancel·lada.");
            return;
        }
        int files = descompteDAO.eliminar(id);
        System.out.println(files > 0 ? "Descompte eliminat." : "No s'ha eliminat cap fila.");
    }

    private static void menuConsultes() {
        int opcio;
        do {
            System.out.println();
            System.out.println("===== CONSULTES =====");
            System.out.println("1. Comandes d'un client amb línies i productes");
            System.out.println("2. Total final de cada comanda");
            System.out.println("3. Catàleg amb descomptes");
            System.out.println("0. Tornar");
            opcio = llegirInt("Opció: ");

            try {
                switch (opcio) {
                    case 1: {
                        int clientId = llegirInt("Id del client: ");
                        consultesDAO.llistarComandesClient(clientId);
                        break;
                    }
                    case 2:
                        consultesDAO.llistarTotalsPerComanda();
                        break;
                    case 3:
                        consultesDAO.llistarCatalegAmbDescomptes();
                        break;
                    case 0:
                        break;
                    default:
                        System.out.println("Opció no vàlida.");
                        break;
                }
            } catch (SQLException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (opcio != 0);
    }

    private static void acabar() {
        System.out.println();
        System.out.println("Fins aviat!");
        System.exit(0);
    }

    private static int llegirInt(String missatge) {
        while (true) {
            System.out.print(missatge);
            if (!SC.hasNextLine()) {
                acabar();
            }
            String linia = SC.nextLine().trim();
            try {
                return Integer.parseInt(linia);
            } catch (NumberFormatException e) {
                System.out.println("Introdueix un nombre enter vàlid.");
            }
        }
    }

    private static double llegirDouble(String missatge) {
        while (true) {
            System.out.print(missatge);
            if (!SC.hasNextLine()) {
                acabar();
            }
            String linia = SC.nextLine().trim().replace(',', '.');
            try {
                return Double.parseDouble(linia);
            } catch (NumberFormatException e) {
                System.out.println("Introdueix un nombre vàlid.");
            }
        }
    }

    private static String llegirText(String missatge) {
        while (true) {
            System.out.print(missatge);
            if (!SC.hasNextLine()) {
                acabar();
            }
            String linia = SC.nextLine().trim();
            if (!linia.isEmpty()) {
                return linia;
            }
            System.out.println("Aquest camp no pot estar buit.");
        }
    }

    private static String llegirTipus() {
        while (true) {
            String tipus = llegirText("Tipus de descompte (% o €): ");
            if ("%".equals(tipus) || "€".equals(tipus)) {
                return tipus;
            }
            System.out.println("El tipus ha de ser % o €.");
        }
    }

    private static boolean confirmar(String missatge) {
        String resposta = llegirText(missatge);
        return resposta.equalsIgnoreCase("s") || resposta.equalsIgnoreCase("si");
    }
}
