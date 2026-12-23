package edu.classscore.repo;

import edu.classscore.domain.Student;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findBySnoAndPwd(String sno, String pwd);

    List<Student> findByClassNameOrderBySno(String className);
}
