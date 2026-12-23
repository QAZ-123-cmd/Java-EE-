package edu.classscore.repo;

import edu.classscore.domain.Teacher;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    Optional<Teacher> findByTnoAndPwd(String tno, String pwd);
}
