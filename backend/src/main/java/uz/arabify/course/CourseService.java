package uz.arabify.course;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.arabify.common.ApiException;
import uz.arabify.common.Lines;
import uz.arabify.course.CourseViews.CourseCard;
import uz.arabify.course.CourseViews.CourseDetail;
import uz.arabify.course.CourseViews.FileLink;
import uz.arabify.course.CourseViews.LessonItem;
import uz.arabify.course.CourseViews.MaterialItem;
import uz.arabify.course.CourseViews.PurchaseItem;
import uz.arabify.storage.StorageService;

/** Kurslar katalogi, kursga kirish huquqi va xaridlar (ilova tomoni). */
@Service
public class CourseService {

    private final CourseRepository courses;
    private final LessonRepository lessons;
    private final CourseMaterialRepository materials;
    private final PurchaseRepository purchases;
    private final LessonProgressRepository progress;
    private final StorageService storage;

    public CourseService(CourseRepository courses, LessonRepository lessons, CourseMaterialRepository materials,
                         PurchaseRepository purchases, LessonProgressRepository progress, StorageService storage) {
        this.courses = courses;
        this.lessons = lessons;
        this.materials = materials;
        this.purchases = purchases;
        this.progress = progress;
        this.storage = storage;
    }

    @Transactional(readOnly = true)
    public List<CourseCard> catalog() {
        return courses.findByPublishedTrueOrderByPositionAscIdAsc().stream().map(this::toCard).toList();
    }

    /** userId null bo'lsa (tizimga kirmagan), faqat bepul namunaviy darslar ochiq ko'rinadi. */
    @Transactional(readOnly = true)
    public CourseDetail detail(Long courseId, Long userId) {
        Course course = publishedCourse(courseId);
        boolean hasAccess = userId != null && hasAccess(userId, course);

        List<Lesson> lessonList = lessons.findByCourseIdOrderByPositionAscIdAsc(courseId);
        Set<Long> done = Set.of();
        if (userId != null && !lessonList.isEmpty()) {
            List<Long> ids = lessonList.stream().map(Lesson::getId).toList();
            done = progress.findByUserIdAndLessonIdIn(userId, ids).stream()
                    .map(LessonProgress::getLessonId).collect(Collectors.toSet());
        }
        Set<Long> completed = done;
        List<LessonItem> lessonItems = lessonList.stream().map(l -> new LessonItem(
                l.getId(), l.getModuleTitle(), l.getPosition(), l.getTitle(), l.getDescription(), l.getDurationSec(),
                l.isFreePreview(), l.getVideoKey() != null, !(hasAccess || l.isFreePreview()), completed.contains(l.getId())
        )).toList();

        List<MaterialItem> materialItems = materials.findByCourseIdOrderByIdAsc(courseId).stream()
                .map(m -> new MaterialItem(m.getId(), m.getTitle(), m.getFileType(), m.getSizeBytes(), !hasAccess))
                .toList();

        String purchaseStatus = null;
        if (userId != null) {
            purchaseStatus = purchases
                    .findFirstByUserIdAndCourseIdAndStatusIn(userId, courseId, List.of(Purchase.PAID, Purchase.PENDING))
                    .map(Purchase::getStatus).orElse(null);
        }
        return new CourseDetail(toCard(course), course.getDescription(), Lines.split(course.getWhatYouLearn()),
                lessonItems, materialItems, hasAccess, purchaseStatus);
    }

    @Transactional(readOnly = true)
    public FileLink lessonVideo(Long lessonId, Long userId) {
        Lesson lesson = lessons.findById(lessonId).orElseThrow(() -> ApiException.notFound("Dars topilmadi"));
        Course course = publishedCourse(lesson.getCourseId());
        if (!lesson.isFreePreview() && !hasAccess(userId, course)) {
            throw ApiException.forbidden("Bu darsni ko'rish uchun kursni sotib oling");
        }
        if (lesson.getVideoKey() == null) {
            throw ApiException.notFound("Bu dars uchun video hali yuklanmagan");
        }
        return new FileLink(storage.downloadUrl(lesson.getVideoKey()), 15 * 60);
    }

