package fr.adriencaubel.jdbcexample;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Correction du TP : une méthode par consigne.
 *
 * Ne modifiez pas les signatures, les tests en dépendent.
 * Les méthodes qui reçoivent une Connection doivent l'utiliser et ne pas la fermer :
 * c'est l'appelant qui s'en charge.
 */
public class ClientJdbc {

    private static final String URL = "jdbc:mysql://localhost:3312/jdbc-training";
    private static final String USER = "root";
    private static final String PASSWORD = "password";

    /**
     * Étape 1 : ouvrir et retourner une connexion à la base de données.
     */
    public Connection ouvrirConnexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Étape 2 : créer la table client.
     * <ul>
     *   <li>id : entier, clé primaire, généré automatiquement par la base</li>
     *   <li>nom : VARCHAR(50)</li>
     *   <li>age : entier</li>
     * </ul>
     * Pour pouvoir relancer App plusieurs fois, pensez au cas où la table existe déjà.
     */
    public void creerTable(Connection c) throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS client (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nom VARCHAR(50),
                    age INT
                )
                """;
        try (Statement stmt = c.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }

    /**
     * Étape 3 : insérer un client. Son id est généré par la base.
     * Le nom peut contenir n'importe quel caractère, y compris une apostrophe.
     */
    public void inserer(Connection c, String nom, int age) throws SQLException {
        String sql = "INSERT INTO client (nom, age) VALUES (?, ?)";
        try (PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, nom);
            stmt.setInt(2, age);
            stmt.executeUpdate();
        }
    }

    /**
     * Étape 4 : retourner tous les clients de la table (liste vide s'il n'y en a aucun).
     */
    public List<Client> lister(Connection c) throws SQLException {
        String sql = "SELECT id, nom, age FROM client";
        List<Client> clients = new ArrayList<>();
        try (Statement stmt = c.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                clients.add(new Client(rs.getInt("id"), rs.getString("nom"), rs.getInt("age")));
            }
        }
        return clients;
    }
}
