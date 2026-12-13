package ousl.studentmanagement;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ousl.studentmanagement.dto.StudentRequest;
import ousl.studentmanagement.entity.Student;
import ousl.studentmanagement.exception.*;
import ousl.studentmanagement.repository.StudentRepository;
import ousl.studentmanagement.service.StudentService;

class StudentServiceTest {
    StudentRepository repository;
    StudentService service;
    final StudentRequest request = new StudentRequest(" Ada ", " ADA@EXAMPLE.COM ", " Computing ", LocalDate.of(2025, 1, 1));
    @BeforeEach void setup() { repository = mock(StudentRepository.class); service = new StudentService(repository); }
    @Test void createsNormalizedStudent() {
        when(repository.saveAndFlush(any(Student.class))).thenAnswer(call -> call.getArgument(0));
        var result = service.create(request);
        assertEquals("Ada", result.name()); assertEquals("ada@example.com", result.email());
        assertEquals("Computing", result.course()); assertEquals(request.registrationDate(), result.registrationDate());
    }
    @Test void rejectsDuplicateEmail() {
        when(repository.existsByEmail(request.email())).thenReturn(true);
        assertThrows(DuplicateEmailException.class, () -> service.create(request));
        verify(repository, never()).saveAndFlush(any());
    }
    @Test void missingStudentProducesNotFound() {
        assertThrows(StudentNotFoundException.class, () -> service.findById(42L));
        assertThrows(StudentNotFoundException.class, () -> service.update(42L, request));
        assertThrows(StudentNotFoundException.class, () -> service.delete(42L));
    }
    @Test void updatesExistingStudent() {
        Student student = new Student(); when(repository.findById(1L)).thenReturn(Optional.of(student));
        when(repository.saveAndFlush(student)).thenReturn(student);
        assertEquals("ada@example.com", service.update(1L, request).email());
        verify(repository).existsByEmailAndIdNot(request.email(), 1L);
    }
    @Test void updateRejectsAnotherStudentsEmail() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Student()));
        when(repository.existsByEmailAndIdNot(request.email(), 1L)).thenReturn(true);
        assertThrows(DuplicateEmailException.class, () -> service.update(1L, request));
    }
    @Test void deletesExistingStudent() {
        Student student = new Student(); when(repository.findById(1L)).thenReturn(Optional.of(student));
        service.delete(1L); verify(repository).delete(student);
    }
}
