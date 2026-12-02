package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import model.Producte;
import util.Connexio;

public class ProducteDAO {

    public int inserir(Producte p) throws SQLException {
        String sql = "INSERT INTO Productes (nom, preu, estoc) VALUES (?, ?, ?)";
        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNom());
            ps.setDouble(2, p.getPreu());
            ps.setInt(3, p.getEstoc());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setId(keys.getInt(1));
                }
            }
            return p.getId();
        }
    }

    public List<Producte> llistar() throws SQLException {
        String sql = "SELECT id, nom, preu, estoc FROM Productes ORDER BY id";
        List<Producte> productes = new ArrayList<>();
        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                productes.add(mapejar(rs));
            }
        }
        return productes;
    }

    public List<Producte> llistarAmbPreuMaxim(double preuMax) throws SQLException {
        String sql = "SELECT id, nom, preu, estoc FROM Productes WHERE preu < ? ORDER BY preu, id";
        List<Producte> productes = new ArrayList<>();
        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, preuMax);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    productes.add(mapejar(rs));
                }
            }
        }
        return productes;
    }

    public Optional<Producte> cercarPerId(int id) throws SQLException {
        String sql = "SELECT id, nom, preu, estoc FROM Productes WHERE id = ?";
        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapejar(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int actualitzar(Producte p) throws SQLException {
        String sql = "UPDATE Productes SET nom = ?, preu = ?, estoc = ? WHERE id = ?";
        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setDouble(2, p.getPreu());
            ps.setInt(3, p.getEstoc());
            ps.setInt(4, p.getId());
            return ps.executeUpdate();
        }
    }

    public int eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Productes WHERE id = ?";
        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    private Producte mapejar(ResultSet rs) throws SQLException {
        return new Producte(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getDouble("preu"),
                rs.getInt("estoc"));
    }
}
