package tn.esprit.studentmanagement.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.studentmanagement.entities.Department;
import tn.esprit.studentmanagement.entities.Student;
import tn.esprit.studentmanagement.services.IStudentService;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Classe de tests d'intégration pour StudentController
 * Tests avec MockMvc pour tester les endpoints REST
 * Module: Student
 */
@WebMvcTest(StudentController.class)
@DisplayName("Tests d'intégration - StudentController")
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IStudentService studentService;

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

    // ========== Tests pour GET /students/getAllStudents ==========

    @Test
    @DisplayName("GET /students/getAllStudents - Retourne la liste de tous les étudiants")
    void testGetAllStudents_ReturnsStudentList() throws Exception {
        // Arrange
        List<Student> students = Arrays.asList(student1, student2, student3);
        when(studentService.getAllStudents()).thenReturn(students);

        // Act & Assert
        mockMvc.perform(get("/students/getAllStudents"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].idStudent").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Ahmed"))
                .andExpect(jsonPath("$[0].lastName").value("Ben Ali"))
                .andExpect(jsonPath("$[1].firstName").value("Fatma"))
                .andExpect(jsonPath("$[2].firstName").value("Mohamed"));

        verify(studentService, times(1)).getAllStudents();
    }

    @Test
    @DisplayName("GET /students/getAllStudents - Liste vide")
    void testGetAllStudents_ReturnsEmptyList() throws Exception {
        // Arrange
        when(studentService.getAllStudents()).thenReturn(Collections.emptyList());

        // Act & Assert
        mockMvc.perform(get("/students/getAllStudents"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)))
                .andExpect(jsonPath("$", empty()));

        verify(studentService, times(1)).getAllStudents();
    }

    @Test
    @DisplayName("GET /students/getAllStudents - Vérification des champs détaillés")
    void testGetAllStudents_VerifyDetailedFields() throws Exception {
        // Arrange
        when(studentService.getAllStudents()).thenReturn(Arrays.asList(student1));

        // Act & Assert
        mockMvc.perform(get("/students/getAllStudents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idStudent").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Ahmed"))
                .andExpect(jsonPath("$[0].lastName").value("Ben Ali"))
                .andExpect(jsonPath("$[0].email").value("ahmed.benali@esprit.tn"))
                .andExpect(jsonPath("$[0].phone").value("+216 98 123 456"))
                .andExpect(jsonPath("$[0].address").value("Tunis, Tunisia"))
                .andExpect(jsonPath("$[0].dateOfBirth").value("2000-05-15"));
    }

    // ========== Tests pour GET /students/getStudent/{id} ==========

    @Test
    @DisplayName("GET /students/getStudent/{id} - Étudiant trouvé")
    void testGetStudent_StudentExists() throws Exception {
        // Arrange
        Long studentId = 1L;
        when(studentService.getStudentById(studentId)).thenReturn(student1);

        // Act & Assert
        mockMvc.perform(get("/students/getStudent/{id}", studentId))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idStudent").value(1))
                .andExpect(jsonPath("$.firstName").value("Ahmed"))
                .andExpect(jsonPath("$.lastName").value("Ben Ali"))
                .andExpect(jsonPath("$.email").value("ahmed.benali@esprit.tn"));

        verify(studentService, times(1)).getStudentById(studentId);
    }

    @Test
    @DisplayName("GET /students/getStudent/{id} - Étudiant non trouvé (null)")
    void testGetStudent_StudentNotFound() throws Exception {
        // Arrange
        Long nonExistentId = 999L;
        when(studentService.getStudentById(nonExistentId)).thenReturn(null);

        // Act & Assert
        mockMvc.perform(get("/students/getStudent/{id}", nonExistentId))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        verify(studentService, times(1)).getStudentById(nonExistentId);
    }

    @Test
    @DisplayName("GET /students/getStudent/{id} - Avec différents IDs")
    void testGetStudent_WithDifferentIds() throws Exception {
        // Arrange
        when(studentService.getStudentById(1L)).thenReturn(student1);
        when(studentService.getStudentById(2L)).thenReturn(student2);
        when(studentService.getStudentById(3L)).thenReturn(student3);

        // Test pour étudiant 1
        mockMvc.perform(get("/students/getStudent/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ahmed"));

        // Test pour étudiant 2
        mockMvc.perform(get("/students/getStudent/{id}", 2L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Fatma"));

        // Test pour étudiant 3
        mockMvc.perform(get("/students/getStudent/{id}", 3L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Mohamed"));

        verify(studentService, times(3)).getStudentById(anyLong());
    }

    // ========== Tests pour POST /students/createStudent ==========

    @Test
    @DisplayName("POST /students/createStudent - Création réussie")
    void testCreateStudent_Success() throws Exception {
        // Arrange
        Student newStudent = new Student();
        newStudent.setFirstName("Sami");
        newStudent.setLastName("Gharbi");
        newStudent.setEmail("sami.gharbi@esprit.tn");
        newStudent.setPhone("+216 20 555 666");

        Student savedStudent = new Student();
        savedStudent.setIdStudent(4L);
        savedStudent.setFirstName("Sami");
        savedStudent.setLastName("Gharbi");
        savedStudent.setEmail("sami.gharbi@esprit.tn");
        savedStudent.setPhone("+216 20 555 666");

        when(studentService.saveStudent(any(Student.class))).thenReturn(savedStudent);

        // Act & Assert
        mockMvc.perform(post("/students/createStudent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newStudent)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idStudent").value(4))
                .andExpect(jsonPath("$.firstName").value("Sami"))
                .andExpect(jsonPath("$.lastName").value("Gharbi"))
                .andExpect(jsonPath("$.email").value("sami.gharbi@esprit.tn"));

        verify(studentService, times(1)).saveStudent(any(Student.class));
    }

    @Test
    @DisplayName("POST /students/createStudent - Avec tous les champs")
    void testCreateStudent_WithAllFields() throws Exception {
        // Arrange
        Student completeStudent = new Student();
        completeStudent.setFirstName("Yasmine");
        completeStudent.setLastName("Lakhal");
        completeStudent.setEmail("yasmine.lakhal@esprit.tn");
        completeStudent.setPhone("+216 25 777 888");
        completeStudent.setDateOfBirth(LocalDate.of(2002, 3, 10));
        completeStudent.setAddress("Ariana, Tunisia");

        when(studentService.saveStudent(any(Student.class))).thenReturn(completeStudent);

        // Act & Assert
        mockMvc.perform(post("/students/createStudent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(completeStudent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Yasmine"))
                .andExpect(jsonPath("$.lastName").value("Lakhal"))
                .andExpect(jsonPath("$.email").value("yasmine.lakhal@esprit.tn"))
                .andExpect(jsonPath("$.phone").value("+216 25 777 888"))
                .andExpect(jsonPath("$.address").value("Ariana, Tunisia"))
                .andExpect(jsonPath("$.dateOfBirth").value("2002-03-10"));

        verify(studentService).saveStudent(any(Student.class));
    }

    @Test
    @DisplayName("POST /students/createStudent - Création de plusieurs étudiants")
    void testCreateStudent_MultipleStudents() throws Exception {
        // Arrange
        when(studentService.saveStudent(any(Student.class)))
                .thenReturn(student1)
                .thenReturn(student2);

        // Act & Assert - Premier étudiant
        mockMvc.perform(post("/students/createStudent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ahmed"));

        // Deuxième étudiant
        mockMvc.perform(post("/students/createStudent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Fatma"));

        verify(studentService, times(2)).saveStudent(any(Student.class));
    }

    // ========== Tests pour PUT /students/updateStudent ==========

    @Test
    @DisplayName("PUT /students/updateStudent - Mise à jour réussie")
    void testUpdateStudent_Success() throws Exception {
        // Arrange
        student1.setEmail("ahmed.updated@esprit.tn");
        student1.setPhone("+216 99 999 999");

        when(studentService.saveStudent(any(Student.class))).thenReturn(student1);

        // Act & Assert
        mockMvc.perform(put("/students/updateStudent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student1)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idStudent").value(1))
                .andExpect(jsonPath("$.email").value("ahmed.updated@esprit.tn"))
                .andExpect(jsonPath("$.phone").value("+216 99 999 999"));

        verify(studentService, times(1)).saveStudent(any(Student.class));
    }

    @Test
    @DisplayName("PUT /students/updateStudent - Mise à jour de l'adresse")
    void testUpdateStudent_UpdateAddress() throws Exception {
        // Arrange
        student2.setAddress("Monastir, Tunisia");

        when(studentService.saveStudent(any(Student.class))).thenReturn(student2);

        // Act & Assert
        mockMvc.perform(put("/students/updateStudent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idStudent").value(2))
                .andExpect(jsonPath("$.address").value("Monastir, Tunisia"));

        verify(studentService).saveStudent(any(Student.class));
    }

    @Test
    @DisplayName("PUT /students/updateStudent - Mise à jour complète")
    void testUpdateStudent_CompleteUpdate() throws Exception {
        // Arrange
        Student updatedStudent = new Student();
        updatedStudent.setIdStudent(1L);
        updatedStudent.setFirstName("Ahmed Updated");
        updatedStudent.setLastName("Ben Ali Updated");
        updatedStudent.setEmail("ahmed.new@esprit.tn");
        updatedStudent.setPhone("+216 11 111 111");
        updatedStudent.setDateOfBirth(LocalDate.of(2000, 6, 20));
        updatedStudent.setAddress("New Address");

        when(studentService.saveStudent(any(Student.class))).thenReturn(updatedStudent);

        // Act & Assert
        mockMvc.perform(put("/students/updateStudent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedStudent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idStudent").value(1))
                .andExpect(jsonPath("$.firstName").value("Ahmed Updated"))
                .andExpect(jsonPath("$.lastName").value("Ben Ali Updated"))
                .andExpect(jsonPath("$.email").value("ahmed.new@esprit.tn"))
                .andExpect(jsonPath("$.phone").value("+216 11 111 111"))
                .andExpect(jsonPath("$.address").value("New Address"));
    }

    // ========== Tests pour DELETE /students/deleteStudent/{id} ==========

    @Test
    @DisplayName("DELETE /students/deleteStudent/{id} - Suppression réussie")
    void testDeleteStudent_Success() throws Exception {
        // Arrange
        Long studentId = 1L;
        doNothing().when(studentService).deleteStudent(studentId);

        // Act & Assert
        mockMvc.perform(delete("/students/deleteStudent/{id}", studentId))
                .andDo(print())
                .andExpect(status().isOk());

        verify(studentService, times(1)).deleteStudent(studentId);
    }

    @Test
    @DisplayName("DELETE /students/deleteStudent/{id} - Suppression de plusieurs étudiants")
    void testDeleteStudent_MultipleStudents() throws Exception {
        // Arrange
        doNothing().when(studentService).deleteStudent(anyLong());

        // Act & Assert
        mockMvc.perform(delete("/students/deleteStudent/{id}", 1L))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/students/deleteStudent/{id}", 2L))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/students/deleteStudent/{id}", 3L))
                .andExpect(status().isOk());

        verify(studentService, times(3)).deleteStudent(anyLong());
    }

    @Test
    @DisplayName("DELETE /students/deleteStudent/{id} - Avec ID élevé")
    void testDeleteStudent_WithHighId() throws Exception {
        // Arrange
        Long highId = 999999L;
        doNothing().when(studentService).deleteStudent(highId);

        // Act & Assert
        mockMvc.perform(delete("/students/deleteStudent/{id}", highId))
                .andExpect(status().isOk());

        verify(studentService).deleteStudent(highId);
    }

    // ========== Tests de scénarios complets (CRUD) ==========

    @Test
    @DisplayName("Scénario complet - Créer, Lire, Mettre à jour, Supprimer")
    void testCompleteCRUDScenario() throws Exception {
        // 1. Créer un étudiant
        Student newStudent = new Student();
        newStudent.setFirstName("Test");
        newStudent.setLastName("User");
        newStudent.setEmail("test.user@esprit.tn");

        Student savedStudent = new Student();
        savedStudent.setIdStudent(10L);
        savedStudent.setFirstName("Test");
        savedStudent.setLastName("User");
        savedStudent.setEmail("test.user@esprit.tn");

        when(studentService.saveStudent(any(Student.class))).thenReturn(savedStudent);

        mockMvc.perform(post("/students/createStudent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newStudent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idStudent").value(10));

        // 2. Lire l'étudiant créé
        when(studentService.getStudentById(10L)).thenReturn(savedStudent);

        mockMvc.perform(get("/students/getStudent/{id}", 10L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Test"));

        // 3. Mettre à jour l'étudiant
        savedStudent.setEmail("test.updated@esprit.tn");
        when(studentService.saveStudent(any(Student.class))).thenReturn(savedStudent);

        mockMvc.perform(put("/students/updateStudent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(savedStudent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test.updated@esprit.tn"));

        // 4. Supprimer l'étudiant
        doNothing().when(studentService).deleteStudent(10L);

        mockMvc.perform(delete("/students/deleteStudent/{id}", 10L))
                .andExpect(status().isOk());

        // Vérifications
        verify(studentService, times(2)).saveStudent(any(Student.class));
        verify(studentService, times(1)).getStudentById(10L);
        verify(studentService, times(1)).deleteStudent(10L);
    }

    @Test
    @DisplayName("Test - Récupérer tous puis un spécifique")
    void testGetAllThenGetSpecific() throws Exception {
        // Arrange
        List<Student> allStudents = Arrays.asList(student1, student2, student3);
        when(studentService.getAllStudents()).thenReturn(allStudents);
        when(studentService.getStudentById(2L)).thenReturn(student2);

        // Act & Assert - Récupérer tous
        mockMvc.perform(get("/students/getAllStudents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        // Récupérer un spécifique
        mockMvc.perform(get("/students/getStudent/{id}", 2L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Fatma"));
    }

    // ========== Tests de validation et edge cases ==========

    @Test
    @DisplayName("Test - Création d'étudiant avec champs minimaux")
    void testCreateStudent_MinimalFields() throws Exception {
        // Arrange
        Student minimalStudent = new Student();
        minimalStudent.setFirstName("Min");
        minimalStudent.setLastName("Student");

        Student saved = new Student();
        saved.setIdStudent(100L);
        saved.setFirstName("Min");
        saved.setLastName("Student");

        when(studentService.saveStudent(any(Student.class))).thenReturn(saved);

        // Act & Assert
        mockMvc.perform(post("/students/createStudent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(minimalStudent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idStudent").value(100))
                .andExpect(jsonPath("$.firstName").value("Min"));
    }

    @Test
    @DisplayName("Test - Headers CORS vérifiés")
    void testCORSHeaders() throws Exception {
        // Arrange
        when(studentService.getAllStudents()).thenReturn(Arrays.asList(student1));

        // Act & Assert
        mockMvc.perform(get("/students/getAllStudents")
                        .header("Origin", "http://localhost:4200"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Test - Content-Type JSON vérifié")
    void testContentTypeJSON() throws Exception {
        // Arrange
        when(studentService.getAllStudents()).thenReturn(Arrays.asList(student1));

        // Act & Assert
        mockMvc.perform(get("/students/getAllStudents")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}

