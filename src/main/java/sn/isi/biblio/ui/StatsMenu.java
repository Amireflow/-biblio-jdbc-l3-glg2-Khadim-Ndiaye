package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.service.StatsService;

import java.util.Map;

public class StatsMenu {

    private final StatsService statsService;
    private final ConsoleInput input;

    public StatsMenu(StatsService statsService, ConsoleInput input) {
        this.statsService = statsService;
        this.input = input;
    }

    public void show() {
        while (true) {
            System.out.println("\n--- MODULE 6 : STATISTIQUES ---");
            System.out.println("1. Top 5 des livres les plus empruntés");
            System.out.println("2. Nombre d'emprunts par catégorie");
            System.out.println("3. Top 5 des étudiants les plus actifs");
            System.out.println("4. Taux d'occupation du fonds");
            System.out.println("5. Tout afficher");
            System.out.println("0. Retour");

            int choice = input.readInt("Votre choix : ");
            if (choice == 0) {
                return;
            }

            try {
                switch (choice) {
                    case 1:
                        printStatsMap("Top 5 des livres les plus empruntés", statsService.getTop5BorrowedBooks());
                        break;
                    case 2:
                        printStatsMap("Nombre d'emprunts par catégorie", statsService.getLoansByCategory());
                        break;
                    case 3:
                        printStatsMap("Top 5 des étudiants les plus actifs", statsService.getTop5ActiveStudents());
                        break;
                    case 4:
                        showOccupancyRate();
                        break;
                    case 5:
                        printStatsMap("Top 5 des livres les plus empruntés", statsService.getTop5BorrowedBooks());
                        printStatsMap("Nombre d'emprunts par catégorie", statsService.getLoansByCategory());
                        printStatsMap("Top 5 des étudiants les plus actifs", statsService.getTop5ActiveStudents());
                        showOccupancyRate();
                        break;
                    default:
                        System.out.println("Choix invalide.");
                }
            } catch (BusinessRuleException | DaoException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    private void printStatsMap(String title, Map<String, Integer> data) {
        System.out.println("\n=== " + title + " ===");
        if (data.isEmpty()) {
            System.out.println("Aucune donnée.");
            return;
        }
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            System.out.println("- " + entry.getKey() + " : " + entry.getValue() + " emprunt(s)");
        }
    }

    private void showOccupancyRate() {
        double rate = statsService.getOccupancyRate();
        System.out.println("\n=== Taux d'occupation du fonds ===");
        System.out.printf("Taux d'occupation : %.2f %%%n", rate);
    }
}
