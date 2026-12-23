package edu.classscore.web;

import edu.classscore.domain.Student;
import edu.classscore.domain.Teacher;
import edu.classscore.repo.StudentRepository;
import edu.classscore.repo.TeacherRepository;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 登录、退出。
 */
@Controller
public class AuthController {

    private final TeacherRepository teachers;
    private final StudentRepository students;

    public AuthController(TeacherRepository teachers, StudentRepository students) {
        this.teachers = teachers;
        this.students = students;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String role,
                        @RequestParam String account,
                        @RequestParam String pwd,
                        HttpSession session,
                        Model model) {
        if ("teacher".equals(role)) {
            Optional<Teacher> t = teachers.findByTnoAndPwd(account.trim(), pwd);
            if (t.isEmpty()) {
                model.addAttribute("error", "教师工号或密码错误");
                model.addAttribute("role", "teacher");
                model.addAttribute("account", account);
                return "login";
            }
            session.setAttribute(LoginUser.KEY,
                    new LoginUser("teacher", t.get().getId(), t.get().getName(), null));
            return "redirect:/teacher/home";
        }

        Optional<Student> s = students.findBySnoAndPwd(account.trim(), pwd);
        if (s.isEmpty()) {
            model.addAttribute("error", "学号或密码错误");
            model.addAttribute("role", "student");
            model.addAttribute("account", account);
            return "login";
        }
        session.setAttribute(LoginUser.KEY,
                new LoginUser("student", s.get().getId(), s.get().getName(), s.get().getClassName()));
        return "redirect:/student/home";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
