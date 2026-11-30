package uz.arabify.course;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {

    @Modifying
    @Query(value = "INSERT INTO lesson_progress (user_id, lesson_id) VALUES (:userId, :lessonId) ON CONFLICT DO NOTHING", nativeQuery = true)
    void markCompleted(Long userId, Long lessonId);

    List<LessonProgress> findByUserIdAndLessonIdIn(Long userId, List<Long> lessonIds);
}
