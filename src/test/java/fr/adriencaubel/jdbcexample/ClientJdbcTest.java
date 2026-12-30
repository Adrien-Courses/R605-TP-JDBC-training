package fr.adriencaubel.jdbcexample;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

/**
 * Tests de validation du TP. Ne pas modifier.
 *
 * Chaque étape est testée indépendamment des autres : les tests préparent et vérifient
 * les données avec leur propre SQL, jamais avec le code de l'étudiant.
 * Ils travaillent dans une base à part (jdbc-training-test) pour ne pas effacer
 * les données créées en lançant App.
 */
@TestMethodOrder(MethodOrderer.MethodName.class)
class ClientJdbcTest {

    private static final String URL_TEST =
            "jdbc:mysql://localhost:3312/jdbc-training-test?createDatabaseIfNotExist=true";

    private final ClientJdbc clientJdbc = new ClientJdbc();

    /** Connexion transmise au code de l'étudiant. */
    private Connection connexion;
    /** Connexion séparée, utilisée par les tests pour préparer et vérifier les données. */
    private Connection verification;

    private static Connection ouvrirConnexionDeTest() throws SQLException {
        return DriverManager.getConnection(URL_TEST, "root", "password");
    }

    @BeforeAll
    static void verifierQueLaBaseEstDemarree() {
        try (Connection c = ouvrirConnexionDeTest()) {
            // La base répond, les tests peuvent commencer.
        } catch (SQLException e) {
            fail("Base de données injoignable. Lancez `docker compose up`, attendez quelques secondes "
                    + "que MySQL démarre, puis relancez les tests.", e);
        }
    }

    @BeforeEach
    void preparer() throws SQLException {
        connexion = ouvrirConnexionDeTest();
        verification = ouvrirConnexionDeTest();
        executer("DROP TABLE IF EXISTS client");
    }

    @AfterEach
    void fermer() throws SQLException {
        if (connexion != null) connexion.close();
        if (verification != null) verification.close();
    }

    // ---------- Étape 1 : connexion ----------

    @Test
    @DisplayName("Étape 1 - la connexion est ouverte sur la base jdbc-training")
    void etape1_connexion() throws SQLException {
        try (Connection c = clientJdbc.ouvrirConnexion()) {
            assertNotNull(c, "ouvrirConnexion() a retourné null");
            assertTrue(c.isValid(2), "La connexion retournée est fermée ou invalide");
            assertEquals("jdbc-training", c.getCatalog(), "Connexion ouverte sur la mauvaise base");
        }
    }

    // ---------- Étape 2 : création de la table ----------

    @Test
    @DisplayName("Étape 2 - la table client existe")
    void etape2_a_tableExiste() throws SQLException {
        creerTableEtVerifierQuElleExiste();
    }

    @Test
    @DisplayName("Étape 2 - id est un entier, clé primaire, auto-incrémenté")
    void etape2_b_colonneId() throws SQLException {
        creerTableEtVerifierQuElleExiste();
        Colonne id = lireColonne("id");
        assertEquals("int", id.type(), "id doit être un entier (INT)");
        assertEquals("PRI", id.cle(), "id doit être la clé primaire");
        assertTrue(id.extra().contains("auto_increment"),
                "id doit être généré par la base : voir AUTO_INCREMENT");
    }

    @Test
    @DisplayName("Étape 2 - nom est un VARCHAR(50)")
    void etape2_c_colonneNom() throws SQLException {
        creerTableEtVerifierQuElleExiste();
        assertEquals("varchar(50)", lireColonne("nom").typeComplet(), "Mauvais type pour la colonne nom");
    }

    @Test
    @DisplayName("Étape 2 - age est un entier")
    void etape2_d_colonneAge() throws SQLException {
        creerTableEtVerifierQuElleExiste();
        String type = lireColonne("age").type();
        assertTrue(Set.of("tinyint", "smallint", "mediumint", "int", "bigint").contains(type),
                "age doit être un entier, type trouvé : " + type);
    }

    // ---------- Étape 3 : insertion ----------

    @Test
    @DisplayName("Étape 3 - le client est enregistré avec son nom et son âge")
    void etape3_a_insererUnClient() throws SQLException {
        creerTableDeReference();
        clientJdbc.inserer(connexion, "Alice", 30);

        List<Client> clients = lireClients();
        assertEquals(1, clients.size(), "Nombre de lignes dans la table après une insertion");
        assertEquals("Alice", clients.get(0).nom());
        assertEquals(30, clients.get(0).age());
        assertFalse(connexion.isClosed(), "inserer() ne doit pas fermer la connexion reçue");
    }

