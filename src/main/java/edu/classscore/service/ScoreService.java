package edu.classscore.service;

import edu.classscore.domain.ScoreRecord;
import edu.classscore.domain.Student;
import edu.classscore.domain.Subject;
import edu.classscore.repo.ScoreRepository;
import edu.classscore.repo.StudentRepository;
import edu.classscore.repo.SubjectRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 成绩业务：录入、查询、平均分与及格率统计、班级排名。
 * 统计规则：平均分 = 已录入成绩的算术平均；及格率 = 成绩 ≥ 60 的记录数 / 已录入记录数。
 */
@Service
public class ScoreService {

    /** 演示用学期 */
    public static final String TERM = "2025-2026-1";
    public static final List<String> TERMS = List.of("2025-2026-1", "2024-2025-2");

    private final StudentRepository students;
    private final SubjectRepository subjects;
    private final ScoreRepository scores;

    public ScoreService(StudentRepository students, SubjectRepository subjects, ScoreRepository scores) {
        this.students = students;
        this.subjects = subjects;
        this.scores = scores;
    }

    public List<String> classNames() {
        return students.findAll().stream().map(Student::getClassName).distinct().sorted().toList();
    }

    public List<Subject> subjects() {
        return subjects.findAllByOrderByIdAsc();
    }

    public Subject subject(Long id) {
        return subjects.findById(id).orElseThrow(() -> new IllegalArgumentException("课程不存在：" + id));
    }

    /** 班级概览：人数、本学期总平均分、总及格率 */
    public List<Views.ClassSummary> classSummaries(String term) {
        List<Student> all = students.findAll();
        Map<Long, String> classOf = new LinkedHashMap<>();
        for (Student s : all) {
            classOf.put(s.getId(), s.getClassName());
        }
        Map<String, List<BigDecimal>> byClass = new LinkedHashMap<>();
        for (ScoreRecord r : scores.findByTerm(term)) {
            if (r.getScore() == null) {
                continue;
            }
            String cn = classOf.get(r.getStudentId());
            if (cn != null) {
                byClass.computeIfAbsent(cn, k -> new ArrayList<>()).add(r.getScore());
            }
        }
        List<Views.ClassSummary> result = new ArrayList<>();
        for (String cn : classNames()) {
            List<BigDecimal> list = byClass.getOrDefault(cn, List.of());
            long members = all.stream().filter(s -> cn.equals(s.getClassName())).count();
            double avg = list.stream().mapToDouble(BigDecimal::doubleValue).average().orElse(0);
            long pass = list.stream().filter(v -> v.doubleValue() >= 60).count();
            double rate = list.isEmpty() ? 0 : 100.0 * pass / list.size();
            result.add(new Views.ClassSummary(cn, (int) members, avg, rate));
        }
        return result;
    }

    /** 某班某科目的录入表（未录入的分数为 null） */
    public List<Views.GradeRow> gradeSheet(String className, Long subjectId, String term) {
        Map<Long, BigDecimal> existed = new LinkedHashMap<>();
        for (ScoreRecord r : scores.findBySubjectIdAndTerm(subjectId, term)) {
            existed.put(r.getStudentId(), r.getScore());
        }
        List<Views.GradeRow> rows = new ArrayList<>();
        for (Student s : students.findByClassNameOrderBySno(className)) {
            rows.add(new Views.GradeRow(s.getId(), s.getSno(), s.getName(), existed.get(s.getId())));
        }
        return rows;
    }

    /**
     * 批量保存成绩：参数键为 s_学生ID，空串表示清除该成绩。
     *
     * @return 实际写入的记录数
     */
    @Transactional
    public int saveGrades(String className, Long subjectId, String term, Map<String, String> params) {
        int changed = 0;
        for (Student s : students.findByClassNameOrderBySno(className)) {
            String raw = params.get("s_" + s.getId());
            if (raw == null) {
                continue;
            }
            raw = raw.trim();
            BigDecimal value = raw.isEmpty() ? null : new BigDecimal(raw);
            if (value != null && (value.doubleValue() < 0 || value.doubleValue() > 100)) {
                throw new IllegalArgumentException(s.getName() + " 的分数必须在 0~100 之间");
            }
            Optional<ScoreRecord> found = scores.findByStudentIdAndSubjectIdAndTerm(s.getId(), subjectId, term);
            if (found.isEmpty() && value == null) {
                continue;
            }
            ScoreRecord rec = found.orElseGet(() -> {
                ScoreRecord created = new ScoreRecord();
                created.setStudentId(s.getId());
                created.setSubjectId(subjectId);
                created.setTerm(term);
                return created;
            });
            rec.setScore(value);
            rec.setUpdatedAt(LocalDateTime.now());
            scores.save(rec);
            changed++;
        }
        return changed;
    }