    @Transactional(readOnly = true)
    public FileLink materialDownload(Long materialId, Long userId) {
        CourseMaterial material = materials.findById(materialId).orElseThrow(() -> ApiException.notFound("Fayl topilmadi"));
        Course course = publishedCourse(material.getCourseId());
        if (!hasAccess(userId, course)) {
            throw ApiException.forbidden("Bu faylni yuklab olish uchun kursni sotib oling");
        }
        return new FileLink(storage.downloadUrl(material.getObjectKey()), 15 * 60);
    }

    @Transactional
    public void completeLesson(Long lessonId, Long userId) {
        Lesson lesson = lessons.findById(lessonId).orElseThrow(() -> ApiException.notFound("Dars topilmadi"));
        Course course = publishedCourse(lesson.getCourseId());
        if (!lesson.isFreePreview() && !hasAccess(userId, course)) {
            throw ApiException.forbidden("Kurs sotib olinmagan");
        }
        // Ikki marta bosilsa ham xato bo'lmaydi: mavjud belgi o'zgarmaydi
        progress.markCompleted(userId, lessonId);
    }

    /**
     * Ilovadan "Sotib olish" bosilganda. Hozircha to'lov tizimi ulanmagan:
     * xarid PENDING holatida yaratiladi va admin to'lovni tasdiqlaganda kurs ochiladi.
     */
    @Transactional
    public PurchaseItem purchase(Long courseId, Long userId) {
        Course course = publishedCourse(courseId);
        if (course.isFree()) {
            throw ApiException.badRequest("Bu kurs bepul, sotib olish shart emas");
        }
        Purchase purchase = purchases
                .findFirstByUserIdAndCourseIdAndStatusIn(userId, courseId, List.of(Purchase.PAID, Purchase.PENDING))
                .orElseGet(() -> {
                    Purchase created = new Purchase();
                    created.setUserId(userId);
                    created.setCourseId(courseId);
                    created.setAmount(course.getPrice());
                    created.setProvider("APP");
                    // Ikki marta tez bosilsa bazadagi noyob indeks ikkinchisini to'xtatadi (409 qaytadi)
                    return purchases.saveAndFlush(created);
                });
        return toPurchaseItem(purchase, course.getTitle());
    }

    @Transactional(readOnly = true)
    public List<PurchaseItem> myPurchases(Long userId) {
        return purchases.findByUserIdOrderByIdDesc(userId).stream()
                .map(p -> toPurchaseItem(p, courses.findById(p.getCourseId()).map(Course::getTitle).orElse("")))
                .toList();
    }

    public boolean hasAccess(Long userId, Course course) {
        return course.isFree() || purchases.existsByUserIdAndCourseIdAndStatus(userId, course.getId(), Purchase.PAID);
    }

    private Course publishedCourse(Long courseId) {
        return courses.findById(courseId)
                .filter(Course::isPublished)
                .orElseThrow(() -> ApiException.notFound("Kurs topilmadi"));
    }

    private CourseCard toCard(Course c) {
        return new CourseCard(c.getId(), c.getTitle(), c.getSubtitle(), c.getCategory(), c.getLevel(), c.getCoverGlyph(),
                c.getCoverColor(), storage.downloadUrl(c.getCoverKey()), c.getPrice(), c.isFree(),
                lessons.countByCourseId(c.getId()), materials.countByCourseId(c.getId()));
    }

    private PurchaseItem toPurchaseItem(Purchase p, String courseTitle) {
        return new PurchaseItem(p.getId(), p.getCourseId(), courseTitle, p.getAmount(), p.getStatus(), p.getCreatedAt(), p.getPaidAt());
    }
}
