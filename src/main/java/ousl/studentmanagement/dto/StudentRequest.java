package ousl.studentmanagement.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.Locale;

public record StudentRequest(
    @NotBlank @Size(max = 100) String name,
    @NotBlank @Email @Size(max = 254) String email,
    @NotBlank @Size(max = 100) String course,
    @NotNull @PastOrPresent LocalDate registrationDate
) {
    public StudentRequest {
        name = name == null ? null : name.strip();
        email = email == null ? null : email.strip().toLowerCase(Locale.ROOT);
        course = course == null ? null : course.strip();
    }
}
