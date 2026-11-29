package uz.arabify.admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.arabify.common.ApiException;
import uz.arabify.common.Lines;
import uz.arabify.course.Course;
import uz.arabify.course.CourseMaterial;
import uz.arabify.course.CourseMaterialRepository;
import uz.arabify.course.CourseRepository;
import uz.arabify.course.Lesson;
import uz.arabify.course.LessonRepository;
import uz.arabify.course.PurchaseRepository;
import uz.arabify.storage.StorageService;

/** Kurslar, darslar va materiallarni boshqarish. ADMIN va EDITOR uchun. */
@RestController
@RequestMapping("/api/admin")
public class AdminCourseController {

    private final CourseRepository courses;
    private final LessonRepository lessons;
    private final CourseMaterialRepository materials;
    private final PurchaseRepository purchases;
    private final StorageService storage;
    private final AuditService audit;

    public AdminCourseController(CourseRepository courses, LessonRepository lessons, CourseMaterialRepository materials,
                                 PurchaseRepository purchases, StorageService storage, AuditService audit) {
        this.courses = courses;
        this.lessons = lessons;
        this.materials = materials;
        this.purchases = purchases;
        this.storage = storage;
        this.audit = audit;
    }

    // ---------- So'rov va javob shakllari ----------

    public record CourseForm(
            @NotBlank @Size(max = 160) String title,
            @Size(max = 255) String subtitle,
            @Size(max = 5000) String description,
            List<@Size(max = 255) String> whatYouLearn,
            @Size(max = 40) String category,
            @Size(max = 40) String level,
            @Size(max = 40) String coverGlyph,
            @Pattern(regexp = "#[0-9A-Fa-f]{6}", message = "rang #RRGGBB ko'rinishida bo'lsin") String coverColor,
            @Size(max = 255) String coverKey,
            @Min(0) long price,
            int position,
            boolean published) {
    }

    public record CourseRow(Long id, String title, String subtitle, String category, String level, String coverGlyph,
                            String coverColor, String coverKey, String coverUrl, long price, int position, boolean published,
                            String description, List<String> whatYouLearn, long lessonCount, long materialCount, Instant updatedAt) {
    }

    public record LessonForm(
            @Size(max = 160) String moduleTitle,
            int position,
            @NotBlank @Size(max = 160) String title,
            @Size(max = 5000) String description,
            @Size(max = 255) String videoKey,
            @Min(0) int durationSec,
            boolean freePreview) {
    }

    public record MaterialForm(
            @NotBlank @Size(max = 160) String title,
            @NotBlank @Pattern(regexp = "PDF|MP3|DOC|ZIP|OTHER") String fileType,
            @NotBlank @Size(max = 255) String objectKey) {
    }

    public record CourseFull(CourseRow course, List<Lesson> lessons, List<CourseMaterial> materials) {
    }

    // ---------- Kurslar ----------

    @GetMapping("/courses")
    public List<CourseRow> list() {
        return courses.findAllByOrderByPositionAscIdAsc().stream().map(this::toRow).toList();
    }

    @GetMapping("/courses/{id}")
    public CourseFull get(@PathVariable Long id) {
        Course course = findCourse(id);
        return new CourseFull(toRow(course), lessons.findByCourseIdOrderByPositionAscIdAsc(id), materials.findByCourseIdOrderByIdAsc(id));
    }

    @PostMapping("/courses")
    @Transactional
    public CourseRow create(@Valid @RequestBody CourseForm form) {
        Course course = new Course();
        apply(course, form);
        courses.save(course);
        audit.log("CREATE_COURSE", "course #" + course.getId(), course.getTitle());
        return toRow(course);
    }

    @PutMapping("/courses/{id}")
    @Transactional
    public CourseRow update(@PathVariable Long id, @Valid @RequestBody CourseForm form) {
        Course course = findCourse(id);
        long oldPrice = course.getPrice();
        apply(course, form);
        course.setUpdatedAt(Instant.now());
        String details = oldPrice != form.price() ? "narx: " + oldPrice + " -> " + form.price() : "";
        audit.log("UPDATE_COURSE", "course #" + id, details);
        return toRow(course);
    }

    @DeleteMapping("/courses/{id}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Course course = findCourse(id);
        if (purchases.existsByCourseId(id)) {
            throw ApiException.badRequest("Bu kursni sotib olganlar bor. O'chirish o'rniga katalogdan yashiring");
        }
        for (Lesson lesson : lessons.findByCourseIdOrderByPositionAscIdAsc(id)) {
            storage.delete(lesson.getVideoKey());
        }
        for (CourseMaterial material : materials.findByCourseIdOrderByIdAsc(id)) {
            storage.delete(material.getObjectKey());
        }
        storage.delete(course.getCoverKey());
        courses.delete(course);
        audit.log("DELETE_COURSE", "course #" + id, course.getTitle());
        return ResponseEntity.noContent().build();
    }

    // ---------- Darslar ----------

    @PostMapping("/courses/{courseId}/lessons")
    @Transactional
    public Lesson createLesson(@PathVariable Long courseId, @Valid @RequestBody LessonForm form) {
        findCourse(courseId);
        Lesson lesson = new Lesson();
        lesson.setCourseId(courseId);
        apply(lesson, form);
        lessons.save(lesson);
        audit.log("CREATE_LESSON", "lesson #" + lesson.getId(), lesson.getTitle());
        return lesson;
    }

