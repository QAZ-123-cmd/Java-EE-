package edu.classscore.repo;

import edu.classscore.domain.ScoreRecord;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScoreRepository extends JpaRepository<ScoreRecord, Long> {

    List<ScoreRecord> findByTerm(String term);

    List<ScoreRecord> findBySubjectIdAndTerm(Long subjectId, String term);

    Optional<ScoreRecord> findByStudentIdAndSubjectIdAndTerm(Long studentId, Long subjectId, String term);
}
