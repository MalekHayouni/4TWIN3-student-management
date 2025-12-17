package tn.esprit.studentmanagement.services;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tn.esprit.studentmanagement.entities.Student;
import tn.esprit.studentmanagement.repositories.StudentRepository;

import java.util.List;

@Service
public class StudentService implements IStudentService {
    private static final Logger logger = LogManager.getLogger(StudentService.class);

    @Autowired
    private StudentRepository studentRepository;

    public List<Student> getAllStudents() {
        logger.debug("Accès au repository pour récupérer tous les étudiants");
        try {
            List<Student> students = studentRepository.findAll();
            logger.info("Récupération de {} étudiant(s) depuis la base de données", students.size());
            logger.debug("Étudiants récupérés: {}", students);
            return students;
        } catch (Exception e) {
            logger.error("Erreur lors de l'accès à la base de données pour récupérer tous les étudiants", e);
            throw e;
        }
    }

    public Student getStudentById(Long id) {
        logger.debug("Recherche de l'étudiant avec l'ID: {} dans la base de données", id);
        try {
            Student student = studentRepository.findById(id).orElse(null);
            if (student != null) {
                logger.info("Étudiant trouvé dans la base de données - ID: {}, Nom: {} {}", id, student.getFirstName(), student.getLastName());
                logger.debug("Détails complets de l'étudiant: {}", student);
            } else {
                logger.warn("Aucun étudiant trouvé dans la base de données avec l'ID: {}", id);
            }
            return student;
        } catch (Exception e) {
            logger.error("Erreur lors de la recherche de l'étudiant avec l'ID: {}", id, e);
            throw e;
        }
    }

    public Student saveStudent(Student student) {
        if (student.getIdStudent() == null) {
            logger.info("Sauvegarde d'un nouvel étudiant: {} {}", student.getFirstName(), student.getLastName());
            logger.debug("Données du nouvel étudiant: {}", student);
        } else {
            logger.info("Mise à jour de l'étudiant existant - ID: {}, Nom: {} {}", student.getIdStudent(), student.getFirstName(), student.getLastName());
            logger.debug("Données pour la mise à jour: {}", student);
        }

        try {
            Student savedStudent = studentRepository.save(student);
            logger.info("Étudiant sauvegardé avec succès - ID: {}, Nom: {} {}", savedStudent.getIdStudent(), savedStudent.getFirstName(), savedStudent.getLastName());
            logger.debug("Étudiant sauvegardé: {}", savedStudent);
            return savedStudent;
        } catch (Exception e) {
            logger.error("Erreur lors de la sauvegarde de l'étudiant: {}", student, e);
            throw e;
        }
    }

    public void deleteStudent(Long id) {
        logger.info("Suppression de l'étudiant avec l'ID: {}", id);
        logger.debug("Vérification de l'existence de l'étudiant avant suppression");
        try {
            if (studentRepository.existsById(id)) {
                studentRepository.deleteById(id);
                logger.info("Étudiant avec l'ID {} supprimé de la base de données avec succès", id);
            } else {
                logger.warn("Tentative de suppression d'un étudiant inexistant - ID: {}", id);
            }
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression de l'étudiant avec l'ID: {}", id, e);
            throw e;
        }
    }

}
