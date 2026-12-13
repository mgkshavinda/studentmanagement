package ousl.studentmanagement.controller;

import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ousl.studentmanagement.dto.*;
import ousl.studentmanagement.service.StudentService;

@RestController
@RequestMapping("/api/students")
public class StudentRestController {
    private final StudentService service;
    public StudentRestController(StudentService service) { this.service = service; }
    @GetMapping
    public List<StudentResponse> list() { return service.findAll(); }
    @GetMapping("/{id}")
    public StudentResponse get(@PathVariable Long id) { return service.findById(id); }
    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        StudentResponse student = service.create(request);
        return ResponseEntity.created(URI.create("/api/students/" + student.id())).body(student);
    }
    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable Long id, @Valid @RequestBody StudentRequest request) { return service.update(id, request); }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