    @Test
    @DisplayName("Étape 3 - on peut insérer plusieurs clients")
    void etape3_b_insererPlusieursClients() throws SQLException {
        creerTableDeReference();
        clientJdbc.inserer(connexion, "Alice", 30);
        clientJdbc.inserer(connexion, "Bob", 45);

        assertEquals(2, lireClients().size(), "Nombre de lignes dans la table après deux insertions");
    }

    @Test
    @DisplayName("Étape 3 - un nom avec une apostrophe est accepté")
    void etape3_c_insererNomAvecApostrophe() throws SQLException {
        creerTableDeReference();
        try {
            clientJdbc.inserer(connexion, "O'Connor", 52);
        } catch (SQLException e) {
            fail("L'insertion de O'Connor a échoué. Utilisez un PreparedStatement avec des `?` "
                    + "plutôt que de concaténer les valeurs dans la requête.", e);
        }

        List<Client> clients = lireClients();
        assertEquals(1, clients.size(), "Nombre de lignes dans la table après une insertion");
        assertEquals("O'Connor", clients.get(0).nom());
    }

    // ---------- Étape 4 : lecture ----------

    @Test
    @DisplayName("Étape 4 - une table vide donne une liste vide")
    void etape4_a_listerTableVide() throws SQLException {
        creerTableDeReference();
        List<Client> clients = clientJdbc.lister(connexion);
        assertNotNull(clients, "lister() doit retourner une liste vide, pas null");
        assertTrue(clients.isEmpty(), "La table est vide, la liste devrait l'être aussi : " + clients);
    }

    @Test
    @DisplayName("Étape 4 - tous les clients de la table sont retournés")
    void etape4_b_listerTousLesClients() throws SQLException {
        creerTableDeReference();
        executer("INSERT INTO client (id, nom, age) VALUES (7, 'Alice', 30), (12, 'Bob', 45)");

        List<Client> clients = clientJdbc.lister(connexion);
        assertNotNull(clients, "lister() a retourné null");
        assertEquals(2, clients.size(), "Nombre de clients retournés");
        assertEquals(Set.of(new Client(7, "Alice", 30), new Client(12, "Bob", 45)), new HashSet<>(clients));
        assertFalse(connexion.isClosed(), "lister() ne doit pas fermer la connexion reçue");
    }

    // ---------- Outils des tests ----------

    private record Colonne(String type, String typeComplet, String cle, String extra) {
    }

    private void executer(String sql) throws SQLException {
        try (Statement st = verification.createStatement()) {
            st.executeUpdate(sql);
        }
    }

    private void creerTableDeReference() throws SQLException {
        executer("CREATE TABLE client (id INT AUTO_INCREMENT PRIMARY KEY, nom VARCHAR(50), age INT)");
    }

    private void creerTableEtVerifierQuElleExiste() throws SQLException {
        clientJdbc.creerTable(connexion);
        assertFalse(connexion.isClosed(), "creerTable() ne doit pas fermer la connexion reçue");
        try (Statement st = verification.createStatement();
             ResultSet rs = st.executeQuery("SHOW TABLES LIKE 'client'")) {
            assertTrue(rs.next(), "La table client n'existe pas (attention, le nom est sensible à la casse)");
        }
    }

    private Colonne lireColonne(String nom) throws SQLException {
        String sql = "SELECT DATA_TYPE, COLUMN_TYPE, COLUMN_KEY, EXTRA FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'client' AND COLUMN_NAME = '" + nom + "'";
        try (Statement st = verification.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            assertTrue(rs.next(), "La colonne " + nom + " n'existe pas dans la table client");
            return new Colonne(rs.getString(1).toLowerCase(), rs.getString(2).toLowerCase(),
                    rs.getString(3), rs.getString(4).toLowerCase());
        }
    }

    private List<Client> lireClients() throws SQLException {
        try (Statement st = verification.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, nom, age FROM client ORDER BY id")) {
            List<Client> clients = new ArrayList<>();
            while (rs.next()) {
                clients.add(new Client(rs.getInt("id"), rs.getString("nom"), rs.getInt("age")));
            }
            return clients;
        }
    }
}
