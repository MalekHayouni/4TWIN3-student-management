package tn.esprit.studentmanagement.controllers;

import lombok.AllArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.bind.annotation.*;
import tn.esprit.studentmanagement.entities.Student;
import tn.esprit.studentmanagement.services.IStudentService;

import java.util.List;

@RestController
@RequestMapping("/students")
@CrossOrigin(origins = "http://localhost:4200")
@AllArgsConstructor
public class StudentController {
    private static final Logger logger = LogManager.getLogger(StudentController.class);

    IStudentService studentService;

    @GetMapping("/getAllStudents")
    public List<Student> getAllStudents() {
        logger.info("Début de la récupération de tous les étudiants");
        logger.debug("Appel du service pour récupérer la liste complète des étudiants");
        try {
            List<Student> students = studentService.getAllStudents();
            logger.info("Récupération réussie de {} étudiant(s)", students.size());
            logger.debug("Liste des étudiants récupérée: {}", students);
            return students;
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération de tous les étudiants", e);
            throw e;
        }
    }

    @GetMapping("/getStudent/{id}")
    public Student getStudent(@PathVariable Long id) {
        logger.info("Récupération de l'étudiant avec l'ID: {}", id);
        logger.debug("Validation de l'ID de l'étudiant: {}", id);
        try {
            Student student = studentService.getStudentById(id);
            if (student != null) {
                logger.info("Étudiant trouvé avec l'ID {}: {} {}", id, student.getFirstName(), student.getLastName());
                logger.debug("Détails de l'étudiant: {}", student);
            } else {
                logger.warn("Aucun étudiant trouvé avec l'ID: {}", id);
            }
            return student;
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération de l'étudiant avec l'ID: {}", id, e);
            throw e;
        }
    }

    @PostMapping("/createStudent")
    public Student createStudent(@RequestBody Student student) {
        logger.info("Création d'un nouvel étudiant: {} {}", student.getFirstName(), student.getLastName());
        logger.debug("Données de l'étudiant à créer: {}", student);
        try {
            Student createdStudent = studentService.saveStudent(student);
            logger.info("Étudiant créé avec succès avec l'ID: {}", createdStudent.getIdStudent());
            logger.debug("Étudiant créé: {}", createdStudent);
            return createdStudent;
        } catch (Exception e) {
            logger.error("Erreur lors de la création de l'étudiant: {} {}", student.getFirstName(), student.getLastName(), e);
            throw e;
        }
    }

    @PutMapping("/updateStudent")
    public Student updateStudent(@RequestBody Student student) {
        logger.info("Mise à jour de l'étudiant avec l'ID: {}", student.getIdStudent());
        logger.debug("Nouvelles données de l'étudiant: {}", student);
        try {
            Student updatedStudent = studentService.saveStudent(student);
            logger.info("Étudiant mis à jour avec succès: {} {}", updatedStudent.getFirstName(), updatedStudent.getLastName());
            logger.debug("Étudiant après mise à jour: {}", updatedStudent);
            return updatedStudent;
        } catch (Exception e) {
            logger.error("Erreur lors de la mise à jour de l'étudiant avec l'ID: {}", student.getIdStudent(), e);
            throw e;
        }
    }

    @DeleteMapping("/deleteStudent/{id}")
    public void deleteStudent(@PathVariable Long id) {
        logger.info("Suppression de l'étudiant avec l'ID: {}", id);
        logger.debug("Début du processus de suppression pour l'ID: {}", id);
        try {
            studentService.deleteStudent(id);
            logger.info("Étudiant avec l'ID {} supprimé avec succès", id);
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression de l'étudiant avec l'ID: {}", id, e);
            throw e;
        }
    }
}