    @PutMapping("/lessons/{id}")
    @Transactional
    public Lesson updateLesson(@PathVariable Long id, @Valid @RequestBody LessonForm form) {
        Lesson lesson = lessons.findById(id).orElseThrow(() -> ApiException.notFound("Dars topilmadi"));
        String oldVideo = lesson.getVideoKey();
        apply(lesson, form);
        if (oldVideo != null && !oldVideo.equals(lesson.getVideoKey())) {
            storage.delete(oldVideo); // eski video endi kerak emas
        }
        audit.log("UPDATE_LESSON", "lesson #" + id, lesson.getTitle());
        return lesson;
    }

    @DeleteMapping("/lessons/{id}")
    @Transactional
    public ResponseEntity<Void> deleteLesson(@PathVariable Long id) {
        Lesson lesson = lessons.findById(id).orElseThrow(() -> ApiException.notFound("Dars topilmadi"));
        storage.delete(lesson.getVideoKey());
        lessons.delete(lesson);
        audit.log("DELETE_LESSON", "lesson #" + id, lesson.getTitle());
        return ResponseEntity.noContent().build();
    }

    // ---------- Materiallar ----------

    /** Fayl avval /api/admin/files/upload-url orqali MinIO'ga yuklanadi, keyin shu yerda kursga biriktiriladi. */
    @PostMapping("/courses/{courseId}/materials")
    @Transactional
    public CourseMaterial createMaterial(@PathVariable Long courseId, @Valid @RequestBody MaterialForm form) {
        findCourse(courseId);
        requireKeyIn(form.objectKey(), "materials/");
        long size = storage.sizeOf(form.objectKey());
        if (size < 0) {
            throw ApiException.badRequest("Fayl MinIO'da topilmadi. Avval faylni yuklang");
        }
        CourseMaterial material = new CourseMaterial();
        material.setCourseId(courseId);
        material.setTitle(form.title().trim());
        material.setFileType(form.fileType());
        material.setObjectKey(form.objectKey());
        material.setSizeBytes(size);
        materials.save(material);
        audit.log("CREATE_MATERIAL", "material #" + material.getId(), material.getTitle());
        return material;
    }

    @DeleteMapping("/materials/{id}")
    @Transactional
    public ResponseEntity<Void> deleteMaterial(@PathVariable Long id) {
        CourseMaterial material = materials.findById(id).orElseThrow(() -> ApiException.notFound("Fayl topilmadi"));
        storage.delete(material.getObjectKey());
        materials.delete(material);
        audit.log("DELETE_MATERIAL", "material #" + id, material.getTitle());
        return ResponseEntity.noContent().build();
    }

    // ---------- Yordamchi metodlar ----------

    private Course findCourse(Long id) {
        return courses.findById(id).orElseThrow(() -> ApiException.notFound("Kurs topilmadi"));
    }

    private void apply(Course course, CourseForm form) {
        if (form.coverKey() != null && !form.coverKey().isBlank()) {
            requireKeyIn(form.coverKey(), "covers/");
        }
        course.setTitle(form.title().trim());
        course.setSubtitle(text(form.subtitle()));
        course.setDescription(text(form.description()));
        course.setWhatYouLearn(Lines.join(form.whatYouLearn()));
        course.setCategory(text(form.category()));
        course.setLevel(text(form.level()));
        course.setCoverGlyph(text(form.coverGlyph()));
        course.setCoverColor(form.coverColor() == null ? "#0E6E62" : form.coverColor());
        course.setCoverKey(blankToNull(form.coverKey()));
        course.setPrice(form.price());
        course.setPosition(form.position());
        course.setPublished(form.published());
    }

    private void apply(Lesson lesson, LessonForm form) {
        if (form.videoKey() != null && !form.videoKey().isBlank()) {
            requireKeyIn(form.videoKey(), "videos/");
        }
        lesson.setModuleTitle(text(form.moduleTitle()));
        lesson.setPosition(form.position());
        lesson.setTitle(form.title().trim());
        lesson.setDescription(text(form.description()));
        lesson.setVideoKey(blankToNull(form.videoKey()));
        lesson.setDurationSec(form.durationSec());
        lesson.setFreePreview(form.freePreview());
    }

    /** Admin faqat o'zi yuklagan papkadagi faylni biriktira olsin. */
    private void requireKeyIn(String key, String folder) {
        if (!key.startsWith(folder) || key.contains("..")) {
            throw ApiException.badRequest("Fayl kaliti noto'g'ri");
        }
    }

    private CourseRow toRow(Course c) {
        return new CourseRow(c.getId(), c.getTitle(), c.getSubtitle(), c.getCategory(), c.getLevel(), c.getCoverGlyph(),
                c.getCoverColor(), c.getCoverKey(), storage.downloadUrl(c.getCoverKey()), c.getPrice(), c.getPosition(),
                c.isPublished(), c.getDescription(), Lines.split(c.getWhatYouLearn()),
                lessons.countByCourseId(c.getId()), materials.countByCourseId(c.getId()), c.getUpdatedAt());
    }

    private static String text(String value) {
        return value == null ? "" : value.trim();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
