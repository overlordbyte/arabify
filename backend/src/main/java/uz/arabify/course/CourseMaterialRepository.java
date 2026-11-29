package uz.arabify.course;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseMaterialRepository extends JpaRepository<CourseMaterial, Long> {

    List<CourseMaterial> findByCourseIdOrderByIdAsc(Long courseId);

    long countByCourseId(Long courseId);
}
