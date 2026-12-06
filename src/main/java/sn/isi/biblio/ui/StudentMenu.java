package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;
import sn.isi.biblio.service.StudentService;

import java.util.List;
import java.util.Optional;

public class StudentMenu {

    private final StudentService studentService;
    private final ConsoleInput input;

    public StudentMenu(StudentService studentService, ConsoleInput input) {
        this.studentService = studentService;
        this.input = input;
    }

    public void show() {
        while (true) {
            System.out.println("\n--- MODULE 4 : ÉTUDIANTS ---");
            System.out.println("1. Lister les étudiants");
            System.out.println("2. Ajouter un étudiant");
            System.out.println("3. Modifier un étudiant");
            System.out.println("4. Supprimer un étudiant");
            System.out.println("5. Rechercher un étudiant (matricule ou nom)");
            System.out.println("6. Historique des emprunts d'un étudiant");
            System.out.println("0. Retour");

            int choice = input.readInt("Votre choix : ");
            if (choice == 0) {
                return;
            }

            try {
                switch (choice) {
                    case 1:
                        displayStudents(studentService.listAll());
                        break;
                    case 2:
                        createStudent();
                        break;
                    case 3:
                        updateStudent();
                        break;
                    case 4:
                        deleteStudent();
                        break;
                    case 5:
                        searchStudents();
                        break;
                    case 6:
                        showLoanHistory();
                        break;
                    default:
                        System.out.println("Choix invalide.");
                }
            } catch (BusinessRuleException | DaoException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    private void displayStudents(List<Student> students) {
        if (students.isEmpty()) {
            System.out.println("Aucun étudiant trouvé.");
            return;
        }
        System.out.println("\nID | Matricule | Nom complet | Email | Filière | Niveau");
        System.out.println("------------------------------------------------------------------");
        for (Student s : students) {
            System.out.println(s.getId()
                    + " | " + s.getStudentNumber()
                    + " | " + s.getFirstName() + " " + s.getLastName()
                    + " | " + s.getEmail()
                    + " | " + (s.getProgram() != null ? s.getProgram() : "-")
                    + " | " + s.getLevel());
        }
    }

    private void createStudent() {
        String number = input.readRequiredString("Matricule : ");
        String lastName = input.readRequiredString("Nom : ");
        String firstName = input.readRequiredString("Prénom : ");
        String email = input.readRequiredString("Email : ");
        String program = input.readOptionalString("Filière (optionnel) : ");
        String level = input.readRequiredString("Niveau (L1, L2, L3, M1, M2) : ");

        Student created = studentService.createStudent(number, lastName, firstName, email, program, level);
        System.out.println("Étudiant ajouté (ID : " + created.getId() + ").");
    }

    private void updateStudent() {
        displayStudents(studentService.listAll());
        int id = input.readInt("ID de l'étudiant à modifier : ");
        Student existing = studentService.getById(id);

        String number = input.readStringOrKeep("Matricule", existing.getStudentNumber());
        String lastName = input.readStringOrKeep("Nom", existing.getLastName());
        String firstName = input.readStringOrKeep("Prénom", existing.getFirstName());
        String email = input.readStringOrKeep("Email", existing.getEmail());
        String program = input.readStringOrKeep("Filière", existing.getProgram());
        String level = input.readStringOrKeep("Niveau", existing.getLevel());

        studentService.updateStudent(id, number, lastName, firstName, email, program, level);
        System.out.println("Étudiant modifié.");
    }

    private void deleteStudent() {
        displayStudents(studentService.listAll());
        int id = input.readInt("ID de l'étudiant à supprimer : ");
        studentService.deleteStudent(id);
        System.out.println("Étudiant supprimé.");
    }

    private void searchStudents() {
        System.out.println("1. Par matricule | 2. Par nom");
        int mode = input.readInt("Votre choix : ");
        if (mode == 1) {
            Optional<Student> found = studentService.searchByStudentNumber(
                    input.readRequiredString("Matricule : ")
            );
            if (found.isPresent()) {
                displayStudents(List.of(found.get()));
            } else {
                System.out.println("Aucun étudiant trouvé.");
            }
        } else if (mode == 2) {
            displayStudents(studentService.searchByName(input.readRequiredString("Nom ou prénom : ")));
        } else {
            System.out.println("Critère invalide.");
        }
    }

    private void showLoanHistory() {
        int studentId = input.readInt("ID de l'étudiant : ");
        List<Loan> history = studentService.getLoanHistory(studentId);
        if (history.isEmpty()) {
            System.out.println("Aucun emprunt pour cet étudiant.");
            return;
        }
        for (Loan l : history) {
            String retour = l.getReturnDate() != null ? l.getReturnDate().toString() : "En cours";
            System.out.println("Emprunt #" + l.getId()
                    + " | " + l.getBook().getTitle()
                    + " | Emprunt : " + l.getLoanDate()
                    + " | Échéance : " + l.getDueDate()
                    + " | Retour : " + retour
                    + " | Pénalité : " + l.getPenalty() + " FCFA");
        }
    }
}
