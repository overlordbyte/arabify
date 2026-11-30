package uz.arabify.course;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findByCourseIdOrderByPositionAscIdAsc(Long courseId);

    long countByCourseId(Long courseId);
}
