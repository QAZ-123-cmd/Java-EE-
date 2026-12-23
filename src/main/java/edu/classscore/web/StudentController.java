package edu.classscore.web;

import edu.classscore.domain.Student;
import edu.classscore.repo.StudentRepository;
import edu.classscore.service.ScoreService;
import edu.classscore.service.Views;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 学生端：查询本人成绩、班级平均分与排名。
 */
@Controller
public class StudentController {

    private final StudentRepository students;
    private final ScoreService service;

    public StudentController(StudentRepository students, ScoreService service) {
        this.students = students;
        this.service = service;
    }

    @GetMapping("/student/home")
    public String home(HttpSession session, Model model) {
        LoginUser user = (LoginUser) session.getAttribute(LoginUser.KEY);
        Student student = students.findById(user.id())
                .orElseThrow(() -> new IllegalStateException("学生不存在"));
        Views.StudentReport report = service.studentReport(student);
        model.addAttribute("report", report);
        model.addAttribute("user", user);
        return "student/home";
    }
}
