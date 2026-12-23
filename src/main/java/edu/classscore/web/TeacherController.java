package edu.classscore.web;

import edu.classscore.domain.Subject;
import edu.classscore.service.ScoreService;
import edu.classscore.service.Views;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 教师端：班级概览、成绩录入、单科统计。
 */
@Controller
public class TeacherController {

    private final ScoreService service;

    public TeacherController(ScoreService service) {
        this.service = service;
    }

    /** 班级概览 */
    @GetMapping("/teacher/home")
    public String home(@RequestParam(required = false) String term, Model model) {
        String useTerm = (term == null || term.isBlank()) ? ScoreService.TERM : term;
        List<Views.ClassSummary> summaries = service.classSummaries(useTerm);
        double avg = summaries.stream().mapToDouble(Views.ClassSummary::avg).average().orElse(0);
        model.addAttribute("term", useTerm);
        model.addAttribute("terms", ScoreService.TERMS);
        model.addAttribute("summaries", summaries);
        model.addAttribute("overallAvg", avg);
        model.addAttribute("subjects", service.subjects());
        return "teacher/home";
    }

    /** 成绩录入页：选班级 + 选课程，展示整班学生 */
    @GetMapping("/teacher/grade")
    public String grade(@RequestParam(required = false) String className,
                        @RequestParam(required = false) Long subjectId,
                        @RequestParam(required = false) String term,
                        Model model) {
        String useTerm = (term == null || term.isBlank()) ? ScoreService.TERM : term;
        List<String> classes = service.classNames();
        List<Subject> subjects = service.subjects();
        String useClass = (className == null || className.isBlank()) ? classes.get(0) : className;
        Long useSubject = subjectId == null ? subjects.get(0).getId() : subjectId;

        model.addAttribute("classes", classes);
        model.addAttribute("subjects", subjects);
        model.addAttribute("terms", ScoreService.TERMS);
        model.addAttribute("className", useClass);
        model.addAttribute("subjectId", useSubject);
        model.addAttribute("term", useTerm);
        model.addAttribute("rows", service.gradeSheet(useClass, useSubject, useTerm));
        return "teacher/grade";
    }

    /** 批量保存 */
    @PostMapping("/teacher/grade/save")
    public String save(@RequestParam String className,
                       @RequestParam Long subjectId,
                       @RequestParam String term,
                       @RequestParam Map<String, String> params,
                       RedirectAttributes ra) {
        try {
            int n = service.saveGrades(className, subjectId, term, params);
            ra.addFlashAttribute("msg", "已保存 " + n + " 条成绩");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("msg", "保存失败：" + e.getMessage());
        }
        ra.addAttribute("className", className);
        ra.addAttribute("subjectId", subjectId);
        ra.addAttribute("term", term);
        return "redirect:/teacher/grade";
    }

    /** 单科统计页 */
    @GetMapping("/teacher/stats")
    public String stats(@RequestParam(required = false) String className,
                        @RequestParam(required = false) Long subjectId,
                        @RequestParam(required = false) String term,
                        Model model) {
        String useTerm = (term == null || term.isBlank()) ? ScoreService.TERM : term;
        List<String> classes = service.classNames();
        List<Subject> subjects = service.subjects();
        String useClass = (className == null || className.isBlank()) ? classes.get(0) : className;
        Long useSubject = subjectId == null ? subjects.get(0).getId() : subjectId;

        model.addAttribute("classes", classes);
        model.addAttribute("subjects", subjects);
        model.addAttribute("terms", ScoreService.TERMS);
        model.addAttribute("className", useClass);
        model.addAttribute("subjectId", useSubject);
        model.addAttribute("term", useTerm);
        model.addAttribute("stat", service.subjectStat(useClass, useSubject, useTerm));
        model.addAttribute("rows", service.gradeSheet(useClass, useSubject, useTerm));
        return "teacher/stats";
    }
}
