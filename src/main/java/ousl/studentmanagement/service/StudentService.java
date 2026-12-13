package ousl.studentmanagement.service;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ousl.studentmanagement.dto.*;
import ousl.studentmanagement.entity.Student;
import ousl.studentmanagement.exception.*;
import ousl.studentmanagement.repository.StudentRepository;

@Service
@Transactional(readOnly = true)
public class StudentService {
    private final StudentRepository repository;
    public StudentService(StudentRepository repository) { this.repository = repository; }

    public List<StudentResponse> findAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream().map(StudentResponse::from).toList();
    }
    public StudentResponse findById(Long id) { return StudentResponse.from(requireStudent(id)); }
    @Transactional
    public StudentResponse create(StudentRequest request) {
        if (repository.existsByEmail(request.email())) throw new DuplicateEmailException();
        Student student = new Student();
        apply(student, request);
        return StudentResponse.from(repository.saveAndFlush(student));
    }
    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = requireStudent(id);
        if (repository.existsByEmailAndIdNot(request.email(), id)) throw new DuplicateEmailException();
        apply(student, request);
        return StudentResponse.from(repository.saveAndFlush(student));
    }
    @Transactional
    public void delete(Long id) { repository.delete(requireStudent(id)); }
    private Student requireStudent(Long id) {
        return repository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }
    private void apply(Student student, StudentRequest request) {
        student.setName(request.name());
        student.setEmail(request.email());
        student.setCourse(request.course());
        student.setRegistrationDate(request.registrationDate());
    }
}