    /** 单科统计：平均分、及格率、最高最低分、分数段分布 */
    public Views.SubjectStat subjectStat(String className, Long subjectId, String term) {
        Subject subject = subject(subjectId);
        List<BigDecimal> values = new ArrayList<>();
        for (Views.GradeRow row : gradeSheet(className, subjectId, term)) {
            if (row.score() != null) {
                values.add(row.score());
            }
        }
        int[] buckets = new int[5];
        for (BigDecimal v : values) {
            double d = v.doubleValue();
            if (d < 60) {
                buckets[0]++;
            } else if (d < 70) {
                buckets[1]++;
            } else if (d < 80) {
                buckets[2]++;
            } else if (d < 90) {
                buckets[3]++;
            } else {
                buckets[4]++;
            }
        }
        double avg = values.stream().mapToDouble(BigDecimal::doubleValue).average().orElse(0);
        long pass = values.stream().filter(v -> v.doubleValue() >= 60).count();
        double rate = values.isEmpty() ? 0 : 100.0 * pass / values.size();
        double max = values.stream().mapToDouble(BigDecimal::doubleValue).max().orElse(0);
        double min = values.stream().mapToDouble(BigDecimal::doubleValue).min().orElse(0);
        return new Views.SubjectStat(className, subject.getName(), term, values.size(),
                avg, rate, max, min, buckets);
    }

    /** 学生成绩单：各科成绩与班级平均对比、总分与班级排名 */
    public Views.StudentReport studentReport(Student student) {
        List<Subject> allSubjects = subjects();
        List<Student> classmates = students.findByClassNameOrderBySno(student.getClassName());

        // 本班本学期所有成绩，按 (学生, 科目) 建索引
        Map<Long, Map<Long, BigDecimal>> matrix = new LinkedHashMap<>();
        for (Student s : classmates) {
            matrix.put(s.getId(), new LinkedHashMap<>());
        }
        for (ScoreRecord r : scores.findByTerm(TERM)) {
            Map<Long, BigDecimal> row = matrix.get(r.getStudentId());
            if (row != null) {
                row.put(r.getSubjectId(), r.getScore());
            }
        }

        List<Views.ScoreLine> lines = new ArrayList<>();
        double total = 0;
        for (Subject sub : allSubjects) {
            BigDecimal mine = matrix.getOrDefault(student.getId(), Map.of()).get(sub.getId());
            double sum = 0;
            int scored = 0;
            int pass = 0;
            for (Map<Long, BigDecimal> row : matrix.values()) {
                BigDecimal v = row.get(sub.getId());
                if (v != null) {
                    sum += v.doubleValue();
                    scored++;
                    if (v.doubleValue() >= 60) {
                        pass++;
                    }
                }
            }
            double classAvg = scored == 0 ? 0 : sum / scored;
            double classRate = scored == 0 ? 0 : 100.0 * pass / scored;
            if (mine != null) {
                total += mine.doubleValue();
            }
            lines.add(new Views.ScoreLine(sub.getName(), sub.getCredit(), mine, classAvg, classRate));
        }

        List<Double> totals = new ArrayList<>();
        for (Student s : classmates) {
            double t = matrix.getOrDefault(s.getId(), Map.of()).values().stream()
                    .filter(v -> v != null).mapToDouble(BigDecimal::doubleValue).sum();
            totals.add(t);
        }
        totals.sort(Comparator.reverseOrder());
        int rank = 1;
        for (double t : totals) {
            if (t > total) {
                rank++;
            }
        }
        double classAvgTotal = totals.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        return new Views.StudentReport(student.getSno(), student.getName(), student.getClassName(), TERM,
                lines, total, rank, classmates.size(), classAvgTotal);
    }
}
