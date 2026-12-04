
package sn.isi.biblio;

import sn.isi.biblio.config.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            System.out.println("==================================");
            System.out.println("  CONNEXION REUSSIE A POSTGRESQL");
            System.out.println("==================================");

            afficherTables(connection);

        } catch (SQLException | RuntimeException e) {

            System.out.println("Echec de la connexion !");
            System.out.println(e.getMessage());
        }
    }

    // Afficher les tables de la base de données
    public static void afficherTables(Connection connection)
            throws SQLException {

        DatabaseMetaData metadata = connection.getMetaData();

        List<String> tables = new ArrayList<>();

        try (ResultSet result = metadata.getTables(
                null,
                "public",
                "%",
                new String[]{"TABLE"})) {

            while (result.next()) {
                tables.add(result.getString("TABLE_NAME"));
            }
        }

        Collections.sort(tables);

        System.out.println("\n===== TABLES DE LA BASE =====");

        if (tables.isEmpty()) {
            System.out.println("Aucune table trouvee.");
            return;
        }

        for (String table : tables) {
            System.out.println("- " + table);
        }

        // Afficher les données de chaque table
        for (String table : tables) {
            afficherDonnees(connection, table);
        }
    }

    // Afficher les données d'une table
    public static void afficherDonnees(
            Connection connection,
            String table) throws SQLException {

        String sql = "SELECT * FROM \""
                + table.replace("\"", "\"\"") + "\"";

        System.out.println("\n==================================");
        System.out.println("TABLE : " + table.toUpperCase());
        System.out.println("==================================");

        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {

            ResultSetMetaData metadata = result.getMetaData();

            int nombreColonnes = metadata.getColumnCount();
            int nombreLignes = 0;

            while (result.next()) {

                nombreLignes++;

                System.out.println("\nEnregistrement " + nombreLignes);

                for (int i = 1; i <= nombreColonnes; i++) {

                    String colonne = metadata.getColumnName(i);
                    Object valeur = result.getObject(i);

                    System.out.println(
                            colonne + " : "
                                    + (valeur == null ? "NULL" : valeur)
                    );
                }
            }

            if (nombreLignes == 0) {
                System.out.println("Aucune donnee dans cette table.");
            }

            System.out.println(
                    "\nNombre total d'enregistrements : "
                            + nombreLignes
            );
        }
    }
}
