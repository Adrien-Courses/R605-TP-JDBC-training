package fr.adriencaubel.jdbcexample;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Classe à compléter : une méthode par consigne du TP.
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
        throw new UnsupportedOperationException("Étape 1 à compléter : ouvrirConnexion()");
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
        throw new UnsupportedOperationException("Étape 2 à compléter : creerTable()");
    }

    /**
     * Étape 3 : insérer un client. Son id est généré par la base.
     * Le nom peut contenir n'importe quel caractère, y compris une apostrophe.
     */
    public void inserer(Connection c, String nom, int age) throws SQLException {
        throw new UnsupportedOperationException("Étape 3 à compléter : inserer()");
    }

    /**
     * Étape 4 : retourner tous les clients de la table (liste vide s'il n'y en a aucun).
     */
    public List<Client> lister(Connection c) throws SQLException {
        throw new UnsupportedOperationException("Étape 4 à compléter : lister()");
    }
}
