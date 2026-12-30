package fr.adriencaubel.jdbcexample;

import java.sql.Connection;
import java.sql.SQLException;

/** Enchaîne les étapes du TP. Fourni : le code à compléter est dans ClientJdbc. */
public class App {
    public static void main(String[] args) throws SQLException {
        ClientJdbc clientJdbc = new ClientJdbc();

        try (Connection connexion = clientJdbc.ouvrirConnexion()) {
            clientJdbc.creerTable(connexion);
            clientJdbc.inserer(connexion, "Alice", 30);
            clientJdbc.lister(connexion).forEach(System.out::println);
        }
    }
}
