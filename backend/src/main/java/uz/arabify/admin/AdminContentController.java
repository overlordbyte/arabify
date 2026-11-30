package uz.arabify.admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uz.arabify.common.ApiException;
import uz.arabify.common.Lines;
import uz.arabify.common.PageResponse;
import uz.arabify.content.Letter;
import uz.arabify.content.LetterRepository;
import uz.arabify.content.LetterView;
import uz.arabify.content.Word;
import uz.arabify.content.WordRepository;
import uz.arabify.storage.StorageService;

/** Harflar va lug'atni tahrirlash. ADMIN va EDITOR uchun. */
@RestController
@RequestMapping("/api/admin")
public class AdminContentController {

    private final LetterRepository letters;
    private final WordRepository words;
    private final StorageService storage;
    private final AuditService audit;

    public AdminContentController(LetterRepository letters, WordRepository words, StorageService storage, AuditService audit) {
        this.letters = letters;
        this.words = words;
        this.storage = storage;
        this.audit = audit;
    }

    public record LetterForm(
            @NotBlank @Size(max = 8) String glyph,
            @NotBlank @Size(max = 40) String name,
            @NotBlank @Size(max = 20) String arabicName,
            @NotBlank @Size(max = 20) String sound,
            @Size(max = 20) String ipa,
            boolean joinsLeft,
            @NotBlank @Size(max = 40) String pose,
            @Size(max = 2000) String hint,
            List<@Size(max = 500) String> steps,
            @Size(max = 2000) String tip,
            @Size(max = 255) String audioKey) {
    }

    /** Admin panel uchun harf: ilovadagi ko'rinish + MinIO kaliti. */
    public record LetterRow(LetterView view, String audioKey) {
    }

    public record WordForm(
            @NotBlank @Size(max = 120) String arabic,
            @NotBlank @Size(max = 120) String transliteration,
            @NotBlank @Size(max = 200) String meaning,
            @NotBlank @Size(max = 40) String category,
            @Size(max = 255) String exampleArabic,
            @Size(max = 255) String exampleMeaning,
            @Size(max = 255) String audioKey) {
    }

    public record WordRow(Long id, String arabic, String transliteration, String meaning, String category,
                          String exampleArabic, String exampleMeaning, String audioKey, String audioUrl) {

        static WordRow of(Word w, String audioUrl) {
            return new WordRow(w.getId(), w.getArabic(), w.getTransliteration(), w.getMeaning(), w.getCategory(),
                    w.getExampleArabic(), w.getExampleMeaning(), w.getAudioKey(), audioUrl);
        }
    }

    // ---------- Harflar (28 ta, qo'shilmaydi va o'chirilmaydi, faqat tahrirlanadi) ----------

    @GetMapping("/letters")
    public List<LetterRow> letters() {
        return letters.findAllByOrderByPositionAsc().stream().map(this::toRow).toList();
    }

    @PutMapping("/letters/{id}")
    @Transactional
    public LetterRow updateLetter(@PathVariable Long id, @Valid @RequestBody LetterForm form) {
        Letter letter = letters.findById(id).orElseThrow(() -> ApiException.notFound("Harf topilmadi"));
        String audioKey = blankToNull(form.audioKey());
        requireAudioKey(audioKey);
        letter.setGlyph(form.glyph().trim());
        letter.setName(form.name().trim());
        letter.setArabicName(form.arabicName().trim());
        letter.setSound(form.sound().trim());
        letter.setIpa(text(form.ipa()));
        letter.setJoinsLeft(form.joinsLeft());
        letter.setPose(form.pose().trim());
        letter.setHint(text(form.hint()));
        letter.setSteps(Lines.join(form.steps()));
        letter.setTip(text(form.tip()));
        letter.setAudioKey(audioKey);
        letter.setUpdatedAt(Instant.now());
        audit.log("UPDATE_LETTER", "letter #" + id, letter.getGlyph());
        return toRow(letter);
    }

    // ---------- Lug'at ----------

    @GetMapping("/words")
    public PageResponse<WordRow> words(@RequestParam(defaultValue = "") String q,
                                       @RequestParam(defaultValue = "") String category,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
        return PageResponse.of(words.search(q.trim(), category.trim(), pageable),
                w -> WordRow.of(w, storage.downloadUrl(w.getAudioKey())));
    }

    @GetMapping("/words/categories")
    public List<String> categories() {
        return words.findCategories();
    }

    @PostMapping("/words")
    @Transactional
    public WordRow createWord(@Valid @RequestBody WordForm form) {
        Word word = new Word();
        apply(word, form);
        words.save(word);
        audit.log("CREATE_WORD", "word #" + word.getId(), word.getArabic() + " - " + word.getMeaning());
        return WordRow.of(word, storage.downloadUrl(word.getAudioKey()));
    }

    @PutMapping("/words/{id}")
    @Transactional
    public WordRow updateWord(@PathVariable Long id, @Valid @RequestBody WordForm form) {
        Word word = words.findById(id).orElseThrow(() -> ApiException.notFound("So'z topilmadi"));
        apply(word, form);
        audit.log("UPDATE_WORD", "word #" + id, word.getArabic() + " - " + word.getMeaning());
        return WordRow.of(word, storage.downloadUrl(word.getAudioKey()));
    }

    @DeleteMapping("/words/{id}")
    @Transactional
    public ResponseEntity<Void> deleteWord(@PathVariable Long id) {
        Word word = words.findById(id).orElseThrow(() -> ApiException.notFound("So'z topilmadi"));
        words.delete(word);
        audit.log("DELETE_WORD", "word #" + id, word.getArabic() + " - " + word.getMeaning());
        return ResponseEntity.noContent().build();
    }

    private void apply(Word word, WordForm form) {
        String audioKey = blankToNull(form.audioKey());
        requireAudioKey(audioKey);
        word.setArabic(form.arabic().trim());
        word.setTransliteration(form.transliteration().trim());
        word.setMeaning(form.meaning().trim());
        word.setCategory(form.category().trim().toLowerCase());
        word.setExampleArabic(text(form.exampleArabic()));
        word.setExampleMeaning(text(form.exampleMeaning()));
        word.setAudioKey(audioKey);
    }

    private LetterRow toRow(Letter letter) {
        return new LetterRow(LetterView.of(letter, storage.downloadUrl(letter.getAudioKey())), letter.getAudioKey());
    }

    /** Audio faqat audio/ papkasidan bo'lishi mumkin. */
    private void requireAudioKey(String key) {
        if (key != null && (!key.startsWith("audio/") || key.contains(".."))) {
            throw ApiException.badRequest("Audio fayl kaliti noto'g'ri");
        }
    }

    private static String text(String value) {
        return value == null ? "" : value.trim();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
