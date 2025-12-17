package tn.esprit.studentmanagement.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.studentmanagement.entities.Student;
import tn.esprit.studentmanagement.entities.Department;
import tn.esprit.studentmanagement.repositories.StudentRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Classe de tests unitaires pour StudentService
 * Tests avec JUnit 5 et Mockito
 * Module: Student
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires - StudentService")
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    private Student student1;
    private Student student2;
    private Student student3;
    private Department department;

    @BeforeEach
    void setUp() {
        // Initialisation du département
        department = new Department();
        department.setIdDepartment(1L);
        department.setName("Computer Science");

        // Initialisation des étudiants de test
        student1 = new Student();
        student1.setIdStudent(1L);
        student1.setFirstName("Ahmed");
        student1.setLastName("Ben Ali");
        student1.setEmail("ahmed.benali@esprit.tn");
        student1.setPhone("+216 98 123 456");
        student1.setDateOfBirth(LocalDate.of(2000, 5, 15));
        student1.setAddress("Tunis, Tunisia");
        student1.setDepartment(department);

        student2 = new Student();
        student2.setIdStudent(2L);
        student2.setFirstName("Fatma");
        student2.setLastName("Trabelsi");
        student2.setEmail("fatma.trabelsi@esprit.tn");
        student2.setPhone("+216 22 987 654");
        student2.setDateOfBirth(LocalDate.of(2001, 8, 20));
        student2.setAddress("Sfax, Tunisia");
        student2.setDepartment(department);

        student3 = new Student();
        student3.setIdStudent(3L);
        student3.setFirstName("Mohamed");
        student3.setLastName("Jlassi");
        student3.setEmail("mohamed.jlassi@esprit.tn");
        student3.setPhone("+216 55 333 777");
        student3.setDateOfBirth(LocalDate.of(1999, 12, 10));
        student3.setAddress("Sousse, Tunisia");
        student3.setDepartment(department);
    }

    // ========== Tests pour getAllStudents() ==========

    @Test
    @DisplayName("Test getAllStudents - Retourne une liste d'étudiants")
    void testGetAllStudents_ReturnsStudentList() {
        // Arrange
        List<Student> expectedStudents = Arrays.asList(student1, student2, student3);
        when(studentRepository.findAll()).thenReturn(expectedStudents);

        // Act
        List<Student> actualStudents = studentService.getAllStudents();

        // Assert
        assertNotNull(actualStudents, "La liste ne doit pas être nulle");
        assertEquals(3, actualStudents.size(), "La liste doit contenir 3 étudiants");
        assertEquals(expectedStudents, actualStudents, "Les listes doivent être identiques");
        verify(studentRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Test getAllStudents - Liste vide")
    void testGetAllStudents_ReturnsEmptyList() {
        // Arrange
        when(studentRepository.findAll()).thenReturn(new ArrayList<>());

        // Act
        List<Student> actualStudents = studentService.getAllStudents();

        // Assert
        assertNotNull(actualStudents, "La liste ne doit pas être nulle");
        assertTrue(actualStudents.isEmpty(), "La liste doit être vide");
        assertEquals(0, actualStudents.size(), "La taille de la liste doit être 0");
        verify(studentRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Test getAllStudents - Vérification du contenu")
    void testGetAllStudents_VerifyContent() {
        // Arrange
        List<Student> expectedStudents = Arrays.asList(student1, student2);
        when(studentRepository.findAll()).thenReturn(expectedStudents);

        // Act
        List<Student> actualStudents = studentService.getAllStudents();

        // Assert
        assertEquals(2, actualStudents.size());
        assertEquals("Ahmed", actualStudents.get(0).getFirstName());
        assertEquals("Fatma", actualStudents.get(1).getFirstName());
        verify(studentRepository).findAll();
    }

    // ========== Tests pour getStudentById() ==========

    @Test
    @DisplayName("Test getStudentById - Étudiant trouvé")
    void testGetStudentById_StudentExists() {
        // Arrange
        Long studentId = 1L;
        when(studentRepository.findById(studentId)).thenReturn(Optional.of(student1));

        // Act
        Student foundStudent = studentService.getStudentById(studentId);

        // Assert
        assertNotNull(foundStudent, "L'étudiant trouvé ne doit pas être null");
        assertEquals(studentId, foundStudent.getIdStudent(), "L'ID doit correspondre");
        assertEquals("Ahmed", foundStudent.getFirstName(), "Le prénom doit être Ahmed");
        assertEquals("Ben Ali", foundStudent.getLastName(), "Le nom doit être Ben Ali");
        assertEquals("ahmed.benali@esprit.tn", foundStudent.getEmail(), "L'email doit correspondre");
        verify(studentRepository, times(1)).findById(studentId);
    }

    @Test
    @DisplayName("Test getStudentById - Étudiant non trouvé")
    void testGetStudentById_StudentNotFound() {
        // Arrange
        Long nonExistentId = 999L;
        when(studentRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // Act
        Student foundStudent = studentService.getStudentById(nonExistentId);

        // Assert
        assertNull(foundStudent, "L'étudiant doit être null quand non trouvé");
        verify(studentRepository, times(1)).findById(nonExistentId);
    }

    @Test
    @DisplayName("Test getStudentById - Avec ID null")
    void testGetStudentById_WithNullId() {
        // Arrange
        when(studentRepository.findById(null)).thenReturn(Optional.empty());

        // Act
        Student foundStudent = studentService.getStudentById(null);

        // Assert
        assertNull(foundStudent, "L'étudiant doit être null avec un ID null");
        verify(studentRepository, times(1)).findById(null);
    }

    @Test
    @DisplayName("Test getStudentById - Vérification des attributs complets")
    void testGetStudentById_VerifyAllAttributes() {
        // Arrange
        when(studentRepository.findById(2L)).thenReturn(Optional.of(student2));

        // Act
        Student foundStudent = studentService.getStudentById(2L);

        // Assert
        assertAll("Vérification de tous les attributs de l'étudiant",
            () -> assertEquals(2L, foundStudent.getIdStudent()),
            () -> assertEquals("Fatma", foundStudent.getFirstName()),
            () -> assertEquals("Trabelsi", foundStudent.getLastName()),
            () -> assertEquals("fatma.trabelsi@esprit.tn", foundStudent.getEmail()),
            () -> assertEquals("+216 22 987 654", foundStudent.getPhone()),
            () -> assertEquals(LocalDate.of(2001, 8, 20), foundStudent.getDateOfBirth()),
            () -> assertEquals("Sfax, Tunisia", foundStudent.getAddress()),
            () -> assertNotNull(foundStudent.getDepartment())
        );
        verify(studentRepository).findById(2L);
    }

    // ========== Tests pour saveStudent() ==========

    @Test
    @DisplayName("Test saveStudent - Création d'un nouvel étudiant")
    void testSaveStudent_CreateNewStudent() {
        // Arrange
        Student newStudent = new Student();
        newStudent.setFirstName("Sami");
        newStudent.setLastName("Gharbi");
        newStudent.setEmail("sami.gharbi@esprit.tn");

        Student savedStudent = new Student();
        savedStudent.setIdStudent(4L);
        savedStudent.setFirstName("Sami");
        savedStudent.setLastName("Gharbi");
        savedStudent.setEmail("sami.gharbi@esprit.tn");

        when(studentRepository.save(any(Student.class))).thenReturn(savedStudent);

        // Act
        Student result = studentService.saveStudent(newStudent);

        // Assert
        assertNotNull(result, "L'étudiant sauvegardé ne doit pas être null");
        assertNotNull(result.getIdStudent(), "L'ID doit être généré");
        assertEquals(4L, result.getIdStudent(), "L'ID doit être 4");
        assertEquals("Sami", result.getFirstName(), "Le prénom doit correspondre");
        assertEquals("Gharbi", result.getLastName(), "Le nom doit correspondre");
        verify(studentRepository, times(1)).save(any(Student.class));
    }

    @Test
    @DisplayName("Test saveStudent - Mise à jour d'un étudiant existant")
    void testSaveStudent_UpdateExistingStudent() {
        // Arrange
        student1.setEmail("ahmed.updated@esprit.tn");
        student1.setPhone("+216 99 999 999");

        when(studentRepository.save(student1)).thenReturn(student1);

        // Act
        Student updatedStudent = studentService.saveStudent(student1);

        // Assert
        assertNotNull(updatedStudent);
        assertEquals(1L, updatedStudent.getIdStudent(), "L'ID doit rester le même");
        assertEquals("ahmed.updated@esprit.tn", updatedStudent.getEmail(), "L'email doit être mis à jour");
        assertEquals("+216 99 999 999", updatedStudent.getPhone(), "Le téléphone doit être mis à jour");
        verify(studentRepository, times(1)).save(student1);
    }

    @Test
    @DisplayName("Test saveStudent - Vérification de l'appel au repository")
    void testSaveStudent_VerifyRepositoryCall() {
        // Arrange
        when(studentRepository.save(any(Student.class))).thenReturn(student3);

        // Act
        studentService.saveStudent(student3);

        // Assert
        verify(studentRepository, times(1)).save(student3);
        verify(studentRepository, times(1)).save(any(Student.class));
    }

    @Test
    @DisplayName("Test saveStudent - Étudiant avec tous les champs")
    void testSaveStudent_WithAllFields() {
        // Arrange
        Student completeStudent = new Student();
        completeStudent.setFirstName("Karim");
        completeStudent.setLastName("Mezni");
        completeStudent.setEmail("karim.mezni@esprit.tn");
        completeStudent.setPhone("+216 20 111 222");
        completeStudent.setDateOfBirth(LocalDate.of(2002, 3, 25));
        completeStudent.setAddress("Ariana, Tunisia");
        completeStudent.setDepartment(department);

        when(studentRepository.save(any(Student.class))).thenReturn(completeStudent);

        // Act
        Student savedStudent = studentService.saveStudent(completeStudent);

        // Assert
        assertNotNull(savedStudent);
        assertEquals("Karim", savedStudent.getFirstName());
        assertEquals("Mezni", savedStudent.getLastName());
        assertEquals("karim.mezni@esprit.tn", savedStudent.getEmail());
        assertEquals("+216 20 111 222", savedStudent.getPhone());
        assertEquals(LocalDate.of(2002, 3, 25), savedStudent.getDateOfBirth());
        assertEquals("Ariana, Tunisia", savedStudent.getAddress());
        assertNotNull(savedStudent.getDepartment());
        verify(studentRepository).save(completeStudent);
    }

    // ========== Tests pour deleteStudent() ==========

    @Test
    @DisplayName("Test deleteStudent - Suppression réussie")
    void testDeleteStudent_SuccessfulDeletion() {
        // Arrange
        Long studentId = 1L;
        when(studentRepository.existsById(studentId)).thenReturn(true);
        doNothing().when(studentRepository).deleteById(studentId);

        // Act
        studentService.deleteStudent(studentId);

        // Assert
        verify(studentRepository, times(1)).existsById(studentId);
        verify(studentRepository, times(1)).deleteById(studentId);
    }

    @Test
    @DisplayName("Test deleteStudent - Étudiant inexistant")
    void testDeleteStudent_StudentNotFound() {
        // Arrange
        Long nonExistentId = 999L;
        when(studentRepository.existsById(nonExistentId)).thenReturn(false);

        // Act
        studentService.deleteStudent(nonExistentId);

        // Assert
        verify(studentRepository, times(1)).existsById(nonExistentId);
        verify(studentRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Test deleteStudent - Suppression de plusieurs étudiants")
    void testDeleteStudent_MultipleStudents() {
        // Arrange
        when(studentRepository.existsById(1L)).thenReturn(true);
        when(studentRepository.existsById(2L)).thenReturn(true);
        when(studentRepository.existsById(3L)).thenReturn(true);
        doNothing().when(studentRepository).deleteById(anyLong());

        // Act
        studentService.deleteStudent(1L);
        studentService.deleteStudent(2L);
        studentService.deleteStudent(3L);

        // Assert
        verify(studentRepository, times(3)).existsById(anyLong());
        verify(studentRepository, times(3)).deleteById(anyLong());
    }

    @Test
    @DisplayName("Test deleteStudent - Avec ID null")
    void testDeleteStudent_WithNullId() {
        // Arrange
        when(studentRepository.existsById(null)).thenReturn(false);

        // Act
        studentService.deleteStudent(null);

        // Assert
        verify(studentRepository, times(1)).existsById(null);
        verify(studentRepository, never()).deleteById(anyLong());
    }

    // ========== Tests d'intégration et scénarios complexes ==========

    @Test
    @DisplayName("Test - Scénario complet: Création, Lecture, Mise à jour, Suppression")
    void testCRUDScenario() {
        // 1. Création
        Student newStudent = new Student();
        newStudent.setFirstName("Yasmine");
        newStudent.setLastName("Lakhal");
        newStudent.setEmail("yasmine.lakhal@esprit.tn");

        Student savedStudent = new Student();
        savedStudent.setIdStudent(5L);
        savedStudent.setFirstName("Yasmine");
        savedStudent.setLastName("Lakhal");
        savedStudent.setEmail("yasmine.lakhal@esprit.tn");

        when(studentRepository.save(newStudent)).thenReturn(savedStudent);
        Student created = studentService.saveStudent(newStudent);
        assertNotNull(created.getIdStudent());

        // 2. Lecture
        when(studentRepository.findById(5L)).thenReturn(Optional.of(savedStudent));
        Student found = studentService.getStudentById(5L);
        assertNotNull(found);
        assertEquals("Yasmine", found.getFirstName());

        // 3. Mise à jour
        savedStudent.setEmail("yasmine.updated@esprit.tn");
        when(studentRepository.save(savedStudent)).thenReturn(savedStudent);
        Student updated = studentService.saveStudent(savedStudent);
        assertEquals("yasmine.updated@esprit.tn", updated.getEmail());

        // 4. Suppression
        when(studentRepository.existsById(5L)).thenReturn(true);
        doNothing().when(studentRepository).deleteById(5L);
        studentService.deleteStudent(5L);

        // Vérifications
        verify(studentRepository, times(2)).save(any(Student.class));
        verify(studentRepository, times(1)).findById(5L);
        verify(studentRepository, times(1)).existsById(5L);
        verify(studentRepository, times(1)).deleteById(5L);
    }

    @Test
    @DisplayName("Test - Récupération de tous les étudiants puis filtre par ID")
    void testGetAllThenGetById() {
        // Arrange
        List<Student> allStudents = Arrays.asList(student1, student2, student3);
        when(studentRepository.findAll()).thenReturn(allStudents);
        when(studentRepository.findById(2L)).thenReturn(Optional.of(student2));

        // Act
        List<Student> students = studentService.getAllStudents();
        Student specificStudent = studentService.getStudentById(2L);

        // Assert
        assertEquals(3, students.size());
        assertNotNull(specificStudent);
        assertEquals("Fatma", specificStudent.getFirstName());
        assertTrue(students.contains(student2));
    }

    @Test
    @DisplayName("Test - Vérification des appels multiples au repository")
    void testMultipleRepositoryCalls() {
        // Arrange
        when(studentRepository.findAll()).thenReturn(Arrays.asList(student1));
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student1));
        when(studentRepository.save(any(Student.class))).thenReturn(student1);

        // Act
        studentService.getAllStudents();
        studentService.getAllStudents();
        studentService.getStudentById(1L);
        studentService.saveStudent(student1);

        // Assert
        verify(studentRepository, times(2)).findAll();
        verify(studentRepository, times(1)).findById(1L);
        verify(studentRepository, times(1)).save(any(Student.class));
    }

    // ========== Tests de validation et edge cases ==========

    @Test
    @DisplayName("Test - Sauvegarde d'un étudiant avec ID négatif")
    void testSaveStudent_WithNegativeId() {
        // Arrange
        Student studentWithNegativeId = new Student();
        studentWithNegativeId.setIdStudent(-1L);
        studentWithNegativeId.setFirstName("Test");
        studentWithNegativeId.setLastName("Negative");

        when(studentRepository.save(any(Student.class))).thenReturn(studentWithNegativeId);

        // Act
        Student result = studentService.saveStudent(studentWithNegativeId);

        // Assert
        assertNotNull(result);
        verify(studentRepository).save(studentWithNegativeId);
    }

    @Test
    @DisplayName("Test - Étudiant avec date de naissance future")
    void testStudent_WithFutureDateOfBirth() {
        // Arrange
        Student futureStudent = new Student();
        futureStudent.setIdStudent(10L);
        futureStudent.setFirstName("Future");
        futureStudent.setLastName("Student");
        futureStudent.setDateOfBirth(LocalDate.of(2030, 1, 1));

        when(studentRepository.save(any(Student.class))).thenReturn(futureStudent);

        // Act
        Student result = studentService.saveStudent(futureStudent);

        // Assert
        assertNotNull(result);
        assertEquals(LocalDate.of(2030, 1, 1), result.getDateOfBirth());
    }

    @Test
    @DisplayName("Test - Liste d'étudiants avec un seul élément")
    void testGetAllStudents_SingleStudent() {
        // Arrange
        when(studentRepository.findAll()).thenReturn(Arrays.asList(student1));

        // Act
        List<Student> students = studentService.getAllStudents();

        // Assert
        assertEquals(1, students.size());
        assertEquals("Ahmed", students.get(0).getFirstName());
    }

    @Test
    @DisplayName("Test - Comportement avec repository qui lance exception")
    void testDeleteStudent_RepositoryException() {
        // Arrange
        Long studentId = 1L;
        when(studentRepository.existsById(studentId)).thenReturn(true);
        doThrow(new RuntimeException("Database error")).when(studentRepository).deleteById(studentId);

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            studentService.deleteStudent(studentId);
        });

        verify(studentRepository).existsById(studentId);
        verify(studentRepository).deleteById(studentId);
    }
}

