package edu.classscore.web;

import edu.classscore.service.ScoreService;
import edu.classscore.service.Views;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 统计接口：供统计页用 fetch 拉取 JSON 后画柱状图。
 */
@RestController
public class StatsApiController {

    private final ScoreService service;

    public StatsApiController(ScoreService service) {
        this.service = service;
    }

    @GetMapping("/api/stats")
    public Map<String, Object> stats(@RequestParam String className,
                                     @RequestParam Long subjectId,
                                     @RequestParam(required = false) String term) {
        String useTerm = (term == null || term.isBlank()) ? ScoreService.TERM : term;
        Views.SubjectStat s = service.subjectStat(className, subjectId, useTerm);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("className", s.className());
        body.put("subjectName", s.subjectName());
        body.put("term", s.term());
        body.put("count", s.count());
        body.put("avg", Math.round(s.avg() * 10) / 10.0);
        body.put("passRate", Math.round(s.passRate() * 10) / 10.0);
        body.put("max", s.max());
        body.put("min", s.min());
        body.put("buckets", s.buckets());
        body.put("labels", new String[]{"不及格(<60)", "60-69", "70-79", "80-89", "90-100"});
        return body;
    }
}
