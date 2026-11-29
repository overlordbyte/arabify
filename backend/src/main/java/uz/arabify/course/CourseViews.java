package uz.arabify.course;

import java.time.Instant;
import java.util.List;

/** Ilova uchun kurs ma'lumotlari. */
public final class CourseViews {

    private CourseViews() {
    }

    /** Katalog ro'yxatidagi kurs kartasi. */
    public record CourseCard(
            Long id, String title, String subtitle, String category, String level, String coverGlyph,
            String coverColor, String coverUrl, long price, boolean free, long lessonCount, long materialCount) {
    }

    /**
     * Kurs sahifasi.
     * hasAccess - foydalanuvchi kursni ko'ra oladimi (bepul yoki sotib olingan).
     * purchaseStatus - null, PENDING yoki PAID.
     */
    public record CourseDetail(
            CourseCard course, String description, List<String> whatYouLearn, List<LessonItem> lessons,
            List<MaterialItem> materials, boolean hasAccess, String purchaseStatus) {
    }

    /** locked = true bo'lsa videoni olish mumkin emas. */
    public record LessonItem(
            Long id, String moduleTitle, int position, String title, String description, int durationSec,
            boolean freePreview, boolean hasVideo, boolean locked, boolean completed) {
    }

    public record MaterialItem(Long id, String title, String fileType, long sizeBytes, boolean locked) {
    }

    /** Vaqtinchalik havola: video yoki fayl. */
    public record FileLink(String url, long expiresInSeconds) {
    }

    public record PurchaseItem(Long id, Long courseId, String courseTitle, long amount, String status, Instant createdAt, Instant paidAt) {
    }
}
