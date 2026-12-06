package sn.isi.biblio.service;

import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.LoanDaoImpl;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.dao.StudentDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.util.List;
import java.util.Optional;

public class StudentService {

    private final StudentDao studentDao;
    private final LoanDao loanDao;

    public StudentService() {
        this.studentDao = new StudentDaoImpl();
        this.loanDao = new LoanDaoImpl();
    }

    public Student createStudent(
            String studentNumber,
            String lastName,
            String firstName,
            String email,
            String program,
            String level
    ) {
        validateStudentFields(studentNumber, lastName, firstName, email, level);

        String cleanNumber = studentNumber.trim();
        String cleanEmail = email.trim();

        if (studentDao.findByStudentNumber(cleanNumber).isPresent()) {
            throw new BusinessRuleException("Ce matricule existe déjà : " + cleanNumber);
        }
        if (studentDao.findByEmail(cleanEmail).isPresent()) {
            throw new BusinessRuleException("Cet email existe déjà : " + cleanEmail);
        }

        String cleanProgram = program != null && !program.trim().isEmpty() ? program.trim() : null;
        Student student = new Student(
                0,
                cleanNumber,
                lastName.trim(),
                firstName.trim(),
                cleanEmail,
                cleanProgram,
                level.trim().toUpperCase()
        );
        return studentDao.save(student);
    }

    public Student updateStudent(
            int id,
            String studentNumber,
            String lastName,
            String firstName,
            String email,
            String program,
            String level
    ) {
        Student existing = getById(id);
        validateStudentFields(studentNumber, lastName, firstName, email, level);

        String cleanNumber = studentNumber.trim();
        String cleanEmail = email.trim();

        Optional<Student> byNumber = studentDao.findByStudentNumber(cleanNumber);
        if (byNumber.isPresent() && byNumber.get().getId() != id) {
            throw new BusinessRuleException("Un autre étudiant possède déjà ce matricule : " + cleanNumber);
        }

        Optional<Student> byEmail = studentDao.findByEmail(cleanEmail);
        if (byEmail.isPresent() && byEmail.get().getId() != id) {
            throw new BusinessRuleException("Un autre étudiant utilise déjà cet email : " + cleanEmail);
        }

        existing.setStudentNumber(cleanNumber);
        existing.setLastName(lastName.trim());
        existing.setFirstName(firstName.trim());
        existing.setEmail(cleanEmail);
        existing.setProgram(program != null && !program.trim().isEmpty() ? program.trim() : null);
        existing.setLevel(level.trim().toUpperCase());

        studentDao.update(existing);
        return existing;
    }

    public void deleteStudent(int id) {
        getById(id);

        if (studentDao.hasActiveLoans(id)) {
            throw new BusinessRuleException("Suppression refusée : cet étudiant a des emprunts en cours.");
        }
        if (studentDao.hasLoans(id)) {
            throw new BusinessRuleException("Suppression refusée : cet étudiant a un historique d'emprunts.");
        }

        if (!studentDao.deleteById(id)) {
            throw new BusinessRuleException("Impossible de supprimer l'étudiant.");
        }
    }

    public Student getById(int id) {
        return studentDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Étudiant introuvable (ID : " + id + ")."));
    }

    public List<Student> listAll() {
        return studentDao.findAll();
    }

    public Optional<Student> searchByStudentNumber(String studentNumber) {
        if (studentNumber == null || studentNumber.trim().isEmpty()) {
            throw new BusinessRuleException("Veuillez saisir un matricule.");
        }
        return studentDao.findByStudentNumber(studentNumber.trim());
    }

    public List<Student> searchByName(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new BusinessRuleException("Veuillez saisir un nom.");
        }
        return studentDao.findByName(keyword.trim());
    }

    public List<Loan> getLoanHistory(int studentId) {
        getById(studentId);
        return loanDao.findByStudentId(studentId);
    }

    private void validateStudentFields(String studentNumber, String lastName, String firstName, String email, String level) {
        if (studentNumber == null || studentNumber.trim().isEmpty()) {
            throw new BusinessRuleException("Le matricule est obligatoire.");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new BusinessRuleException("Le nom est obligatoire.");
        }
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new BusinessRuleException("Le prénom est obligatoire.");
        }
        if (email == null || !email.contains("@")) {
            throw new BusinessRuleException("L'email est invalide.");
        }
        if (level == null) {
            throw new BusinessRuleException("Le niveau est obligatoire (L1, L2, L3, M1 ou M2).");
        }
        String lvl = level.trim().toUpperCase();
        if (!lvl.equals("L1") && !lvl.equals("L2") && !lvl.equals("L3") && !lvl.equals("M1") && !lvl.equals("M2")) {
            throw new BusinessRuleException("Niveau invalide (attendu : L1, L2, L3, M1 ou M2).");
        }
    }
}
