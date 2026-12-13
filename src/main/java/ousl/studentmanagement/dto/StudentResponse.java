package ousl.studentmanagement.dto;

import java.time.LocalDate;
import ousl.studentmanagement.entity.Student;

public record StudentResponse(Long id, String name, String email, String course, LocalDate registrationDate) {
    public static StudentResponse from(Student student) {
        return new StudentResponse(student.getId(), student.getName(), student.getEmail(), student.getCourse(), student.getRegistrationDate());
    }
}
