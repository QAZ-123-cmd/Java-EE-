package edu.classscore.service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 页面展示用的只读视图对象（统一放在一处，避免为展示再建一堆实体）。
 */
public final class Views {

    private Views() {
    }

    /** 班级概览：人数、总平均分、及格率 */
    public record ClassSummary(String className, int studentCount, double avg, double passRate) {
    }

    /** 录入表格的一行 */
    public record GradeRow(Long studentId, String sno, String name, BigDecimal score) {
    }

    /** 单科统计结果，buckets 为 5 个分数段人数（<60, 60-69, 70-79, 80-89, 90-100） */
    public record SubjectStat(String className, String subjectName, String term, int count,
                              double avg, double passRate, double max, double min, int[] buckets) {
    }

    /** 学生成绩单中的一行 */
    public record ScoreLine(String subjectName, BigDecimal credit, BigDecimal score,
                            double classAvg, double classPassRate) {
    }

    /** 学生成绩单 */
    public record StudentReport(String sno, String name, String className, String term,
                                List<ScoreLine> lines, double total, int rank, int classSize,
                                double classAvgTotal) {
    }
}
