package uz.arabify.content;

import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uz.arabify.common.PageResponse;
import uz.arabify.course.CourseService;
import uz.arabify.course.CourseViews.CourseCard;
import uz.arabify.course.CourseViews.CourseDetail;
import uz.arabify.storage.StorageService;

/** Tizimga kirmasdan ham ko'rish mumkin bo'lgan ma'lumotlar: harflar, lug'at, kurslar katalogi. */
@RestController
@RequestMapping("/api/catalog")
public class CatalogController {

    private final LetterRepository letters;
    private final WordRepository words;
    private final CourseService courses;
    private final StorageService storage;

    public CatalogController(LetterRepository letters, WordRepository words, CourseService courses, StorageService storage) {
        this.letters = letters;
        this.words = words;
        this.courses = courses;
        this.storage = storage;
    }

    @GetMapping("/letters")
    public List<LetterView> letters() {
        return letters.findAllByOrderByPositionAsc().stream()
                .map(l -> LetterView.of(l, storage.downloadUrl(l.getAudioKey())))
                .toList();
    }

    @GetMapping("/words")
    public PageResponse<WordView> words(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "") String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 200));
        return PageResponse.of(words.search(q.trim(), category.trim(), pageable),
                w -> WordView.of(w, storage.downloadUrl(w.getAudioKey())));
    }

    @GetMapping("/words/categories")
    public List<String> wordCategories() {
        return words.findCategories();
    }

    @GetMapping("/courses")
    public List<CourseCard> courses() {
        return courses.catalog();
    }

    @GetMapping("/courses/{id}")
    public CourseDetail course(@PathVariable Long id) {
        return courses.detail(id, null);
    }
}
