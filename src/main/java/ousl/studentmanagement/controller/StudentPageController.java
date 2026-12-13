package ousl.studentmanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StudentPageController {
    @GetMapping("/")
    public String index() { return "students"; }
}
